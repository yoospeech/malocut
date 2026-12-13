package com.yoospeech.malocut.domain
data class CutSpec(val request: String, val length: String, val layer: String, val bangs: String, val parting: String)
data class Styling(val name: String, val description: String, val drying: List<String>, val kind: Int)
data class Consultation(val cut: CutSpec, val styles: List<Styling>, val professional: List<String>, val selfCut: List<String>)
interface HairRepository { suspend fun consult(request: String): Consultation }
class ConsultHair(private val repository: HairRepository) { suspend operator fun invoke(request: String) = repository.consult(request) }