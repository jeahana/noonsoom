# 👁️ 눈숨 (Noonsoom) — Android 앱 설계서

> 스마트폰을 연속으로 오래 볼 때 **눈이 숨 쉴 수 있도록** 도와주는 Android 전용 눈 휴식 및 시력 운동 앱 설계 문서입니다.
> PC용 [EyeCare Studio](./README_eyecare.md)의 과학적 눈운동 모델을 모바일 사용 환경(근거리 응시, 소형 화면, 터치·진동, 이동 중 사용)에 맞게 재설계했습니다.

---

## 1. 프로젝트 개요

### 1.1 기획 의도
- 스마트폰을 집중해서 볼 때 눈 깜박임 빈도가 급격히 줄어들어 안구 건조와 조절근(모양체근) 피로가 누적됩니다.
- 기존 푸시 알림이나 전체화면 차단 방식은 사용자의 몰입을 깨고 짜증을 유발해 금방 꺼버리게 됩니다.
- **눈숨**은 **화면 가장자리에서 동물 눈이 스르륵 나와 깜박이고 들어가는 비침습적(Non-intrusive) 시각 유도**와 **모바일에 최적화된 단기 눈운동**을 결합해, 부담 없이 눈 건강 습관을 형성하는 것을 목표로 합니다.

### 1.2 타깃 환경
- **플랫폼**: Android 전용 (iOS는 타 앱 위 오버레이 미지원으로 제외)
- **최소 지원 버전**: Android 10 (API 29) 이상
- **타깃 SDK**: Android 15 (API 35)

---

## 2. 기능 명세 및 PC 모델 적용 범위

### 2.1 기능 1.1 — 장시간 사용 시 가장자리 동물 눈 깜박임 유도 (핵심)
- **방식**: 일반 푸시 알림(Notification)이 아닌 **터치 투과 오버레이(Overlay)** 방식.
- **동작**: 사용자가 다른 앱을 연속으로 일정 시간(기본 5분) 사용하면, 화면 좌/우 가장자리 바깥에서 동물 눈(고양이, 부엉이 등)이 슬쩍 등장해 2회 천천히 눈을 깜박인 뒤 다시 들어갑니다.
- **비침습성**: 오버레이 영역이 터치와 포커스를 완전히 통과(`FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`)시켜, 보던 영상·웹툰·메신저 조작을 방해하지 않습니다.
- **20분 소프트 넛지 (PC 20-20-20 휴식의 모바일 재해석)**: 연속 사용 20분 도달 시 강제 전체화면 차단 대신, 동물 눈이 살짝 더 머물거나 부드러운 안내로 앱 내 **1분 눈운동**을 제안합니다.

### 2.2 기능 1.2 — 앱 내 눈운동 (PC EyeCare 모델 모바일 최적화)

| PC EyeCare 모듈 | 모바일 적용 단계 | 선정 사유 및 모바일 최적화 설계 |
| :--- | :---: | :--- |
| **원근 교대 초점 훈련**<br>(Accommodative Rock) | **Phase 2 (MVP)** | 스마트폰 근거리 응시(25~40cm)로 경직된 모양체근 이완에 가장 효과적.<br>• 근거리 란돌트 고리(C) 4방향 터치/스와이프 식별 ↔ 6m 원거리 응시 교대.<br>• PC의 Wave 사운드에 **진동(Haptic) 패턴**을 추가해 무음/외부 환경에서도 화면을 보지 않고 전환 타이밍 인지. |
| **안구 추적·도약 운동**<br>(Smooth Pursuit & Saccade) | **Phase 2 (MVP)** | 6개 외안근 스트레칭용 4종 패턴(∞ 곡선, 리사주 3:2, 나선형, 고속 도약).<br>• 세로 화면 폭 한계를 극복하기 위해 **가로 모드(Landscape) 자동 전환** 지원.<br>• PC의 `Space` 키 대신 **화면 아무 곳이나 탭**으로 중앙 순간 숫자 포착 및 반응속도(ms) 측정. |
| **30초 눈숨 스트레칭**<br>(모바일 신규) | **Phase 2 (MVP)** | 앱 콘셉트와 직결된 초단기 루틴. 동물 눈 애니메이션에 맞춰 *"눈 꼭 감기(2초) → 힘 빼고 뜨기(2초)"* 호흡·깜박임 가이드. |
| **가보 패치 지각 학습**<br>(Gabor Patch) | **Phase 3 (고도화)** | 3-Down 1-Up Staircase 대비 감도 훈련.<br>• 스마트폰 자동 밝기·야간 모드·주변 조도에 민감하므로 훈련 시 밝기 고정 안내 UI와 함께 2차 확장 모듈로 제공. |
| **폭주·개산 양안 융합**<br>(Vergence) | **보류** | 동공간 거리(IPD) 기반 정밀 간격이 필요해 소형 스마트폰 화면에서 평행시 구현 한계 및 어지러움 우려. 추후 태블릿/전문가 모드로 검토. |

