package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BilingualStanza
import com.example.model.CrossReferenceInfo
import com.example.model.LiturgicalBlock
import com.example.model.LiturgicalHour
import com.example.model.LiturgicalOffice
import com.example.model.LiturgicalRank
import com.example.model.PetitionItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class LiturgicalRepository(private val context: Context) {

  private val rawResourceIds =
    listOf(
      R.raw.carmel_jan_apr,
      R.raw.carmel_may_jun,
      R.raw.carmel_jul,
      R.raw.carmel_aug_sep,
      R.raw.carmel_oct,
      R.raw.carmel_nov,
      R.raw.carmel_dec,
      R.raw.carmel_pocket_calendar_additions,
      R.raw.carmel_appendix,
    )

  suspend fun loadAllOffices(): List<LiturgicalOffice> =
    withContext(Dispatchers.IO) {
      val offices = mutableListOf<LiturgicalOffice>()
      for (resId in rawResourceIds) {
        val jsonText =
          context.resources.openRawResource(resId).bufferedReader().use { it.readText() }
        val array = JSONArray(jsonText)
        for (i in 0 until array.length()) {
          offices.add(parseOffice(array.getJSONObject(i)))
        }
      }
      offices.sortedWith(
        compareBy<LiturgicalOffice>(
          { it.isAppendix },
          { it.month },
          { it.day },
          { it.rank.ordinal },
          { it.title },
        )
      )
    }

  private fun parseOffice(obj: JSONObject): LiturgicalOffice {
    val crossRefObj =
      if (obj.has("crossReference") && !obj.isNull("crossReference")) {
        obj.getJSONObject("crossReference")
      } else {
        null
      }
    val crossReference =
      crossRefObj?.let {
        CrossReferenceInfo(
          targetOfficeId = it.optString("targetOfficeId"),
          label = it.optString("label"),
          note = it.optString("note"),
        )
      }

    val hoursArray = obj.optJSONArray("hours") ?: JSONArray()
    val hours =
      List(hoursArray.length()) { idx ->
        parseHour(hoursArray.getJSONObject(idx))
      }

    return LiturgicalOffice(
      id = obj.getString("id"),
      month = obj.getInt("month"),
      day = obj.getInt("day"),
      isAppendix = obj.optBoolean("isAppendix", false),
      dateLabel = obj.optString("dateLabel"),
      title = obj.getString("title"),
      subtitle = obj.optString("subtitle"),
      rank = LiturgicalRank.fromCode(obj.optString("rankCode")),
      rankLabel = obj.optString("rankLabel"),
      transferRule = obj.optNullableString("transferRule"),
      devotionalNotice = obj.optNullableString("devotionalNotice"),
      biography = obj.optString("biography"),
      commonRef = obj.optNullableString("commonRef"),
      crossReference = crossReference,
      hours = hours,
    )
  }

  private fun parseHour(obj: JSONObject): LiturgicalHour {
    val blocksArray = obj.optJSONArray("blocks") ?: JSONArray()
    val blocks =
      List(blocksArray.length()) { idx ->
        parseBlock(blocksArray.getJSONObject(idx))
      }
    return LiturgicalHour(
      id = obj.getString("id"),
      title = obj.getString("title"),
      blocks = blocks,
    )
  }

  private fun parseBlock(obj: JSONObject): LiturgicalBlock {
    return when (obj.getString("type")) {
      "hymn" ->
        LiturgicalBlock.Hymn(
          label = obj.optString("label"),
          isAlternative = obj.optBoolean("isAlternative", false),
          stanzas = obj.optStringList("stanzas"),
          meter = obj.optString("meter"),
          attribution = obj.optString("attribution"),
        )
      "bilingual_hymn" -> {
        val stanzasArr = obj.optJSONArray("stanzas") ?: JSONArray()
        val stanzas =
          List(stanzasArr.length()) { idx ->
            val stanzaObj = stanzasArr.getJSONObject(idx)
            BilingualStanza(
              left = stanzaObj.optString("left"),
              right = stanzaObj.optString("right"),
            )
          }
        LiturgicalBlock.BilingualHymn(
          label = obj.optString("label"),
          stanzas = stanzas,
          meter = obj.optString("meter"),
          attribution = obj.optString("attribution"),
        )
      }
      "antiphon" ->
        LiturgicalBlock.Antiphon(
          section = obj.optString("section"),
          label = obj.optString("label"),
          text = obj.optString("text"),
        )
      "psalm" ->
        LiturgicalBlock.Psalm(
          title = obj.optString("title"),
          stanzas = obj.optStringList("stanzas"),
        )
      "versicle" ->
        LiturgicalBlock.Versicle(
          verse = obj.optString("verse"),
          response = obj.optString("response"),
        )
      "reading" ->
        LiturgicalBlock.Reading(
          label = obj.optString("label"),
          isAlternative = obj.optBoolean("isAlternative", false),
          source = obj.optString("source"),
          citation = obj.optString("citation"),
          theme = obj.optString("theme"),
          paragraphs = obj.optStringList("paragraphs"),
        )
      "responsory" ->
        LiturgicalBlock.Responsory(
          label = obj.optString("label"),
          isAlternative = obj.optBoolean("isAlternative", false),
          citation = obj.optString("citation"),
          stanzas = obj.optStringList("stanzas"),
        )
      "intercessions" -> {
        val petitionsArr = obj.optJSONArray("petitions") ?: JSONArray()
        val petitions =
          List(petitionsArr.length()) { idx ->
            val pObj = petitionsArr.getJSONObject(idx)
            PetitionItem(
              lead = pObj.optString("lead"),
              reply = pObj.optString("reply"),
            )
          }
        LiturgicalBlock.Intercessions(
          intro = obj.optString("intro"),
          responseCue = obj.optString("responseCue"),
          petitions = petitions,
          closing = obj.optString("closing"),
        )
      }
      "prayer" ->
        LiturgicalBlock.Prayer(
          label = obj.optString("label"),
          isAlternative = obj.optBoolean("isAlternative", false),
          lines = obj.optStringList("lines"),
        )
      "rubric" -> LiturgicalBlock.Rubric(text = obj.optString("text"))
      "cross_reference" ->
        LiturgicalBlock.CrossReference(
          targetOfficeId = obj.optString("targetOfficeId"),
          label = obj.optString("label"),
          note = obj.optString("note"),
        )
      else -> LiturgicalBlock.Rubric(text = obj.optString("text"))
    }
  }

  private fun JSONObject.optStringList(key: String): List<String> {
    val array = optJSONArray(key) ?: return emptyList()
    return List(array.length()) { idx -> array.getString(idx) }
  }

  private fun JSONObject.optNullableString(key: String): String? {
    if (!has(key) || isNull(key)) return null
    return getString(key).takeIf { it.isNotBlank() }
  }
}
