package com.yoospeech.malocut
import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.yoospeech.malocut.presentation.HairViewModel
import kotlin.math.roundToInt
class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF655044), background = Color(0xFFFFF8F2))) { Surface { MaloCut(share = { text -> startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "디자이너에게 공유")) }) } } }
 }
}
@Composable fun MaloCut(share: (String) -> Unit, vm: HairViewModel = viewModel()) {
 val s by vm.state.collectAsStateWithLifecycle()
 val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { vm.photo(it?.toString()) }
 BackHandler(s.page > 0) { vm.page(s.page - 1) }
 Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
  Text("MaloCut", style = MaterialTheme.typography.headlineLarge)
  Text("말로 디자인하고, 직접 완성하다")
  LinearProgressIndicator(progress = { (s.page + 1)/4f }, modifier = Modifier.fillMaxWidth())
  if(s.page > 0) TextButton(onClick = { vm.page(s.page - 1) }) { Text("이전") }
  when(s.page) {
   0 -> {
    Text("원하는 헤어를 말해 주세요", style = MaterialTheme.typography.headlineSmall)
    Text("상담 → 스타일 비교 → 다각도 참고 → 커트와 드라이")
    Text("사진은 선택 사항이며 얼굴이나 헤어를 분석하지 않습니다.")
    s.photo?.let { AsyncImage(model = it, contentDescription = "선택 사진", modifier = Modifier.fillMaxWidth().height(180.dp)) }
    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("갤러리 사진 선택") }
    Button(onClick = { vm.photo(null); vm.page(1) }) { Text("샘플로 시작") }
    if(s.photo != null) Button(onClick = { vm.page(1) }) { Text("선택 사진으로 계속") }
   }
   1 -> {
    Text("어떤 커트를 원하세요?", style = MaterialTheme.typography.headlineSmall)
    OutlinedTextField(value = s.request, onValueChange = vm::edit, modifier = Modifier.fillMaxWidth(), label = { Text("상담 요청") })
    listOf("단발에서 2cm 자르고 층 내기", "시스루뱅 추가하고 C컬 볼륨", "앞머리 없이 7:3 가르마 레이어드").forEach { AssistChip(onClick = { vm.edit(it) }, label = { Text(it) }) }
    OutlinedButton(onClick = { vm.edit("단발에서 2cm 자르고 층을 살짝 내주세요") }) { Text("음성 입력 체험 (샘플)") }
    Button(onClick = vm::generate, enabled = s.request.isNotBlank() && !s.busy) { Text(if(s.busy) "시안 준비 중" else "스타일 비교") }
    s.error?.let { Text(it) }
   }
   2 -> s.result?.let { r ->
    Text("같은 커트, 다른 드라이", style = MaterialTheme.typography.headlineSmall)
    Text("${r.cut.length} · ${r.cut.layer} · ${r.cut.bangs} · ${r.cut.parting}")
    Text("Mock 도식 · 실제 사진 생성 아님")
    r.styles.chunked(2).forEachIndexed { row, items ->
     Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items.forEachIndexed { col, style ->
      Card(onClick = { vm.select(row*2+col) }, modifier = Modifier.weight(1f)) { Column(Modifier.padding(10.dp)) { HairSketch(style.kind, 0); Text(style.name); Text(style.description, style = MaterialTheme.typography.bodySmall) } }
     } }
    }
   }
   3 -> s.result?.let { r ->
    val style = r.styles[s.selected]
    Text(style.name, style = MaterialTheme.typography.headlineSmall)
    Text("다각도 참고 도식 · 실제 3D 아님")
    HairSketch(style.kind, s.angle)
    Slider(value = s.angle/45f, onValueChange = { vm.angle(it.roundToInt()*45) }, valueRange = 0f..4f, steps = 3)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf(0,45,90,135,180).forEach { a -> FilterChip(selected = s.angle == a, onClick = { vm.angle(a) }, label = { Text("${a}°") }) } }
    listOf("전문가 커트", "셀프 커트", "셀프 드라이").forEachIndexed { i, name -> FilterChip(selected = s.guide == i, onClick = { vm.guide(i) }, label = { Text(name) }) }
    val steps = when(s.guide) { 1 -> r.selfCut; 2 -> style.drying; else -> r.professional }
    steps.forEachIndexed { i, step -> Card(Modifier.fillMaxWidth()) { Text("STEP ${i+1}  $step", Modifier.padding(16.dp)) } }
    Button(onClick = { share(r.cut.toString()+"\n"+style.name+"\n"+r.professional.joinToString("\n")) }) { Text("디자이너에게 공유하기") }
   }
  }
 }
}
@Composable fun HairSketch(kind: Int, angle: Int) {
 Canvas(Modifier.fillMaxWidth().height(160.dp)) {
  val w = size.width; val h = size.height
  val cx = w/2; val side = angle == 90
  val rx = w * if(side) .23f else .32f
  val hair = Color(0xFF4D352C)
  drawOval(hair, Offset(cx-rx,h*.08f), Size(rx*2,h*.83f))
  if(angle < 135) drawOval(Color(0xFFEAC2A5), Offset(cx-rx*.62f + if(side) rx*.25f else 0f,h*.25f), Size(rx*1.24f,h*.53f))
  val path = Path().apply {
   moveTo(cx-rx,h*.4f); lineTo(cx-rx,h*.83f)
   quadraticBezierTo(cx-rx*(if(kind==2) 1.4f else .65f),h*.98f,cx-rx*.45f,h*.78f)
   lineTo(cx-rx*.55f,h*.38f); close()
   moveTo(cx+rx,h*.4f); lineTo(cx+rx,h*.83f)
   quadraticBezierTo(cx+rx*(if(kind==2) 1.4f else .65f),h*.98f,cx+rx*.45f,h*.78f)
   lineTo(cx+rx*.55f,h*.38f); close()
  }
  drawPath(path,hair)
  if(kind==3) for(i in 0..2) drawArc(Color(0xFF997361),20f,130f,false,Offset(cx-rx,h*(.2f+i*.16f)),Size(rx*2,h*.2f),style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
 }
}