---

## 3. 시스템 아키텍처 및 기술 스택

### 3.1 기술 스택
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **커스텀 그래픽 / 운동 렌더링**: Jetpack Compose `Canvas` (60~120Hz 프레임 동기화)
- **동물 눈 애니메이션**: 초기 MVP는 **Compose Vector / Canvas 애니메이션**으로 경량 프로토타입 구현 후, **Lottie (`lottie-compose`)** 에셋으로 확장
- **백그라운드 & 오버레이**: `Foreground Service` + `WindowManager` (`TYPE_APPLICATION_OVERLAY`)
- **로컬 저장소**: **Room Database** (운동 이력/통계) + **Preferences DataStore** (사용자 설정)
- **아키텍처 패턴**: Clean Architecture 경량화 + **MVVM** (Kotlin Coroutines & StateFlow)
- **DI**: Hilt

### 3.2 전체 구조도

```mermaid
flowchart TD
    subgraph Background ["백그라운드 케어 엔진"]
        Receiver["ScreenStateReceiver\n(SCREEN_ON / OFF / USER_PRESENT)"] --> Service["UsageMonitorService\n(Foreground Service)"]
        Service --> Timer["연속 사용 시간 타이머\n(유예 시간 포함)"]
        Timer -->|"주기 도달"| Overlay["BlinkOverlayManager\n(WindowManager Overlay)"]
    end

    subgraph AppUI ["앱 UI (Jetpack Compose)"]
        Home["홈 대시보드"] --> Exercise["눈운동 모듈\n(원근 초점 / 안구 추적 / 눈숨)"]
        Home --> Stats["통계 & 기록 화면"]
        Home --> Settings["설정 & 오버레이 미리보기"]
        Onboarding["권한 온보딩\n(오버레이 / 알림 / 배터리)"]
    end

    subgraph Data ["로컬 데이터 계층"]
        DataStore["Preferences DataStore\n(주기, 위치, 테마, 투명도)"]
        Room["Room Database\n(운동 세션, 일별 통계)"]
    end

    Settings <--> DataStore
    Service --> DataStore
    Overlay --> DataStore
    Exercise --> Room
    Stats <--> Room
```

---

## 4. 권장 프로젝트 디렉토리 구조

