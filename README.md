# MaloCut · 말로컷

말로 디자인하고, 직접 완성하다.

얼굴 및 기존 헤어 분석 없이 상담 조건을 고정하고 내추럴/C컬/아웃컬/S컬 드라이를 비교하는 Android Mock MVP. 사진은 로컬 참조만 제공한다. 시안은 실제 사진 대신 도식이며 각도는 참고용이다.

## 실행
Android Studio에서 열고 JDK 17 및 SDK 35를 설치한다. Gradle 8.9를 사용하여 app:assembleDebug 실행. Gradle wrapper는 아직 포함하지 않았다. 로그인/API 키 불필요.

## 구조
app/src/main/java/com/yoospeech/malocut: domain (모델, repository, use case), data (MockHairRepository), presentation (StateFlow ViewModel), MainActivity (Compose).

## AI 연동
HairRepository를 Gemini 구조화 출력 및 이미지 생성 구현으로 교체한다. 운영 키는 서버에서 관리한다. 커트 조건 일관성을 검증하고 실제 3D와 구분한다. 현재 Mock은 제한적인 문자열 규칙을 사용하며 실제 상담 해석이 아니다. 복잡한 셀프 커트는 전문가에게 의뢰한다.

## 상태
빌드 및 기기 검증 필요. 실제 이미지 생성, 음성 인식, Google 로그인은 미연동.
