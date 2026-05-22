# ChipScope

**Qualcomm SA6490 (Snapdragon Cockpit Gen 2) 디버깅/모니터링 앱**

Android Automotive 환경에서 SoC 상태를 가로 모드 한 화면에 시각화합니다.
Kotlin + Jetpack Compose로 작성되었으며, `/sys`, `/proc` 노드를 직접 파싱해
실시간으로 메트릭을 표시합니다. 에뮬레이터에서는 자동으로 mock 모드로 동작합니다.

## 주요 화면 (10개)

| # | 화면 | 내용 |
|---|------|------|
| 1 | **Dashboard** | 모든 서브시스템 요약 KPI |
| 2 | **CPU** | Kryo 8 코어 사용률 / 주파수 / Governor |
| 3 | **GPU** | Adreno 사용률 / 주파수 / Power Level |
| 4 | **Memory** | `/proc/meminfo` 기반 RAM / Cache / Swap / Zram |
| 5 | **Thermal** | `/sys/class/thermal/thermal_zone*` 전체 |
| 6 | **Display** | 해상도 / 주사율 / 백라이트 / DPI |
| 7 | **Connectivity** | Wi-Fi / Bluetooth / Modem |
| 8 | **VHAL** | Android Automotive 차량 속성 |
| 9 | **Boot** | XBL → ABL → Kernel → BootCompleted 타임라인 |
| 10 | **Log** | logcat threadtime 라이브 스트림 |

## 구조

```
app/src/main/java/com/qualcomm/chipscope/
├── MainActivity.kt              # 좌측 NavRail + NavHost
├── data/
│   ├── Models.kt                # 도메인 데이터 클래스
│   ├── SysFsReader.kt           # /sys 노드 파싱
│   ├── ProcReader.kt            # /proc/stat 사용률 계산
│   ├── MockDataProvider.kt      # 에뮬레이터용 모의 데이터
│   └── MetricsRepository.kt     # 1초 주기 폴링 + StateFlow
├── ui/
│   ├── theme/                   # 다크 테마 #0D1117
│   ├── components/              # ChipCard, LineChart 등
│   └── screens/                 # 10개 화면
├── viewmodel/
│   └── MetricsViewModel.kt      # 60초 히스토리 윈도우
├── navigation/
│   └── Destinations.kt
└── util/
    └── DeviceMode.kt            # SA6490/emulator 판별
```

## 동작 모드

- **LIVE (sysfs)**: `Build.HARDWARE` 가 `sa6490` 이면 실제 sysfs/proc 노드 읽기.
- **MOCK (emulator)**: 그 외 환경에서는 모의 데이터 생성 (Kryo 670 8코어, Adreno 643, 8GB LPDDR5 시뮬).

좌측 레일 상단의 칩(`LIVE` / `MOCK`)으로 현재 모드를 확인할 수 있습니다.

## 빌드

Android Studio Hedgehog 이상에서:
```bash
./gradlew :app:assembleDebug
```

`minSdk 28 / targetSdk 34 / Kotlin 1.9.22 / Compose BOM 2024.02.00`.

## 디자인

- 베이스 컬러: `#0D1117` (GitHub Dark)
- 액센트: Qualcomm 시그니처 블루/시안/바이올렛
- 가로 모드 강제 (자동차 HMI 환경)
- 차트는 모두 Compose `Canvas` 로 직접 그림 (외부 차트 라이브러리 없음)