```text
app/src/main/java/com/noonsoom/app/
├── NoonsoomApplication.kt          # Hilt 진입점 및 알림 채널 초기화
├── MainActivity.kt                 # Compose NavHost 컨테이너
│
├── core/
│   ├── model/                      # 도메인 모델 (ExerciseType, BlinkConfig, AnimalTheme 등)
│   ├── datastore/                  # UserPreferencesRepository (DataStore)
│   ├── database/                   # Room DB, DAO, Entity (ExerciseSessionEntity, DailyBlinkEntity)
│   └── feedback/                   # HapticFeedbackManager, SoundWavePlayer
│
├── service/
│   ├── UsageMonitorService.kt      # 화면 연속 사용 측정 Foreground Service
│   ├── ScreenStateReceiver.kt      # SCREEN_ON / SCREEN_OFF / USER_PRESENT 리시버
│   └── BlinkOverlayManager.kt      # WindowManager 기반 가장자리 동물 눈 오버레이 제어
│
└── ui/
    ├── theme/                      # Material 3 컬러·타이포그래피 (눈 편안한 다크/저자극 팔레트)
    ├── navigation/                 # Screen 라우트 및 NavGraph
    ├── onboarding/                 # 권한 설정 온보딩 (오버레이, 알림, 배터리 최적화)
    ├── home/                       # 메인 대시보드 (서비스 ON/OFF, 오늘 통계, 빠른 운동 시작)
    ├── overlay/                    # 동물 눈 Compose/Lottie 뷰 (등장-깜박임-퇴장 애니메이션)
    ├── exercise/
    │   ├── focus/                  # 원근 교대 초점 훈련 (란돌트 고리 Canvas + 원거리 타이머)
    │   ├── pursuit/                # 안구 추적·도약 운동 (가로 모드, 4종 궤적, 반응속도 측정)
    │   ├── breathe/                # 30초 눈숨(깜박임) 스트레칭
    │   └── gabor/                  # [Phase 3] 가보 패치 지각 학습 (3-Down 1-Up 엔진)
    ├── stats/                      # 운동 이력 필터링 및 추이 차트
    └── settings/                   # 깜박임 주기, 위치, 크기, 투명도, 동물 테마, 미리보기
```

---

## 5. 핵심 모듈 상세 설계

### 5.1 연속 사용 감지 엔진 (`UsageMonitorService`)
- **동작 원리**:
  - `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` 수신 시 연속 사용 타이머 시작.
  - `ACTION_SCREEN_OFF` 수신 시 즉시 리셋하지 않고 **유예 시간(Grace Period, 기본 30초)** 대기 후, 그 안에 다시 켜지지 않으면 연속 사용 시간 초기화.
- **억제 조건 (방해 최소화)**:
  - 통화 중(`AudioManager.MODE_IN_CALL`), 사용자가 설정한 방해 금지 시간대(예: 취침 시간), 수동 일시정지 상태에서는 오버레이를 띄우지 않음.
- **권한 원칙**:
  - Google Play 심사 리스크가 큰 `AccessibilityService`(접근성 권한)는 사용하지 않음.

### 5.2 가장자리 동물 눈 깜박임 오버레이 (`BlinkOverlayManager`)
- **WindowManager 파라미터**:
  - `type`: `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`
  - `flags`: `FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCHABLE | FLAG_LAYOUT_NO_LIMITS`
  - `format`: `PixelFormat.TRANSLUCENT`
  - `gravity`: 좌측(`Gravity.START | Gravity.CENTER_VERTICAL`) 또는 우측(`Gravity.END | Gravity.CENTER_VERTICAL`) + 설정된 Y 오프셋(상/중/하 또는 랜덤)
- **애니메이션 시퀀스 (총 약 3.5초)**:
  1. **등장 (0.5초)**: 화면 가장자리 바깥에서 안쪽으로 부드럽게 슬라이드 인 (`EaseOutCubic`).
  2. **깜박임 (2.5초)**: 자연스럽게 눈을 2회 천천히 감았다 뜸 (감는 시간 0.15초 → 감은 유지 0.25초 → 뜨는 시간 0.2초).
  3. **퇴장 (0.5초)**: 다시 가장자리 바깥으로 슬라이드 아웃 후 `windowManager.removeView()` 호출해 리소스 즉시 해제.
- **화면 회전 대응**: `Configuration` 변경(세로 ↔ 가로) 감지 시 오버레이 좌표를 재계산하거나 진행 중인 애니메이션을 안전하게 종료.

### 5.3 앱 내 눈운동 엔진 상세

