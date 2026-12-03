package com.example.model

enum class LiturgicalRank(val code: String) {
  SOLEMNITY("S"),
  FEAST("F"),
  MEMORIAL("M"),
  OPTIONAL_MEMORIAL("m"),
  COMMEMORATION("C"),
  MARTYROLOGY("martyrology"),
  DEVOTIONAL("devotional"),
  APPENDIX("appendix");

  companion object {
    fun fromCode(code: String): LiturgicalRank =
      entries.firstOrNull { it.code == code } ?: OPTIONAL_MEMORIAL
  }
}

data class CrossReferenceInfo(
  val targetOfficeId: String,
  val label: String,
  val note: String,
)

data class BilingualStanza(
  val left: String,
  val right: String,
)

data class PetitionItem(
  val lead: String,
  val reply: String,
)

sealed class LiturgicalBlock {
  data class Hymn(
    val label: String,
    val isAlternative: Boolean,
    val stanzas: List<String>,
    val meter: String,
    val attribution: String,
  ) : LiturgicalBlock()

  data class BilingualHymn(
    val label: String,
    val stanzas: List<BilingualStanza>,
    val meter: String,
    val attribution: String,
  ) : LiturgicalBlock()

  data class Antiphon(
    val section: String,
    val label: String,
    val text: String,
  ) : LiturgicalBlock()

  data class Psalm(
    val title: String,
    val stanzas: List<String>,
  ) : LiturgicalBlock()

  data class Versicle(
    val verse: String,
    val response: String,
  ) : LiturgicalBlock()

  data class Reading(
    val label: String,
    val isAlternative: Boolean,
    val source: String,
    val citation: String,
    val theme: String,
    val paragraphs: List<String>,
  ) : LiturgicalBlock()

  data class Responsory(
    val label: String,
    val isAlternative: Boolean,
    val citation: String,
    val stanzas: List<String>,
  ) : LiturgicalBlock()

  data class Intercessions(
    val intro: String,
    val responseCue: String,
    val petitions: List<PetitionItem>,
    val closing: String,
  ) : LiturgicalBlock()

  data class Prayer(
    val label: String,
    val isAlternative: Boolean,
    val lines: List<String>,
  ) : LiturgicalBlock()

  data class Rubric(
    val text: String,
  ) : LiturgicalBlock()

  data class CrossReference(
    val targetOfficeId: String,
    val label: String,
    val note: String,
  ) : LiturgicalBlock()
}

data class LiturgicalHour(
  val id: String,
  val title: String,
  val blocks: List<LiturgicalBlock>,
)

data class LiturgicalOffice(
  val id: String,
  val month: Int,
  val day: Int,
  val isAppendix: Boolean,
  val dateLabel: String,
  val title: String,
  val subtitle: String,
  val rank: LiturgicalRank,
  val rankLabel: String,
  val transferRule: String?,
  val devotionalNotice: String?,
  val biography: String,
  val commonRef: String?,
  val crossReference: CrossReferenceInfo?,
  val hours: List<LiturgicalHour>,
)
