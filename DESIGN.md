# 👁️ 눈숨 (Noonsoom) — Android 앱 구현 설계서

스마트폰 장시간 사용 시 화면 가장자리에서 동물 캐릭터의 눈이 나타나 깜박임을 유도하는 비침습 오버레이와, 모바일용 눈운동 3종을 제공하는 Android 앱 구현 명세서입니다.

---

## 1. 타깃 환경 및 기술 스택

- **플랫폼**: Android 전용 (Min SDK: API 29 / Android 10, Target SDK: API 35 / Android 15, Compile SDK: API 36)
- **언어 / UI**: Kotlin 2.3.20, Jetpack Compose (Material 3)
- **그래픽 / 애니메이션**: Jetpack Compose `Canvas` (60~120Hz 동기화, 플로팅 미니멀 눈·코 9종 및 눈운동 렌더링)
- **백그라운드 / 오버레이**: `Foreground Service` (`specialUse`) + `WindowManager` (`TYPE_APPLICATION_OVERLAY`) + `BOOT_COMPLETED` 자동 복구
- **로컬 저장소**: Room Database (운동 기록/일별 통계, 자정 자동 갱신) + Preferences DataStore (사용자 설정)
- **아키텍처 / DI**: MVVM (Coroutines & StateFlow), Hilt, KSP

---

## 2. 동물 캐릭터 (9종 · 플로팅 미니멀 눈·코 스타일)

얼굴 윤곽·귀 없이 눈과 작은 코/부리(화이트 할로 테두리 포함)만으로 구성해 화면 가림을 최소화하고 깜박임에 집중하도록 설계했습니다.

| Enum (`AnimalCharacter`) | 이름 | 시그니처 포인트 |
| :--- | :--- | :--- |
| `BEAR` | 베어 | 순한 둥근 눈 + 갈색 둥근 코·주둥이 곡선 |
| `CAT` | 냥이 | 살짝 올라간 눈꼬리 + 분홍 삼각 코·수염 |
| `RABBIT` | 토끼 | 크고 촉촉한 눈 + 분홍 타원 코·볼터치 |
| `DOG` | 멍이 | 다정한 눈 + 눈썹 점 + 버튼 코 |
| `FOX` | 여우 | 슬림한 눈매 + 뾰족한 작은 코·미소 |
| `PENGUIN` | 펭귄 | 슬레이트 네이비 눈썹 + 작은 살구빛 새 부리 |
| `CHICK` | 병아리 | 발랄한 둥근 눈 + 마름모 노란 부리·볼터치 |
| `OWL` | 부엉이 | 큰 호박색 눈테 + 작은 뾰족 부리 |
| `PANDA` | 판다 | 기울어진 검은 아이패치 + 작은 둥근 코 |

---

## 3. 구현 기능 명세

### 3.1 가장자리 동물 눈 깜박임 오버레이 (핵심)
- **동작**: 화면을 연속으로 일정 시간(기본 5분, 1~20분 조절 가능) 사용하면, 설정된 가장자리(`왼쪽`, `오른쪽`, `위쪽`, `아래쪽`, `랜덤`)에서 동물 캐릭터의 눈·코가 등장해 2회 천천히 깜박인 뒤 퇴장합니다.
- **터치 투과**: `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`을 적용해 사용 중인 앱의 터치·포커스를 방해하지 않습니다.
- **여백 커스터마이징**: 십자(+) 박스 모델 컨트롤로 상·하·좌·우 가장자리 여백(`0dp ~ 64dp`, 기본 `0 · 0 · 5 · 5`)을 개별 조정합니다.
- **20분 소프트 넛지**: 연속 사용 20분 도달 시 강제 차단 없이 부드러운 안내 배지로 앱 내 눈운동을 제안합니다.

### 3.2 앱 내 눈운동 (3종)

#### A. 원근 교대 초점 훈련 (`FOCUS_SHIFT`)
- **사이클**: `[근거리 란돌트 고리(C) 열린 곳 2회 직접 터치]` ↔ `[원거리(6m 이상) 5초 이완]` × 설정 횟수(`7 / 8(기본) / 9 / 10회`)
- **근거리 단계**: 고리 중심 기준 터치 방향(상·하·좌·우)을 판정하며, 정답률(%) 및 평균 응답 시간(ms) 기록
- **원거리 단계**: 전환 시점에 Wave 사운드(`SoundWavePlayer`, 논블로킹 `delay()`) + 짧은 2회 진동(`VibrationEffect`)으로 화면을 보지 않고 타이밍 인지