#### A. 원근 교대 초점 훈련 (`focus/`)
- **사이클**: `[근거리 란돌트 고리 식별 15초]` ↔ `[원거리(6m 이상) 응시 15초]` × 기본 6세트 (총 3분).
- **근거리 단계**:
  - Compose `Canvas`로 란돌트 고리(C) 렌더링 (상/하/좌/우 중 랜덤 방향).
  - 사용자가 방향 버튼 탭 또는 스와이프로 응답 시 정답률 및 평균 응답 시간 기록.
- **원거리 단계**:
  - 시작/종료 시점에 부드러운 Wave 사운드 + 짧은 2회 진동(`VibrationEffect`)으로 화면을 보지 않아도 전환 시점을 알 수 있게 처리.

#### B. 안구 추적·도약 운동 (`pursuit/`)
- **화면 방향**: 운동 시작 시 가로 모드(`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`) 전환 안내/적용해 좌우 안구 이동 폭 최대화.
- **4가지 궤적 수식** (PC 모델 동일 이식, 화면 폭/높이에 자동 스케일링):
  - **무한대 곡선 (∞ Lemniscate)**: $x(t) = A \sin(t),\; y(t) = B \sin(t)\cos(t)$
  - **리사주 입체 궤적 (Lissajous 3:2)**: $x(t) = A \sin(3t),\; y(t) = B \sin(2t)$
  - **원근 나선형 (Spiral)**: 반지름이 주기적으로 커졌다 작아지는 원운동 + 타깃 크기 변화
  - **고속 도약 (Saccade Jump)**: 화면 안전 영역 내 랜덤 좌표로 일정 간격 점프
- **집중도 측정**: 이동 중인 타깃 중앙에 1~9 숫자가 불규칙하게 순간 표시 → 화면 아무 곳이나 탭 시 반응 속도(ms) 및 포착률 기록.

### 5.4 로컬 데이터 모델

#### Preferences DataStore (`BlinkConfig`)
- `isServiceEnabled`: Boolean (기본 `true`)
- `blinkIntervalMinutes`: Int (기본 `5`, 선택: 3 / 5 / 10 / 15분)
- `nudgeIntervalMinutes`: Int (기본 `20`, 20분 휴식 소프트 넛지)
- `overlayEdge`: Enum (`LEFT`, `RIGHT`, `RANDOM`)
- `overlayVerticalPosition`: Float (`0.2f` ~ `0.8f`)
- `overlayScale`: Float (`0.7f` ~ `1.3f`)
- `overlayAlpha`: Float (`0.4f` ~ `1.0f`)
- `animalTheme`: Enum (`CAT`, `OWL`, `SHIBA` 등)
- `gracePeriodSeconds`: Int (기본 `30`)

#### Room Database Entities
- **`ExerciseSessionEntity`**
  - `id`: Long (PK)
  - `moduleType`: String (`FOCUS_SHIFT`, `PURSUIT_SACCADE`, `BLINK_BREATHE`, `GABOR`)
  - `timestamp`: Long (Epoch ms)
  - `durationSeconds`: Int
  - `primaryMetric`: Float (예: 정답률 %, 평균 반응속도 ms, 대비 임계치)
  - `detailJson`: String (모드별 세부 지표)
- **`DailyUsageEntity`**
  - `date`: String (`YYYY-MM-DD`, PK)
  - `totalActiveMinutes`: Int
  - `blinkTriggerCount`: Int
  - `completedExerciseCount`: Int

---

## 6. 화면 구성 및 UX 플로우

1. **온보딩 (최초 실행 시)**
   - 앱 핵심 가치 소개 (동물 눈 깜박임 미리보기 체험)
   - 필수/권장 권한 단계별 안내:
     1. **다른 앱 위에 표시** (`ACTION_MANAGE_OVERLAY_PERMISSION`) — 필수
     2. **알림 표시** (`POST_NOTIFICATIONS`, Android 13+) — Foreground Service 상태 유지용
     3. **배터리 최적화 예외** (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) — 백그라운드 타이머 안정성 확보
