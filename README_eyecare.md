# 👁️ EyeCare Studio (노안 예방 & 시력 개선 훈련 솔루션)

**EyeCare Studio**는 현대인의 장시간 모니터 사용으로 인한 VDT 증후군, 디지털 안구 피로, 노안에 따른 조절 지연을 완화하고 시기능을 강화하기 위한 **PySide6(Qt6) 기반 데스크톱 시력 훈련 및 자동 휴식 솔루션**입니다.

---

## 🌟 주요 기능 (Key Features)

### 1. 4대 과학적 시력 훈련 모듈
안과 및 시과학적 연구에 기반한 4가지 인터랙티브 훈련 프로그램을 제공합니다:

1. **가보 패치 지각 학습 (Gabor Patch Contrast Sensitivity)**
   - 뇌의 시각 피질(V1) 신경 가소성을 자극하여 흐릿한 저대비 줄무늬 식별력을 높이는 대비 감도 훈련
   - 정답률에 따라 대비도가 자동 조절되는 **3-Down 1-Up Staircase** 적응형 난이도 엔진 탑재
2. **원근 교대 초점 훈련 (Accommodative Rock)**
   - 근거리 초미세 란돌트 고리(C) 식별(모양체근 수축)과 6m 원거리 응시(모양체근 이완)를 교대로 수행
   - 눈을 떼고 먼 곳을 바라보더라도 정확한 타이밍을 알려주는 **Wave 사운드 및 시각적 파동 알림** 제공
3. **안구 추적 및 도약 운동 (Smooth Pursuit & Saccade)**
   - **무한대 곡선(∞ Lemniscate)**, **리사주 입체 궤적(Lissajous 3:2)**, **원근 나선형 회전(Spiral)**, **고속 도약 운동(Saccade Jump)** 4가지 모드로 6개 외안근을 스트레칭
   - 타깃 중앙에 순간적으로 나타나는 숫자를 `Space` 키로 포착하여 집중도 및 반응 속도(ms) 측정
4. **폭주·개산 양안 입체 융합 (Vergence Convergence / Divergence)**
   - 가까운 글씨를 볼 때 두 눈을 모아주는 폭주(Convergence) 및 개산 능력을 단련하여 근거리 독서 피로 완화

---

### 2. 데스크톱 백그라운드 케어 시스템
- **20-20-20 스마트 휴식 오버레이**: 설정된 작업 주기(기본 20분)마다 다중 모니터 전체 화면에 반투명 휴식 오버레이를 띄워 원거리 휴식과 외안근 스트레칭을 유도합니다.
  - 오버레이가 표시될 때마다 **4가지 안구 운동 패턴(무한대 곡선, 리사주 궤적, 원근 나선형 회전, 고속 도약 운동) 중 1가지를 랜덤으로 표시**합니다.
  - `5분 뒤 다시 알림(스누즈)` 및 `건너뛰기(ESC)` 지원
- **클릭 투과 눈 깜빡임 HUD**: 안구 건조증 예방을 위한 투명 플로팅 HUD 알림 및 휴식 시작 전 카운트다운 예고
- **시스템 트레이 백그라운드 상주**: 창 닫기(X) 시 시스템 트레이로 최소화하여 작업 방해 없이 백그라운드 타이머 동작
- **단일 인스턴스(Single Instance) 제어**: 프로그램 중복 실행을 원천 차단하고, 중복 실행 시 기존 창을 자동으로 화면 맨 앞으로 복원
- **Windows 시작 앱 등록**: 설정 화면에서 체크박스 하나로 Windows 시작 프로그램에 `EyeCareStudio`를 등록/해제하고 현재 등록 상태(`등록` / `미등록`)를 실시간으로 확인

---

### 3. 통계 및 알림 설정
- SQLite 로컬 데이터베이스(`data/eye_care.db`)에 4대 훈련 세션 이력, 핵심 지표, 소요 시간 자동 기록
- **훈련 모듈별 필터**(가보 패치 / 원근 교대 초점 / 안구 추적·도약 / 양안 폭주·개산 / 전체 보기) 및 **기간(날짜 범위) 필터링** 지원
- 커스텀 `QPainter` 기반 지표 개선 추이 차트 및 세션 상세 테이블 시각화
- 작업 알림 주기, 휴식 오버레이 시간, 깜빡임 HUD 주기, 오버레이 불투명도, 트레이 최소화, 오버레이 미리보기, 시작 앱 등록 설정 제공

