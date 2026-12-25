# 👁️ 눈숨 (Noonsoom) — Android 앱 구현 설계서

스마트폰 장시간 사용 시 화면 가장자리에서 동물 캐릭터의 눈이 나타나 깜박임을 유도하는 비침습 오버레이와, 모바일용 눈운동 3종을 제공하는 Android 앱 구현 명세서입니다.

---

## 1. 타깃 환경 및 기술 스택

- **플랫폼**: Android 전용 (Min SDK: API 29 / Android 10, Target SDK: API 35 / Android 15)
- **언어 / UI**: Kotlin, Jetpack Compose (Material 3)
- **그래픽 / 애니메이션**: Jetpack Compose `Canvas` (60~120Hz 동기화, 동물 캐릭터 및 눈운동 렌더링)
- **백그라운드 / 오버레이**: `Foreground Service` + `WindowManager` (`TYPE_APPLICATION_OVERLAY`)
- **로컬 저장소**: Room Database (운동 기록/일별 통계) + Preferences DataStore (사용자 설정)
- **아키텍처 / DI**: MVVM (Coroutines & StateFlow), Hilt

---

## 2. 동물 캐릭터 (9종)

오버레이 깜박임 유도 및 30초 눈숨 스트레칭에 사용되는 9종의 동물 캐릭터를 Compose `Canvas` / Vector로 구현합니다.

| Enum (`AnimalCharacter`) | 이름 |
| :--- | :--- |
| `BEAR` | 베어 |
| `CAT` | 냥이 |
| `RABBIT` | 토끼 |
| `DOG` | 멍이 |
| `FOX` | 여우 |
| `PENGUIN` | 펭귄 |
| `CHICK` | 병아리 |
| `OWL` | 부엉이 |
| `PANDA` | 판다 |

---

## 3. 구현 기능 명세

### 3.1 가장자리 동물 눈 깜박임 오버레이 (핵심)
- **동작**: 화면을 연속으로 일정 시간(기본 5분) 사용하면, 좌/우 가장자리 바깥에서 선택된 동물 캐릭터의 눈이 등장해 2회 천천히 깜박인 뒤 퇴장합니다.
- **터치 투과**: `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`을 적용해 사용 중인 앱의 터치·포커스를 방해하지 않습니다.
- **20분 소프트 넛지**: 연속 사용 20분 도달 시 강제 차단 없이 부드러운 안내로 앱 내 눈운동을 제안합니다.

### 3.2 앱 내 눈운동 (3종)

#### A. 원근 교대 초점 훈련 (`FOCUS_SHIFT`)
- **사이클**: `[근거리 란돌트 고리 식별 15초]` ↔ `[원거리(6m 이상) 응시 15초]` × 기본 6세트 (총 3분)
- **근거리 단계**: `Canvas`에 란돌트 고리(C)를 상/하/좌/우 랜덤 방향으로 표시 → 방향 버튼 탭 또는 스와이프로 응답, 정답률(%) 및 평균 응답 시간(ms) 기록
- **원거리 단계**: 전환 시점에 Wave 사운드 + 짧은 2회 진동(`VibrationEffect`)으로 화면을 보지 않고 타이밍 인지

#### B. 안구 추적·도약 운동 (`PURSUIT_SACCADE`)
- **화면 방향**: 운동 시작 시 가로 모드(`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`) 전환 적용
- **4종 궤적** (화면 크기에 자동 스케일링):
  - **무한대 곡선 (∞ Lemniscate)**: $x(t) = A \sin(t),\; y(t) = B \sin(t)\cos(t)$
  - **리사주 궤적 (Lissajous 3:2)**: $x(t) = A \sin(3t),\; y(t) = B \sin(2t)$
  - **원근 나선형 (Spiral)**: 반지름이 주기적으로 증감하는 원운동 + 타깃 크기 변화
  - **고속 도약 (Saccade Jump)**: 안전 영역 내 랜덤 좌표로 일정 간격 점프
- **집중도 측정**: 타깃 중앙에 1~9 숫자를 불규칙하게 순간 표시 → 화면 탭 시 반응속도(ms) 및 포착률(%) 기록

#### C. 30초 눈숨 스트레칭 (`BLINK_BREATHE`)
- 선택된 동물 캐릭터 눈 애니메이션에 맞춰 *"눈 꼭 감기(2초) → 힘 빼고 뜨기(2초)"* 호흡·깜박임 가이드 제공

---

## 4. 시스템 구조 및 프로젝트 디렉토리

