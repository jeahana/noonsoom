# 눈숨 (Noonsoom)

스마트폰을 장시간 사용할 때 화면 가장자리에서 귀여운 동물 캐릭터의 눈이 나타나 자연스럽게 눈 깜박임을 유도하는 비침습 Android 눈 건강 관리 앱입니다.

---

## 주요 기능

### 1. 가장자리 눈 깜박임 유도 오버레이
- **비침습 오버레이**: `TYPE_APPLICATION_OVERLAY` + `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`을 적용해 사용 중인 앱의 터치와 포커스를 방해하지 않습니다.
- **플로팅 미니멀 눈·코 캐릭터 (9종)**: 얼굴 윤곽·귀 없이 눈과 작은 코/부리만으로 표현해 화면 가림을 최소화하고 깜박임에 집중하도록 설계했습니다.
  - `베어`, `냥이`, `토끼`, `멍이`, `여우`, `펭귄`, `병아리`, `부엉이`, `판다`
- **4방향 등장 + 랜덤**: `왼쪽`, `오른쪽`, `위쪽`, `아래쪽`, `랜덤` 방향 지원
- **세밀한 오버레이 커스터마이징**:
  - 깜박임 유도 주기: `1분 ~ 20분` 슬라이더 및 프리셋(`2 / 3 / 5 / 10분`)
  - 세로 위치(`20% ~ 80%`, 좌/우/랜덤), 캐릭터 크기(`70% ~ 200%`), 투명도(`40% ~ 100%`, 기본 `100%`)
  - **방향별 가장자리 여백(Padding)**: 십자(+) 박스 모델 UI로 상·하·좌·우(`0dp ~ 64dp`, 기본값 `0 · 0 · 5 · 5`) 개별 조정
  - 설정 화면에서 **지금 눈 깜박임 미리보기** 지원
- **연속 사용 감지 & 20분 소프트 넛지**: `UsageMonitorService`가 화면 연속 사용 시간을 측정하며(화면 꺼짐 유예 시간 30초 포함), 20분 도달 시 부드러운 휴식 안내 배지를 함께 표시합니다. 통화 중·방해 금지 시간대에는 자동으로 억제됩니다.

### 2. 앱 내 눈운동 (3종)
| 모듈 | 설명 | 주요 지표 |
| :--- | :--- | :--- |
| **원근 교대 초점 훈련** (`FOCUS_SHIFT`) | 근거리 란돌트 고리(C) 식별(15초) ↔ 원거리 응시(15초) 교대 훈련, 진동·사운드 전환 알림 | 정답률(%), 평균 응답 시간(ms) |
| **안구 추적·도약 운동** (`PURSUIT_SACCADE`) | 가로 모드 전환 후 4종 궤적(무한대 ∞, 리사주 3:2, 원근 나선형, 고속 도약) 추적 및 순간 숫자 반응 테스트 | 평균 반응속도(ms), 포착률(%) |
| **30초 눈숨 스트레칭** (`BLINK_BREATHE`) | 선택한 동물 캐릭터와 함께 *"눈 꼭 감기 → 힘 빼고 뜨기"* 호흡·깜박임 가이드 | 완료율(%) |

### 3. 홈 대시보드 & 통계
- 케어 서비스 ON/OFF, 현재 연속 사용 시간, 오늘의 깜박임 유도 및 운동 완료 요약
- Room DB 기반 운동 이력 저장, 모듈별·기간별(7일/30일) 필터링 및 추이 차트

---

## 기술 스택

- **Platform**: Android (`minSdk 29` / `targetSdk 35` / `compileSdk 36`)
- **Language / Build**: Kotlin `2.3.20`, Android Gradle Plugin `9.0.1`, JVM Toolchain 17
- **UI / Graphics**: Jetpack Compose (Material 3, Compose BOM `2025.05.01`), Compose `Canvas`
- **Architecture / DI**: MVVM (`Coroutines`, `StateFlow`), Hilt `2.59.2`, KSP `2.3.6`
- **Local Storage**: Room `2.7.1`, Preferences DataStore `1.1.6`
- **Background**: `ForegroundService` (`specialUse`), `WindowManager` Overlay

---

## 프로젝트 구조