---

## 🏗️ 시스템 아키텍처

```
EyeExercises/
├── main.py                     # 애플리케이션 진입점 및 Single Instance 초기화
├── EyeCareStudio.spec          # PyInstaller 경량화 빌드 설정
├── build.cmd                   # 원클릭 단일 실행 파일(.exe) 빌드 스크립트
├── requirements.txt            # 필수 패키지 목록
├── assets/
│   └── app_icon.ico            # 애플리케이션 아이콘
│
├── core/                       # 비즈니스 로직 및 코어 엔진
│   ├── single_instance.py      # Windows Named Mutex/Event 기반 중복 실행 방지
│   ├── startup_manager.py      # Windows 레지스트리 기반 시작 앱 등록 관리
│   ├── timer_service.py        # 20-20-20 백그라운드 타이머 엔진
│   ├── gabor_engine.py         # NumPy 기반 수학적 가보 패치 렌더러
│   └── storage.py              # SQLite 기반 훈련 데이터 및 설정 저장소
│
├── ui/                         # PySide6 GUI 인터페이스
│   ├── main_window.py          # 메인 대시보드 및 네비게이션 컨테이너
│   ├── overlays.py             # 다중 모니터 휴식 오버레이(4종 랜덤 운동) 및 깜빡임 HUD
│   ├── tray_icon.py            # 시스템 트레이 아이콘 및 퀵 메뉴
│   └── widgets/                # 각 훈련 모듈별 독립 위젯
│       ├── focus_shift_widget.py    # 원근 교대 초점 훈련 (Wave 알림 포함)
│       ├── gabor_widget.py          # 가보 패치 지각 학습 훈련
│       ├── pursuit_widget.py        # 안구 추적·도약 운동 훈련
│       ├── vergence_widget.py       # 양안 폭주·개산 입체 융합 훈련
│       └── stats_settings_widget.py # 훈련 통계(필터/차트) 및 알림·시작 앱 설정
│
└── .vscode/                    # VS Code 최적화 개발/디버깅 환경
    ├── launch.json             # F5 디버깅 프로필 (메인 앱, 현재 파일, 프레임워크)
    ├── settings.json           # Python 가상환경 및 워크스페이스 분석 설정
    ├── tasks.json              # Ctrl+Shift+B 빌드 작업 단축키
    └── extensions.json         # 권장 VS Code 확장 프로그램
```

---

## 🚀 시작하기 (Getting Started)

### 1. 요구사항
- Windows 10 / 11
- Python 3.11 이상

### 2. 환경 설정 및 실행
```powershell
# 1. 가상환경 생성 및 활성화
python -m venv venv
.\venv\Scripts\activate

# 2. 필수 라이브러리 설치
pip install -r requirements.txt

# 3. 애플리케이션 실행
python main.py
```

### 3. VS Code에서 디버깅
- Visual Studio Code에서 워크스페이스를 연 후 `F5` 키를 누르면 즉시 디버깅 모드로 실행됩니다.

---

## 📦 단일 실행 파일(.exe) 배포 빌드

복잡한 명령어 없이 프로젝트 루트의 `build.cmd`를 실행하면 설치 없이 바로 실행 가능한 독립 실행 파일이 생성됩니다:

```powershell
.\build.cmd
```

- **빌드 결과물**: `dist\EyeCareStudio.exe`
- PySide6의 불필요한 대용량 웹/QML 모듈을 배제하여 경량 단일 포터블 파일로 빌드됩니다.
- `assets\app_icon.ico`가 없을 경우 빌드 과정에서 벡터 아이콘으로부터 자동 생성됩니다.

---

## 🛠️ 기술 스택 (Tech Stack)

- **Language**: Python 3.11+
- **GUI Framework**: PySide6 (Qt 6)
- **Numerical Processing**: NumPy
- **Database**: SQLite3
- **Packaging**: PyInstaller
- **Operating System API**: Windows `ctypes` (Named Mutex, Named Event), `winreg` (시작 앱 레지스트리), `winsound`