```mermaid
flowchart TD
    subgraph Background ["백그라운드 엔진"]
        Receiver["ScreenStateReceiver (SCREEN_ON / OFF / USER_PRESENT)"] --> Service["UsageMonitorService (Foreground Service)"]
        Service --> Timer["연속 사용 타이머 (유예 시간 포함)"]
        Timer -->|"주기 도달"| Overlay["BlinkOverlayManager (WindowManager Overlay)"]
    end

    subgraph AppUI ["앱 UI (Jetpack Compose)"]
        Home["홈 대시보드"] --> Exercise["눈운동 (원근 초점 / 안구 추적 / 눈숨)"]
        Home --> Stats["통계 및 기록"]
        Home --> Settings["설정 및 미리보기"]
        Onboarding["권한 온보딩 (오버레이 / 알림 / 배터리)"]
    end

    subgraph Data ["로컬 데이터 계층"]
        DataStore["Preferences DataStore (설정)"]
        Room["Room Database (세션 / 일별 통계)"]
    end

    Settings <--> DataStore
    Service --> DataStore
    Overlay --> DataStore
    Exercise --> Room
    Stats <--> Room
```

```text
app/src/main/java/com/noonsoom/app/
├── NoonsoomApplication.kt          # Hilt 진입점 및 알림 채널 초기화
├── MainActivity.kt                 # Compose NavHost 컨테이너
│
├── core/
│   ├── model/                      # ExerciseType, BlinkConfig, AnimalCharacter (9종)
│   ├── datastore/                  # UserPreferencesRepository (DataStore)
│   ├── database/                   # Room DB, DAO, Entity (ExerciseSessionEntity, DailyUsageEntity)
│   └── feedback/                   # HapticFeedbackManager, SoundWavePlayer
│
├── service/
│   ├── UsageMonitorService.kt      # 화면 연속 사용 측정 Foreground Service
│   ├── ScreenStateReceiver.kt      # SCREEN_ON / SCREEN_OFF / USER_PRESENT 리시버
│   └── BlinkOverlayManager.kt      # WindowManager 기반 가장자리 동물 눈 오버레이 제어
│
└── ui/
    ├── theme/                      # Material 3 저자극 다크/라이트 팔레트 및 타이포그래피
    ├── navigation/                 # Screen 라우트 및 NavGraph
    ├── onboarding/                 # 권한 온보딩 (오버레이, 알림, 배터리 최적화)
    ├── home/                       # 메인 대시보드 (서비스 ON/OFF, 오늘 요약, 빠른 운동 시작)
    ├── overlay/                    # 9종 동물 캐릭터 눈 Compose 뷰 및 등장-깜박임-퇴장 애니메이션
    ├── exercise/
    │   ├── focus/                  # 원근 교대 초점 훈련
    │   ├── pursuit/                # 안구 추적·도약 운동
    │   └── breathe/                # 30초 눈숨 스트레칭
    ├── stats/                      # 운동 이력 필터링 및 추이 차트
    └── settings/                   # 주기, 위치, 크기, 투명도, 캐릭터 선택, 방해 금지, 미리보기
```

---

## 5. 핵심 모듈 상세

### 5.1 연속 사용 감지 (`UsageMonitorService`)
- `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` 수신 시 연속 사용 타이머 시작.
- `ACTION_SCREEN_OFF` 수신 시 **유예 시간(기본 30초)** 대기 후, 화면이 다시 켜지지 않으면 타이머 초기화.
- **억제 조건**: 통화 중(`AudioManager.MODE_IN_CALL`), 설정된 방해 금지 시간대, 수동 일시정지 상태에서는 오버레이 미표시.

### 5.2 가장자리 오버레이 (`BlinkOverlayManager`)
- **WindowManager 파라미터**:
  - `type`: `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`
  - `flags`: `FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCHABLE | FLAG_LAYOUT_NO_LIMITS`
  - `format`: `PixelFormat.TRANSLUCENT`
  - `gravity`: 좌(`Gravity.START | Gravity.CENTER_VERTICAL`) 또는 우(`Gravity.END | Gravity.CENTER_VERTICAL`) + 설정된 Y 오프셋
- **애니메이션 시퀀스 (약 3.5초)**:
  1. **등장 (0.5초)**: 화면 가장자리 바깥에서 슬라이드 인 (`EaseOutCubic`)
  2. **깜박임 (2.5초)**: 2회 깜박임 (감기 0.15초 → 유지 0.25초 → 뜨기 0.2초)
  3. **퇴장 (0.5초)**: 슬라이드 아웃 후 `windowManager.removeView()`로 즉시 해제
- **화면 회전 대응**: `Configuration` 변경 시 좌표 재계산 또는 진행 중인 오버레이 안전 종료.

### 5.3 로컬 데이터 모델

