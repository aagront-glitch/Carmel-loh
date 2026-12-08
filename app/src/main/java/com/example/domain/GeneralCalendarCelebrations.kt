package com.example.domain

import com.example.model.LiturgicalRank

data class UniversalCelebration(
  val date: LiturgicalDate,
  val title: String,
  val rank: LiturgicalRank,
) {
  val rankLabel: String
    get() =
      when (rank) {
        LiturgicalRank.SOLEMNITY -> "Solemnity"
        LiturgicalRank.FEAST -> "Feast"
        else -> rank.code
      }
}

/**
 * Feasts and Solemnities for 2026 and 2027 from Universalis
 * (https://universalis.com/calendar.htm and https://universalis.com/calendar-2027.htm).
 */
object GeneralCalendarCelebrations {

  private val celebrationsByDate: Map<LiturgicalDate, UniversalCelebration> =
    listOf(
      // 2026
      UniversalCelebration(LiturgicalDate(2026, 1, 1), "Mary, the Holy Mother of God", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 1, 6), "The Epiphany of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 1, 11), "The Baptism of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 2, 2), "The Presentation of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 3, 19), "Saint Joseph, husband of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 3, 25), "The Annunciation of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 4, 25), "Saint Mark, Evangelist", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 5, 14), "The Ascension of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 5, 31), "The Most Holy Trinity", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 6, 4), "The Most Holy Body and Blood of Christ", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 6, 12), "The Most Sacred Heart of Jesus", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 6, 24), "The Nativity of Saint John the Baptist", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 6, 29), "Saints Peter and Paul, Apostles", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 7, 3), "Saint Thomas, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 7, 22), "Saint Mary Magdalen", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 7, 25), "Saint James, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 8, 6), "The Transfiguration of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 8, 10), "Saint Laurence, Deacon, Martyr", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 8, 15), "The Assumption of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 8, 24), "Saint Bartholomew, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 9, 8), "The Birthday of the Blessed Virgin Mary", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 9, 14), "The Exaltation of the Holy Cross", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 9, 21), "Saint Matthew, Apostle, Evangelist", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 9, 29), "Saints Michael, Gabriel and Raphael, Archangels", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 10, 28), "Saints Simon and Jude, Apostles", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 11, 1), "All Saints", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 11, 9), "Dedication of the Lateran Basilica", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 11, 22), "Christ the King", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 11, 30), "Saint Andrew, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 12, 8), "The Immaculate Conception of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 12, 25), "Christmas Day", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2026, 12, 26), "Saint Stephen, the first Martyr", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2026, 12, 28), "The Holy Innocents, Martyrs", LiturgicalRank.FEAST),
      // 2027
      UniversalCelebration(LiturgicalDate(2027, 1, 1), "Mary, the Holy Mother of God", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 1, 6), "The Epiphany of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 1, 10), "The Baptism of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 1, 25), "The Conversion of Saint Paul, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 2, 2), "The Presentation of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 2, 22), "Saint Peter's Chair", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 3, 19), "Saint Joseph, husband of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 4, 5), "The Annunciation of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 5, 3), "Saints Philip and James, Apostles", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 5, 6), "The Ascension of the Lord", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 5, 14), "Saint Matthias, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 5, 23), "The Most Holy Trinity", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 5, 27), "The Most Holy Body and Blood of Christ", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 5, 31), "The Visitation of the Blessed Virgin Mary", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 6, 4), "The Most Sacred Heart of Jesus", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 6, 24), "The Nativity of Saint John the Baptist", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 6, 29), "Saints Peter and Paul, Apostles", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 7, 3), "Saint Thomas, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 7, 22), "Saint Mary Magdalen", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 8, 6), "The Transfiguration of the Lord", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 8, 10), "Saint Laurence, Deacon, Martyr", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 8, 15), "The Assumption of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 8, 24), "Saint Bartholomew, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 9, 8), "The Birthday of the Blessed Virgin Mary", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 9, 14), "The Exaltation of the Holy Cross", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 9, 21), "Saint Matthew, Apostle, Evangelist", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 9, 29), "Saints Michael, Gabriel and Raphael, Archangels", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 10, 18), "Saint Luke, Evangelist", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 10, 28), "Saints Simon and Jude, Apostles", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 11, 1), "All Saints", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 11, 9), "Dedication of the Lateran Basilica", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 11, 21), "Christ the King", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 11, 30), "Saint Andrew, Apostle", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 12, 8), "The Immaculate Conception of the Blessed Virgin Mary", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 12, 25), "Christmas Day", LiturgicalRank.SOLEMNITY),
      UniversalCelebration(LiturgicalDate(2027, 12, 27), "Saint John, Apostle, Evangelist", LiturgicalRank.FEAST),
      UniversalCelebration(LiturgicalDate(2027, 12, 28), "The Holy Innocents, Martyrs", LiturgicalRank.FEAST),
    ).associateBy { it.date }

  fun forDate(date: LiturgicalDate): UniversalCelebration? = celebrationsByDate[date]

  fun allForYear(year: Int): List<UniversalCelebration> =
    celebrationsByDate.values.filter { it.date.year == year }.sortedBy { it.date }
}