#### B. 안구 추적·도약 운동 (`PURSUIT_SACCADE`)
- **화면 방향 / 시간**: 운동 시작 시 가로 모드(`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`) 전환, 설정 시간(`35 / 40(기본) / 45 / 55초`)
- **4종 궤적** (화면 크기에 자동 스케일링):
  - **무한대 곡선 (∞ Lemniscate)**: `x(t) = A sin(t)`, `y(t) = B sin(t)cos(t)`
  - **리사주 궤적 (Lissajous 3:2)**: `x(t) = A sin(3t)`, `y(t) = B sin(2t)`
  - **원근 나선형 (Spiral)**: 반지름이 주기적으로 증감하는 원운동 + 타깃 크기 변화
  - **고속 도약 (Saccade Jump)**: 안전 영역 내 랜덤 좌표로 일정 간격 점프
- **집중도 측정**: 타깃 중앙에 1~9 숫자를 불규칙하게 순간 표시 → 화면 탭 시 반응속도(ms) 및 포착률(%) 기록

#### C. 눈숨 스트레칭 (`BLINK_BREATHE`)
- 설정 시간(`50 / 60(기본) / 70 / 80초`) 동안 선택된 동물 캐릭터 눈 애니메이션에 맞춰 *"눈 꼭 감기(2초) → 힘 빼고 뜨기(2초)"* 호흡·깜박임 가이드 제공

---

## 4. 프로젝트 디렉토리

```text
app/src/main/java/com/noonsoom/app/
├── NoonsoomApplication.kt          # Hilt 진입점 및 알림 채널 초기화
├── MainActivity.kt                 # Compose NavHost 컨테이너
│
├── core/
│   ├── model/                      # ExerciseType, BlinkConfig, AnimalCharacter (9종), OverlayEdge
│   ├── datastore/                  # UserPreferencesRepository (DataStore)
│   ├── database/                   # Room DB, DAO, Entity, ExerciseRepository (자정 자동 갱신)
│   ├── di/                         # Hilt AppModule
│   └── feedback/                   # HapticFeedbackManager, SoundWavePlayer
│
├── service/
│   ├── UsageMonitorService.kt      # 화면 연속 사용 측정 Foreground Service
│   ├── ScreenStateReceiver.kt      # SCREEN_ON / SCREEN_OFF / USER_PRESENT 리시버
│   ├── BootCompletedReceiver.kt    # BOOT_COMPLETED / MY_PACKAGE_REPLACED 자동 복구 리시버
│   ├── ServiceRuntimeState.kt      # 서비스 실시간 상태 공유
│   └── BlinkOverlayManager.kt      # WindowManager 기반 4방향 오버레이 제어
│
└── ui/
    ├── theme/                      # Material 3 저자극 다크/라이트 팔레트 및 타이포그래피
    ├── navigation/                 # Screen 라우트 및 NavGraph
    ├── onboarding/                 # 권한 온보딩 (오버레이, 알림, 배터리 최적화)
    ├── home/                       # 메인 대시보드 (서비스 ON/OFF, 오늘 요약, 빠른 운동 시작)
    ├── overlay/                    # 9종 플로팅 미니멀 눈·코 Compose 뷰 및 4방향 애니메이션
    ├── exercise/
    │   ├── ExerciseHubScreen.kt    # 눈운동 3종 진입 및 눈운동 설정 (횟수·시간 프리셋, 기본설정)
    │   ├── focus/                  # 원근 교대 초점 훈련
    │   ├── pursuit/                # 안구 추적·도약 운동
    │   └── breathe/                # 눈숨 스트레칭
    ├── stats/                      # 운동 이력 필터링 및 추이 차트
    └── settings/                   # 캐릭터, 주기, 방향, 십자 박스 모델 여백, 크기, 투명도, 방해 금지
```

---

## 5. 핵심 모듈 상세

### 5.1 연속 사용 감지 및 재부팅 복구 (`UsageMonitorService`, `BootCompletedReceiver`)
- `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` 수신 시 연속 사용 타이머 시작.
- `ACTION_SCREEN_OFF` 수신 시 진행 중인 오버레이 즉시 해제 후 **유예 시간(기본 30초)** 대기, 화면이 다시 켜지지 않으면 타이머 초기화.
- **억제 조건**: 통화 중(`AudioManager.MODE_IN_CALL` / `MODE_IN_COMMUNICATION`), 설정된 방해 금지 시간대, 수동 일시정지 상태에서는 오버레이 미표시.
- **재부팅/업데이트 복구**: `BootCompletedReceiver`가 `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` 수신 시 `isServiceEnabled && Settings.canDrawOverlays(context)`를 확인해 서비스를 안전하게 재시작.

### 5.2 가장자리 오버레이 (`BlinkOverlayManager`)
- **WindowManager 파라미터**:
  - `type`: `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`
  - `flags`: `FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCHABLE | FLAG_LAYOUT_NO_LIMITS`
  - `format`: `PixelFormat.TRANSLUCENT`
  - `gravity`: 4방향(`LEFT`, `RIGHT`, `TOP`, `BOTTOM`) 및 `RANDOM` 지원 + 방향별 여백(`dp → px`) 오프셋 적용