2. **홈 대시보드**
   - 상단: 눈숨 케어 ON/OFF 마스터 스위치 + 현재 연속 사용 시간 표시
   - 중단: 오늘의 깜박임 유도 횟수 / 눈운동 완료 요약 카드
   - 하단: 빠른 눈운동 시작 카드 (원근 초점 / 안구 추적 / 30초 눈숨)
3. **눈운동 탭**
   - 각 모듈별 소요 시간, 효과 설명, 난이도/모드 선택 후 즉시 실행
4. **통계 탭**
   - 모듈별·기간별(7일/30일) 필터, 지표 개선 추이 차트, 최근 세션 리스트
5. **설정 탭**
   - 오버레이 커스터마이징(주기, 위치, 크기, 투명도, 동물 테마) + **"지금 눈 깜박임 미리보기"** 버튼

---

## 7. Android OS 정책 및 호환성 체크리스트

- **Android 14+ (API 34+) Foreground Service Type**:
  - `AndroidManifest.xml`에 `FOREGROUND_SERVICE` 및 `FOREGROUND_SERVICE_SPECIAL_USE` 선언과 함께 Google Play 콘솔 심사 시 사용 목적("연속 화면 사용 시간 측정 및 눈 깜박임 오버레이 제공")을 명확히 기재.
- **상단 상주 알림 최소화**:
  - Foreground Service 알림을 `IMPORTANCE_MIN` 채널로 설정해 상단 상태바 시각적 방해를 최소화하고, 알림 내 "일시정지" 퀵 액션 제공.
- **보안 화면 충돌 방지**:
  - `FLAG_NOT_TOUCHABLE`을 기본 적용해 은행 앱·권한 팝업 등에서 Tapjacking 보안 경고가 발생하지 않도록 설계.
- **제조사별 백그라운드 제한 대응**:
  - 삼성(One UI), 샤오미(HyperOS) 등 배터리 절전 정책이 강한 기기를 위해 설정 화면에 "배터리 제한 해제 상태" 확인 배지 제공.

---

## 8. 단계별 개발 로드맵

### Phase 1: MVP — 핵심 깜박임 오버레이 검증 (1~2주)
- [ ] Android 프로젝트 생성 (Kotlin, Jetpack Compose, Hilt, DataStore)
- [ ] 권한 온보딩 화면 구현 (오버레이, 알림, 배터리 최적화)
- [ ] `UsageMonitorService` 및 `ScreenStateReceiver` 구현 (유예 시간 로직 포함)
- [ ] `BlinkOverlayManager` 및 1차 동물 눈(고양이) Compose 애니메이션 구현
- [ ] 설정 화면 및 **"오버레이 미리보기"** 기능 구현
- [ ] 실기기 테스트 (유튜브/웹/메신저 위에서 터치 투과 및 애니메이션 자연스러움 검증)

### Phase 2: 앱 내 눈운동 & 기록 통합 (2~3주)
- [ ] **원근 교대 초점 훈련** 구현 (란돌트 고리 Canvas + 진동/Wave 사운드 피드백)
- [ ] **안구 추적·도약 운동** 구현 (가로 모드 전환 + 4종 궤적 + 순간 숫자 탭 반응속도 측정)
- [ ] **30초 눈숨 스트레칭** 구현
- [ ] **Room DB** 연동 및 통계 화면(필터/차트/세션 이력) 구현

### Phase 3: 고도화 및 배포 준비 (1~2주)
- [ ] **가보 패치 지각 학습** 모듈 추가 (3-Down 1-Up 엔진 + 밝기 고정 가이드)
- [ ] Lottie 기반 동물 눈 테마 추가 (부엉이, 강아지 등) 및 방해 금지 시간대 설정
- [ ] 20분 연속 사용 소프트 넛지 연동
- [ ] Android 14/15 정책 최종 점검 및 Google Play 비공개 테스트 배포