#### Preferences DataStore (`BlinkConfig`)
- `isServiceEnabled`: Boolean (기본 `true`)
- `blinkIntervalMinutes`: Int (기본 `5`, 선택: 3 / 5 / 10 / 15분)
- `nudgeIntervalMinutes`: Int (기본 `20`)
- `overlayEdge`: Enum (`LEFT`, `RIGHT`, `RANDOM`)
- `overlayVerticalPosition`: Float (`0.2f` ~ `0.8f`)
- `overlayScale`: Float (`0.7f` ~ `1.3f`)
- `overlayAlpha`: Float (`0.4f` ~ `1.0f`)
- `animalCharacter`: Enum (`BEAR`, `CAT`, `RABBIT`, `DOG`, `FOX`, `PENGUIN`, `CHICK`, `OWL`, `PANDA`)
- `gracePeriodSeconds`: Int (기본 `30`)
- `dndEnabled`: Boolean (기본 `false`)
- `dndStartMinutes` / `dndEndMinutes`: Int (방해 금지 시작/종료 시각, 분 단위)

#### Room Database Entities
- **`ExerciseSessionEntity`**
  - `id`: Long (PK)
  - `moduleType`: String (`FOCUS_SHIFT`, `PURSUIT_SACCADE`, `BLINK_BREATHE`)
  - `timestamp`: Long (Epoch ms)
  - `durationSeconds`: Int
  - `primaryMetric`: Float (정답률 %, 평균 반응속도 ms 등)
  - `detailJson`: String (모드별 세부 지표)
- **`DailyUsageEntity`**
  - `date`: String (`YYYY-MM-DD`, PK)
  - `totalActiveMinutes`: Int
  - `blinkTriggerCount`: Int
  - `completedExerciseCount`: Int

---

## 6. 화면 구성

1. **온보딩 (최초 실행 시)**: 오버레이 미리보기 체험 및 권한 설정 안내
   - 다른 앱 위에 표시 (`ACTION_MANAGE_OVERLAY_PERMISSION`) — 필수
   - 알림 표시 (`POST_NOTIFICATIONS`, Android 13+)
   - 배터리 최적화 예외 (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`)
2. **홈 대시보드**: 케어 ON/OFF 마스터 스위치, 현재 연속 사용 시간, 오늘의 깜박임 유도/운동 완료 요약, 빠른 눈운동 시작 카드
3. **눈운동 탭**: 3종 운동 모듈 선택, 모드/난이도 설정 및 실행
4. **통계 탭**: 모듈별·기간별(7일/30일) 필터, 추이 차트, 최근 세션 이력
5. **설정 탭**: 주기, 위치, 크기, 투명도, 동물 캐릭터 9종 선택, 방해 금지 시간대, 배터리 최적화 상태 배지, **"지금 눈 깜박임 미리보기"** 버튼

---

## 7. Android OS 필수 구현 사항

- **Foreground Service Type (API 34+)**: `AndroidManifest.xml`에 `FOREGROUND_SERVICE` 및 `FOREGROUND_SERVICE_SPECIAL_USE` 선언
- **상주 알림 최소화**: `IMPORTANCE_MIN` 알림 채널 사용 및 알림 내 "일시정지" 퀵 액션 제공
- **보안 화면 충돌 방지**: `FLAG_NOT_TOUCHABLE` 기본 적용
- **배터리 절전 대응**: 설정 화면에 배터리 최적화 예외 상태 확인 배지 제공

---

## 8. 구현 체크리스트

### 1단계: 기반 구조 및 핵심 오버레이
- [ ] Android 프로젝트 생성 (Kotlin, Jetpack Compose, Hilt, DataStore, Room)
- [ ] 권한 온보딩 화면 구현 (오버레이, 알림, 배터리 최적화)
- [ ] `UsageMonitorService` 및 `ScreenStateReceiver` 구현 (유예 시간, 억제 조건, 20분 소프트 넛지)
- [ ] `BlinkOverlayManager` 및 9종 동물 캐릭터 Compose 애니메이션 구현
- [ ] 설정 화면 및 **"오버레이 미리보기"** 기능 구현

### 2단계: 눈운동 모듈 및 통계 통합
- [ ] **원근 교대 초점 훈련** 구현 (란돌트 고리 Canvas + 진동/Wave 사운드 피드백)
- [ ] **안구 추적·도약 운동** 구현 (가로 모드 전환 + 4종 궤적 + 순간 숫자 탭 반응속도 측정)
- [ ] **30초 눈숨 스트레칭** 구현 (9종 캐릭터 애니메이션 연동)
- [ ] **Room DB** 연동 및 홈 대시보드·통계 화면(필터/차트/세션 이력) 구현