- **애니메이션 시퀀스 (약 3.5초)**:
  1. **등장 (0.5초)**: 화면 가장자리 바깥에서 슬라이드 인 (`EaseOutCubic`)
  2. **깜박임 (2.5초)**: 2회 깜박임 (감기 0.15초 → 유지 0.25초 → 뜨기 0.2초)
  3. **퇴장 (0.5초)**: 슬라이드 아웃 후 `windowManager.removeViewImmediate()`로 즉시 해제
- **화면 회전 대응**: `Configuration` 변경 시 진행 중인 오버레이 안전 종료.

### 5.3 로컬 데이터 모델

#### Preferences DataStore (`BlinkConfig`)
- `isServiceEnabled`: Boolean (기본 `true`)
- `blinkIntervalMinutes`: Int (기본 `5`, 범위 `1~20`, 프리셋 `2 / 3 / 5 / 10분`)
- `nudgeIntervalMinutes`: Int (기본 `20`)
- `overlayEdge`: Enum (`LEFT`, `RIGHT`, `TOP`, `BOTTOM`, `RANDOM`)
- `overlayVerticalPosition`: Float (`0.2f` ~ `0.8f`, 좌/우/랜덤에서 사용)
- `overlayScale`: Float (`0.7f` ~ `2.0f`, 기본 `1.0f`)
- `overlayAlpha`: Float (`0.4f` ~ `1.0f`, 기본 `1.0f`)
- `overlayPaddingTopDp` / `BottomDp` / `LeftDp` / `RightDp`: Int (`0~64dp`, 기본 `0 / 0 / 5 / 5`)
- `animalCharacter`: Enum (`BEAR`, `CAT`, `RABBIT`, `DOG`, `FOX`, `PENGUIN`, `CHICK`, `OWL`, `PANDA`)
- `gracePeriodSeconds`: Int (기본 `30`)
- `dndEnabled` / `dndStartMinutes` / `dndEndMinutes`: 방해 금지 설정
- `focusShiftSets`: Int (`7 / 8(기본) / 9 / 10회`)
- `pursuitDurationSeconds`: Int (`35 / 40(기본) / 45 / 55초`)
- `breatheDurationSeconds`: Int (`50 / 60(기본) / 70 / 80초`)

#### Room Database Entities
- **`ExerciseSessionEntity`** (`id`, `moduleType`, `timestamp`, `durationSeconds`, `primaryMetric`, `detailJson`)
- **`DailyUsageEntity`** (`date`, `totalActiveMinutes`, `blinkTriggerCount`, `completedExerciseCount`) — `observeCurrentDateFlow()` 기반 자정 경계 자동 전환

---

## 6. 빌드 및 배포 설정

- **Debug 빌드**: `isMinifyEnabled = false`, 기본 debug 서명
- **Release 빌드**: `isMinifyEnabled = true`, `isShrinkResources = true`, [app/proguard-rules.pro](app/proguard-rules.pro) 적용
- **Release 서명 분기**: 루트에 `keystore.properties`([keystore.properties.example](keystore.properties.example) 참고)와 `.jks` 키스토어 파일이 존재하면 정식 Release 서명을 사용하고, 없으면 로컬 테스트용 `debug` 서명으로 자동 fallback

---

## 7. 구현 체크리스트

### 1단계: 기반 구조 및 핵심 오버레이
- [x] Android 프로젝트 생성 (Kotlin, Jetpack Compose, Hilt, DataStore, Room)
- [x] 권한 온보딩 화면 구현 (오버레이, 알림, 배터리 최적화)
- [x] `UsageMonitorService`, `ScreenStateReceiver`, `BootCompletedReceiver` 구현 (유예 시간, 억제 조건, 20분 소프트 넛지, 재부팅 복구)
- [x] `BlinkOverlayManager` 및 9종 플로팅 미니멀 눈·코 Compose 애니메이션 구현 (4방향 + 십자 박스 모델 여백)
- [x] 설정 화면 및 **"지금 눈 깜박임 미리보기"** 기능 구현

### 2단계: 눈운동 모듈, 통계 및 배포 준비
- [x] **원근 교대 초점 훈련** 구현 (란돌트 고리 2회 직접 터치 → 원거리 5초 이완 + 진동/논블로킹 Wave 사운드)
- [x] **안구 추적·도약 운동** 구현 (가로 모드 전환 + 4종 궤적 + 순간 숫자 탭 반응속도 측정)
- [x] **눈숨 스트레칭** 구현 (9종 캐릭터 애니메이션 연동 + 시간 설정)
- [x] **눈운동 탭 설정** 구현 (3종 횟수/시간 프리셋 + 기본설정 복원)
- [x] **Room DB** 연동, 자정 경계 자동 갱신 및 홈 대시보드·통계 화면 구현
- [x] **Release 배포 준비** (`keystore.properties` 서명 분기 + R8 난독화/리소스 축소 + `proguard-rules.pro`)
- [ ] Play 스토어 출시용 정식 Release Keystore 생성 및 실기기 Release 최종 검증