```text
noonsoom/
├── .vscode/
│   ├── launch.json                    # Run and Debug (Emulator: Debug / Release)
│   └── scripts/run-emulator.mjs       # 에뮬레이터 자동 부팅·빌드·실행·Logcat 스크립트
├── app/src/main/java/com/noonsoom/app/
│   ├── NoonsoomApplication.kt         # Hilt 진입점 및 알림 채널 초기화
│   ├── MainActivity.kt                # Compose NavHost 컨테이너
│   ├── core/
│   │   ├── model/                     # AnimalCharacter, BlinkConfig, ExerciseType, OverlayEdge
│   │   ├── datastore/                 # UserPreferencesRepository (Preferences DataStore)
│   │   ├── database/                  # Room DB, DAO, Entities, ExerciseRepository
│   │   ├── di/                        # Hilt AppModule
│   │   └── feedback/                  # HapticFeedbackManager, SoundWavePlayer
│   ├── service/
│   │   ├── UsageMonitorService.kt     # 연속 사용 측정 Foreground Service
│   │   ├── ScreenStateReceiver.kt     # SCREEN_ON / OFF / USER_PRESENT 리시버
│   │   ├── ServiceRuntimeState.kt     # 서비스 실시간 상태 공유
│   │   └── BlinkOverlayManager.kt     # WindowManager 기반 4방향 오버레이 제어
│   └── ui/
│       ├── theme/                     # Material 3 라이트/다크 테마
│       ├── navigation/                # NavGraph 및 라우트
│       ├── onboarding/                # 권한 온보딩 화면
│       ├── home/                      # 홈 대시보드
│       ├── overlay/                   # 9종 플로팅 미니멀 눈·코 Compose Canvas
│       ├── exercise/                  # 눈운동 3종 (focus / pursuit / breathe)
│       ├── stats/                     # 운동 기록 및 통계 차트
│       └── settings/                  # 캐릭터·주기·방향·십자 박스 모델 여백·방해 금지 설정
└── DESIGN.md                          # 상세 구현 설계서
```

---

## 시작하기

### 사전 요구 사항
- JDK 17
- Android SDK (API 36, `local.properties`에 `sdk.dir` 설정)
- Android Emulator (AVD) 또는 실제 Android 기기 (Android 10+)
- (VS Code Run and Debug 사용 시) Node.js 및 `adb` / `android` CLI가 `PATH`에 등록되어 있어야 합니다.

### VS Code / Antigravity Run and Debug로 실행
1. **Run and Debug** 패널(`Ctrl+Shift+D`)에서 아래 구성 중 하나를 선택합니다.
   - **`Emulator: Debug`**
   - **`Emulator: Release`**
2. `F5` 또는 `Ctrl+F5`로 실행하면 실행 중인 에뮬레이터를 자동 감지(없으면 AVD 자동 부팅)한 뒤 빌드·설치·앱 실행 및 실시간 `logcat` 스트리밍까지 자동으로 수행합니다.
   - 특정 AVD를 지정하려면 환경 변수 `ANDROID_AVD`를 설정하세요.

### Gradle CLI 명령어
```powershell
# Debug APK 빌드
.\gradlew.bat assembleDebug

# 연결된 기기/에뮬레이터에 Debug 설치
.\gradlew.bat installDebug

# 연결된 기기/에뮬레이터에 Release 설치 (로컬 테스트용 debug 서명 적용됨)
.\gradlew.bat installRelease

# 단위 테스트 실행
.\gradlew.bat testDebugUnitTest
```

> **참고**: `app/build.gradle.kts`의 `release` 빌드 타입은 로컬 에뮬레이터 테스트 편의를 위해 임시로 `debug` 서명(`signingConfigs.getByName("debug")`)이 적용되어 있습니다. 스토어 배포 전 별도의 Release Keystore로 교체해야 합니다.

---

## 필요한 Android 권한
- **`SYSTEM_ALERT_WINDOW`** (필수): 다른 앱 위에 눈 깜박임 오버레이 표시
- **`FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE`**: 화면 연속 사용 시간 백그라운드 측정
- **`POST_NOTIFICATIONS`** (Android 13+): 상주 서비스 알림 및 일시정지 퀵 액션
- **`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`** (권장): 절전 모드에서 백그라운드 타이머 중단 방지
- **`VIBRATE`**: 원근 교대 초점 훈련 단계 전환 진동 피드백
