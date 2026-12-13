package com.yoospeech.malocut.data
import com.yoospeech.malocut.domain.*
import kotlinx.coroutines.delay
class MockHairRepository : HairRepository {
 override suspend fun consult(request: String): Consultation {
  delay(350)
  val length = Regex("""(\d+(?:\.\d+)?)\s*cm""").find(request)?.groupValues?.get(1)?.let { "-${it}cm (확인 필요)" } ?: "미지정"
  val cut = CutSpec(request, length, if ("층" in request || "레이어" in request) "요청한 레이어 · 정도 확인" else "미지정", if ("앞머리 없이" in request) "없음" else if ("시스루" in request) "시스루뱅" else "변경 요청 없음", if ("7:3" in request) "7:3" else "변경 요청 없음")
  return Consultation(cut, listOf(
   Styling("내추럴", "차분한 기본 드라이", listOf("타월로 물기 제거", "약한 바람으로 뿌리부터 건조", "끝을 자연스럽게 정돈"), 0),
   Styling("C컬", "끝을 안쪽으로", listOf("열 보호제 사용", "롤 브러시로 끝을 안쪽으로 말기", "찬 바람으로 고정"), 1),
   Styling("아웃컬", "끝을 바깥쪽으로", listOf("열 보호제 사용", "끝을 바깥 방향으로 브러싱", "찬 바람으로 고정"), 2),
   Styling("S컬", "부드러운 웨이브 · 길이에 따라 제한", listOf("열 보호제 사용", "가능한 길이에서 느슨한 웨이브 연출", "손으로 가볍게 정돈"), 3)
  ), listOf("섹셔닝 및 블로킹: 모발 상태를 현장에서 확인", "베이스 라인: 고객과 합의한 기장만 트림", "후두부 레이어: 45~90도는 예시이며 현장에서 결정", "옆머리 연결: 좌우 균형 확인", "페이스라인 및 앞머리: 요청 범위 유지", "질감 처리: 포인트 컷 여부를 전문가가 결정"),
  listOf("거울, 빗, 헤어 전용 가위를 준비", "마른 머리에서 끝부분만 소량씩 정리", "좌우 길이를 확인하고 추가 절단 전 멈추기", "후두부·레이어·복잡한 앞머리는 전문가에게 의뢰"))
 }
}