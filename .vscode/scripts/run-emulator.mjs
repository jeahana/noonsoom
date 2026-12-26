import { execFileSync, spawn } from "node:child_process";
import process from "node:process";

const BASE_PACKAGE = "com.noonsoom.app";
const mode = (process.argv[2] || "debug").toLowerCase();

if (mode !== "debug" && mode !== "release") {
  console.error(`Unsupported mode: "${mode}". Use "debug" or "release".`);
  process.exit(1);
}

const APP_ID = mode === "debug" ? `${BASE_PACKAGE}.debug` : BASE_PACKAGE;
const MAIN_ACTIVITY = `${APP_ID}/${BASE_PACKAGE}.MainActivity`;

const isWin = process.platform === "win32";
const gradlew = isWin ? ".\\gradlew.bat" : "./gradlew";

function needsShell(cmd) {
  return isWin && /\.(bat|cmd)$/i.test(cmd);
}

function execText(cmd, args) {
  return execFileSync(cmd, args, {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "pipe"],
    shell: needsShell(cmd),
  }).trim();
}

function runInherited(cmd, args, extraEnv = {}) {
  return new Promise((resolve, reject) => {
    const child = spawn(cmd, args, {
      stdio: "inherit",
      shell: needsShell(cmd),
      env: { ...process.env, ...extraEnv },
    });
    child.on("error", reject);
    child.on("close", (code) => {
      if (code === 0) resolve();
      else reject(new Error(`${cmd} ${args.join(" ")} exited with code ${code}`));
    });
  });
}

function findRunningEmulator() {
  const output = execText("adb", ["devices"]);
  for (const line of output.split(/\r?\n/)) {
    const match = line.match(/^(emulator-\d+)\s+device$/);
    if (match) return match[1];
  }
  return null;
}

function findFirstAvd() {
  if (process.env.ANDROID_AVD) return process.env.ANDROID_AVD;
  const output = execText("android", ["emulator", "list"]);
  const avds = output
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line.length > 0 && !line.startsWith("INFO"));
  return avds[0] || null;
}

async function ensureEmulator() {
  let serial = findRunningEmulator();
  if (serial) {
    console.log(`[Emulator] Using running emulator: ${serial}`);
    return serial;
  }

  const avd = findFirstAvd();
  if (!avd) {
    throw new Error(
      "No Android Virtual Device (AVD) found. Create one with Android Studio or `android emulator create`."
    );
  }

  console.log(`[Emulator] Starting AVD "${avd}"...`);
  try {
    await runInherited("android", ["emulator", "start", avd]);
  } catch {
    // 스냅샷이 꼬여 offline 타임아웃이 난 경우 adb 재시작 후 콜드 부트로 1회 자동 복구
    console.log(`[Emulator] Quick boot failed. Restarting adb and cold-booting "${avd}"...`);
    try { execText("adb", ["kill-server"]); } catch {}
    try { execText("adb", ["start-server"]); } catch {}
    await runInherited("android", ["emulator", "start", "--cold", avd]);
  }

  serial = findRunningEmulator();
  if (!serial) {
    console.log(`[Emulator] Emulator offline after boot. Restarting adb and cold-booting "${avd}"...`);
    try { execText("adb", ["kill-server"]); } catch {}
    try { execText("adb", ["start-server"]); } catch {}
    await runInherited("android", ["emulator", "start", "--cold", avd]);
    serial = findRunningEmulator();
  }
  if (!serial) {
    throw new Error("Emulator started but could not be detected by `adb devices`.");
  }
  console.log(`[Emulator] Ready: ${serial}`);
  return serial;
}

async function waitForPid(serial, timeoutMs = 15000) {
  const deadline = Date.now() + timeoutMs;
  while (Date.now() < deadline) {
    try {
      const pid = execText("adb", ["-s", serial, "shell", "pidof", "-s", APP_ID]);
      if (/^\d+$/.test(pid)) return pid;
    } catch {
      // App process may not be ready yet.
    }
    await new Promise((r) => setTimeout(r, 300));
  }
  return null;
}

async function main() {
  const serial = await ensureEmulator();
  const gradleTask = mode === "release" ? "installRelease" : "installDebug";

  console.log(`[Gradle] Running ${gradleTask} on ${serial}...`);
  await runInherited(gradlew, [gradleTask, "--no-daemon"], {
    ANDROID_SERIAL: serial,
    GRADLE_OPTS: process.env.GRADLE_OPTS || "-Xmx128m -XX:+UseSerialGC",
  });

  console.log(`[Launch] Starting ${MAIN_ACTIVITY} (${mode})...`);
  try {
    execText("adb", ["-s", serial, "shell", "am", "force-stop", APP_ID]);
  } catch {
    // Ignore if not running.
  }
  await runInherited("adb", ["-s", serial, "shell", "am", "start", "-n", MAIN_ACTIVITY]);

  const pid = await waitForPid(serial);
  if (!pid) {
    console.log("[Logcat] App launched, but PID was not found. Exiting.");
    return;
  }

  console.log(`[Logcat] Streaming logs for ${APP_ID} (PID ${pid}). Press Stop to exit.`);
  const logcat = spawn("adb", ["-s", serial, "logcat", `--pid=${pid}`, "-v", "color"], {
    stdio: "inherit",
    shell: false,
  });

  const cleanup = () => {
    if (!logcat.killed) logcat.kill();
    process.exit(0);
  };
  process.on("SIGINT", cleanup);
  process.on("SIGTERM", cleanup);

  await new Promise((resolve) => {
    logcat.on("close", resolve);
  });
}

main().catch((err) => {
  console.error(`[Error] ${err.message}`);
  process.exit(1);
});
