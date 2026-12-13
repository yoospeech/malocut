package com.yoospeech.malocut.presentation
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoospeech.malocut.domain.*
import com.yoospeech.malocut.data.MockHairRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class HairState(val page: Int = 0, val request: String = "", val photo: String? = null, val result: Consultation? = null, val selected: Int = 0, val angle: Int = 0, val guide: Int = 0, val busy: Boolean = false, val error: String? = null)
class HairViewModel : ViewModel() {
 private val consult = ConsultHair(MockHairRepository())
 private val mutable = MutableStateFlow(HairState())
 val state = mutable.asStateFlow()
 fun edit(value: String) { mutable.update { it.copy(request = value) } }
 fun photo(value: String?) { mutable.update { it.copy(photo = value) } }
 fun page(value: Int) { mutable.update { if(it.busy) it else it.copy(page = value) } }
 fun select(value: Int) { mutable.update { it.copy(selected = value, angle = 0, guide = 0, page = 3) } }
 fun angle(value: Int) { mutable.update { it.copy(angle = value) } }
 fun guide(value: Int) { mutable.update { it.copy(guide = value) } }
 fun generate() {
  val request = state.value.request.trim()
  if(request.isEmpty() || state.value.busy) return
  mutable.update { it.copy(busy = true, error = null) }
  viewModelScope.launch {
   try { val result = consult(request); mutable.update { it.copy(result = result, busy = false, page = 2) } }
   catch(e: Exception) { if(e is kotlinx.coroutines.CancellationException) throw e; mutable.update { it.copy(busy = false, error = "다시 시도해 주세요") } }
  }
 }
}