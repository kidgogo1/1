# Circular24hTimer

확장 가능한 MVVM 기반 Jetpack Compose Android 타이머 프로젝트입니다.

## 핵심 설계
- UI(Compose)와 비즈니스 로직 분리
- `AngleTimeMapper`, `CircularDragInterpreter`를 분리해 테스트 가능성 확보
- 타이머 완료 동작은 `TimerCompletionAction` 인터페이스 기반 플러그인 확장 구조
- 상태는 `TimerUiState` 단일 상태 모델로 관리(UDF)

## 현재 구현 기능
- 0~24시간 원형 드래그 타이머
- Start / Pause / Resume / Cancel / Reset
- 완료 액션 토글
  - 볼륨 페이드아웃
  - 화면 잠금(디바이스 관리자 활성화 필요)
  - 외부 미디어 일시정지 시도(오디오 포커스 기반 Best-effort)

## 패키지 개요
- `core`: 공통 모델/유틸
- `domain`: 타이머 로직, 매퍼, 완료 액션 추상화
- `data`: 시스템 API 어댑터, 설정 저장소
- `presentation`: Compose UI, ViewModel, 상태/이벤트
- `di`: 의존성 조립

## 확장 포인트
- 새 완료 액션 추가: `TimerCompletionAction` 구현체 추가 후 Orchestrator에 연결
- 프리셋/히스토리/반복 타이머: domain usecase + data repository 추가
- 설정 영속화 강화: DataStore/Room 확장
