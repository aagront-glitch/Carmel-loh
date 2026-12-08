package com.example.domain

import com.example.model.LiturgicalOffice
import com.example.model.LiturgicalRank
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

enum class LiturgicalSeason {
  ADVENT,
  CHRISTMAS,
  LENT,
  EASTER,
  ORDINARY_TIME,
}

data class LiturgicalDayContext(
  val date: LiturgicalDate,
  val season: LiturgicalSeason,
  val seasonLabel: String,
  val isSunday: Boolean,
  val isAshWednesday: Boolean,
  val isHolyWeek: Boolean,
  val isEasterTriduum: Boolean,
  val isEasterOctave: Boolean,
  val isChristmasOctave: Boolean,
  val isPrivilegedAdventWeekday: Boolean,
  val isSacredHeart: Boolean,
  val alleluiaRule: String,
  val commemorationRule: String?,
  val universalCelebration: UniversalCelebration? = null,
) {
  val isLent: Boolean
    get() = season == LiturgicalSeason.LENT

  val isEasterSeason: Boolean
    get() = season == LiturgicalSeason.EASTER
}

data class LiturgicalDate(
  val year: Int,
  val month: Int,
  val day: Int,
) : Comparable<LiturgicalDate> {

  fun toCalendar(): Calendar {
    return Calendar.getInstance().apply {
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
    }
  }

  fun addDays(days: Int): LiturgicalDate {
    val cal = toCalendar()
    cal.add(Calendar.DAY_OF_MONTH, days)
    return fromCalendar(cal)
  }

  fun dayOfWeek(): Int = toCalendar().get(Calendar.DAY_OF_WEEK)

  fun daysInMonth(): Int = toCalendar().getActualMaximum(Calendar.DAY_OF_MONTH)

  fun formattedFull(locale: Locale = Locale.US): String {
    val symbols = DateFormatSymbols(locale)
    val cal = toCalendar()
    val weekday = symbols.weekdays[cal.get(Calendar.DAY_OF_WEEK)]
    val monthName = symbols.months[month - 1]
    return "$weekday, $monthName $day, $year"
  }

  fun formattedShortMonthDay(locale: Locale = Locale.US): String {
    val symbols = DateFormatSymbols(locale)
    val monthName = symbols.months[month - 1]
    return "$monthName $day"
  }

  fun formattedMonthYear(locale: Locale = Locale.US): String {
    val symbols = DateFormatSymbols(locale)
    val monthName = symbols.months[month - 1]
    return "$monthName $year"
  }

  override fun compareTo(other: LiturgicalDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  companion object {
    fun today(): LiturgicalDate = fromCalendar(Calendar.getInstance())

    fun fromCalendar(calendar: Calendar): LiturgicalDate =
      LiturgicalDate(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH),
      )

    fun parseIso(value: String?): LiturgicalDate? {
      if (value.isNullOrBlank()) return null
      val parts = value.split("-")
      if (parts.size != 3) return null
      val y = parts[0].toIntOrNull() ?: return null
      val m = parts[1].toIntOrNull() ?: return null
      val d = parts[2].toIntOrNull() ?: return null
      if (m !in 1..12 || d !in 1..31) return null
      return LiturgicalDate(y, m, d)
    }
  }

  fun toIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
}

data class ResolvedOffice(
  val office: LiturgicalOffice,
  val observedDate: LiturgicalDate,
  val transferredFromNote: String? = null,
  val isSuppressed: Boolean = false,
  val observanceNote: String? = null,
)

data class CalendarDayCell(
  val date: LiturgicalDate?,
  val dayNumber: Int?,
  val isToday: Boolean,
  val resolvedOffices: List<ResolvedOffice>,
  val universalCelebration: UniversalCelebration? = null,
)

object LiturgicalCalendarResolver {

  private val PARENTHETICAL_ALLELUIA_REGEX = Regex("""\s*\(alleluia\)""", RegexOption.IGNORE_CASE)

  /**
   * Applies Rules.pdf Part Two §2 ("An Alleluia in parentheses means it is added during
   * the Easter Season, but not at other times. The Alleluia is omitted during Lent.").
   */
  fun formatSeasonalAlleluia(text: String, season: LiturgicalSeason?): String {
    if (season == null || !PARENTHETICAL_ALLELUIA_REGEX.containsMatchIn(text)) return text
    return if (season == LiturgicalSeason.EASTER) {
      PARENTHETICAL_ALLELUIA_REGEX.replace(text) { matchResult ->
        val precedingChar = text.getOrNull(matchResult.range.first - 1)
        when {
          precedingChar == null -> "Alleluia"
          precedingChar in charArrayOf(',', ';', ':', '—', '-') -> " alleluia"
          else -> ", alleluia"
        }
      }
    } else {
      PARENTHETICAL_ALLELUIA_REGEX.replace(text, "")
    }
  }

  /**
   * Computes Gregorian Easter Sunday using the Anonymous Gregorian Computus.
   */
  fun computeEasterSunday(year: Int): LiturgicalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = ((h + l - 7 * m + 114) % 31) + 1
    return LiturgicalDate(year = year, month = month, day = day)
  }

  fun computeFirstSundayOfAdvent(year: Int): LiturgicalDate {
    for (day in 27..30) {
      val d = LiturgicalDate(year, 11, day)
      if (d.dayOfWeek() == Calendar.SUNDAY) return d
    }
    for (day in 1..3) {
      val d = LiturgicalDate(year, 12, day)
      if (d.dayOfWeek() == Calendar.SUNDAY) return d
    }
    return LiturgicalDate(year, 11, 30)
  }

  private fun computeEpiphanyUS(year: Int): LiturgicalDate {
    for (day in 2..8) {
      val d = LiturgicalDate(year, 1, day)
      if (d.dayOfWeek() == Calendar.SUNDAY) return d
    }
    return LiturgicalDate(year, 1, 6)
  }

  fun describeDay(date: LiturgicalDate): LiturgicalDayContext {
    val year = date.year
    val easter = computeEasterSunday(year)
    val ashWednesday = easter.addDays(-46)
    val palmSunday = easter.addDays(-7)
    val holySaturday = easter.addDays(-1)
    val triduumStart = easter.addDays(-3)
    val easterOctaveEnd = easter.addDays(7)
    val pentecost = easter.addDays(49)
    val sacredHeart = easter.addDays(68)
    val firstAdvent = computeFirstSundayOfAdvent(year)
    val epiphany = computeEpiphanyUS(year)
    val baptismOfTheLord = if (epiphany.day >= 7) epiphany.addDays(1) else epiphany.addDays(7)

    val isSunday = date.dayOfWeek() == Calendar.SUNDAY
    val isAshWednesday = date == ashWednesday
    val isHolyWeek = date >= palmSunday && date <= holySaturday
    val isEasterTriduum = date >= triduumStart && date <= easter
    val isEasterOctave = date >= easter && date <= easterOctaveEnd
    val isChristmasOctave = (date.month == 12 && date.day >= 25) || (date.month == 1 && date.day == 1)
    val isPrivilegedAdventWeekday = date.month == 12 && date.day in 17..24 && !isSunday
    val isSacredHeart = date == sacredHeart

    val season =
      when {
        date >= firstAdvent && date <= LiturgicalDate(year, 12, 24) -> LiturgicalSeason.ADVENT
        (date.month == 12 && date.day >= 25) ||
          (date >= LiturgicalDate(year, 1, 1) && date <= baptismOfTheLord) -> LiturgicalSeason.CHRISTMAS
        date >= ashWednesday && date <= holySaturday -> LiturgicalSeason.LENT
        date >= easter && date <= pentecost -> LiturgicalSeason.EASTER
        else -> LiturgicalSeason.ORDINARY_TIME
      }

    val seasonLabel =
      when (season) {
        LiturgicalSeason.ADVENT -> "Advent"
        LiturgicalSeason.CHRISTMAS -> "Christmas Season"
        LiturgicalSeason.LENT -> "Lent"
        LiturgicalSeason.EASTER -> "Easter Season"
        LiturgicalSeason.ORDINARY_TIME -> "Ordinary Time"
      }

    val alleluiaRule =
      when (season) {
        LiturgicalSeason.LENT -> "Lent: Alleluia is omitted in all prayers, verses, and antiphons."
        LiturgicalSeason.EASTER -> "Easter Season: Parenthetical (alleluia) is added."
        else -> "Outside Easter Season: Parenthetical (alleluia) is omitted."
      }

    val commemorationRule =
      when {
        isAshWednesday ->
          "Ash Wednesday: Feasts and memorials of saints are omitted (GILH #231, #237)."
        isHolyWeek ->
          "Holy Week: Memorials of saints are disregarded (GILH #237)."
        isEasterOctave ->
          "Octave of Easter: Feasts and memorials of saints are omitted (GILH #231, #237)."
        isPrivilegedAdventWeekday ->
          "Privileged Advent Weekday (Dec 17–24): Obligatory memorials are observed only as optional memorials / commemorations (GILH #238–239)."
        isChristmasOctave && !(date.month == 12 && date.day == 25) && !(date.month == 1 && date.day == 1) ->
          "Octave of Christmas: Obligatory memorials are treated as optional memorials / commemorations (GILH #238–239)."
        season == LiturgicalSeason.LENT ->
          "Weekday of Lent: Obligatory memorials are treated as optional memorials / commemorations (GILH #238–239)."
        else -> null
      }

    return LiturgicalDayContext(
      date = date,
      season = season,
      seasonLabel = seasonLabel,
      isSunday = isSunday,
      isAshWednesday = isAshWednesday,
      isHolyWeek = isHolyWeek,
      isEasterTriduum = isEasterTriduum,
      isEasterOctave = isEasterOctave,
      isChristmasOctave = isChristmasOctave,
      isPrivilegedAdventWeekday = isPrivilegedAdventWeekday,
      isSacredHeart = isSacredHeart,
      alleluiaRule = alleluiaRule,
      commemorationRule = commemorationRule,
      universalCelebration = GeneralCalendarCelebrations.forDate(date),
    )
  }

  /**
   * Resolves the base observed date for a fixed Carmelite office in [year], applying Carmelite
   * transfer rules for March 19, November 15, and December 14 while keeping July 16 and October 15
   * fixed even on Sundays.
   */
  private fun resolveBaseObservedDateForYear(office: LiturgicalOffice, year: Int): ResolvedOffice? {
    if (office.isAppendix || office.month <= 0 || office.day <= 0) return null

    // March 19: Saint Joseph
    if (office.month == 3 && office.day == 19) {
      val mar19 = LiturgicalDate(year, 3, 19)
      val easter = computeEasterSunday(year)
      val palmSunday = easter.addDays(-7)
      val octaveEnd = easter.addDays(7)
      return when {
        mar19 >= palmSunday && mar19 <= octaveEnd -> {
          val mondayAfterOctave = easter.addDays(8)
          ResolvedOffice(
            office = office,
            observedDate = mondayAfterOctave,
            transferredFromNote = "Transferred from March 19 (Holy Week / Octave of Easter)",
          )
        }
        mar19.dayOfWeek() == Calendar.SUNDAY -> {
          ResolvedOffice(
            office = office,
            observedDate = LiturgicalDate(year, 3, 20),
            transferredFromNote = "Transferred from March 19 (Sunday of Lent)",
          )
        }
        else -> ResolvedOffice(office = office, observedDate = mar19)
      }
    }

    // November 15: All Carmelite Souls
    if (office.month == 11 && office.day == 15) {
      val nov15 = LiturgicalDate(year, 11, 15)
      return if (nov15.dayOfWeek() == Calendar.SUNDAY) {
        ResolvedOffice(
          office = office,
          observedDate = LiturgicalDate(year, 11, 16),
          transferredFromNote = "Transferred from November 15 (Sunday)",
        )
      } else {
        ResolvedOffice(office = office, observedDate = nov15)
      }
    }

    // December 14: Saint John of the Cross
    if (office.month == 12 && office.day == 14) {
      val dec14 = LiturgicalDate(year, 12, 14)
      return if (dec14.dayOfWeek() == Calendar.SUNDAY) {
        ResolvedOffice(
          office = office,
          observedDate = LiturgicalDate(year, 12, 15),
          transferredFromNote = "Transferred from December 14 (Sunday)",
        )
      } else {
        ResolvedOffice(office = office, observedDate = dec14)
      }
    }

    // July 16 (Our Lady of Mount Carmel), October 15 (Saint Teresa of Jesus), and all others
    // are observed on their assigned calendar dates (including Sundays for July 16 and Oct 15).
    return ResolvedOffice(
      office = office,
      observedDate = LiturgicalDate(year, office.month, office.day),
    )
  }

  private fun applyPrecedenceRulesForDay(
    date: LiturgicalDate,
    dayList: List<ResolvedOffice>,
  ): List<ResolvedOffice> {
    if (dayList.isEmpty()) return emptyList()
    val ctx = describeDay(date)

    // Evaluate Solemnities and Feasts first so we know if an active Solemnity/Feast occupies the day.
    val firstPass =
      dayList.map { item ->
        when (item.office.rank) {
          LiturgicalRank.SOLEMNITY -> item
          LiturgicalRank.FEAST -> {
            val suppressionReason =
              when {
                ctx.isAshWednesday -> "Ash Wednesday takes precedence over feasts (GILH #231–233)."
                ctx.isEasterTriduum -> "The Easter Triduum takes precedence over feasts (GILH #231–233)."
                ctx.isEasterOctave -> "The Octave of Easter takes precedence over feasts (GILH #231–233)."
                ctx.isSunday -> "Sunday takes precedence over feasts of saints (GILH #231–233)."
                else -> null
              }
            if (suppressionReason != null) {
              item.copy(isSuppressed = true, observanceNote = suppressionReason)
            } else {
              item
            }
          }
          else -> item
        }
      }

    val hasActiveSolemnityOrFeast =
      firstPass.any {
        !it.isSuppressed &&
          (it.office.rank == LiturgicalRank.SOLEMNITY || it.office.rank == LiturgicalRank.FEAST)
      }

    val secondPass =
      firstPass.map { item ->
        if (item.office.rank == LiturgicalRank.SOLEMNITY || item.office.rank == LiturgicalRank.FEAST) {
          item
        } else {
          val suppressionReason =
            when {
              ctx.isAshWednesday -> "Ash Wednesday takes precedence over memorials (GILH #237)."
              ctx.isHolyWeek -> "Holy Week takes precedence over memorials (GILH #237)."
              ctx.isEasterOctave -> "The Octave of Easter takes precedence over memorials (GILH #237)."
              ctx.isSunday -> "Sunday takes precedence over memorials (GILH #237)."
              ctx.isSacredHeart ->
                "The Solemnity of the Most Sacred Heart of Jesus takes precedence over memorials."
              hasActiveSolemnityOrFeast ->
                "A Solemnity or Feast on this date takes precedence over memorials (GILH #237)."
              else -> null
            }

          if (suppressionReason != null) {
            item.copy(isSuppressed = true, observanceNote = suppressionReason)
          } else if (
            ctx.season == LiturgicalSeason.LENT ||
              ctx.isPrivilegedAdventWeekday ||
              ctx.isChristmasOctave
          ) {
            val note =
              if (item.office.rank == LiturgicalRank.MEMORIAL) {
                "Privileged weekday (${ctx.seasonLabel}, GILH #238–239): Obligatory memorial is treated as an optional memorial / commemoration. Office of Readings may add the saint's reading after the patristic reading; Morning and Evening Prayer may add the saint's antiphon and prayer after omitting the concluding ending."
              } else {
                "Privileged weekday (${ctx.seasonLabel}, GILH #238–239): May be observed as a commemoration (Office of Readings after the patristic reading; Morning and Evening Prayer antiphon and prayer)."
              }
            item.copy(isSuppressed = false, observanceNote = note)
          } else {
            item
          }
        }
      }

    val activeMemorialsCount = secondPass.count { !it.isSuppressed }
    return if (activeMemorialsCount > 1) {
      secondPass.map { item ->
        if (!item.isSuppressed && item.observanceNote == null) {
          item.copy(
            observanceNote =
              "Multiple optional celebrations fall on this date; you may choose one to observe."
          )
        } else {
          item
        }
      }
    } else {
      secondPass
    }
  }

  fun resolveObservedDateForYear(office: LiturgicalOffice, year: Int): ResolvedOffice? {
    val base = resolveBaseObservedDateForYear(office, year) ?: return null
    return applyPrecedenceRulesForDay(base.observedDate, listOf(base)).firstOrNull()
  }

  fun resolveOfficesForYear(offices: List<LiturgicalOffice>, year: Int): List<ResolvedOffice> {
    return offices
      .mapNotNull { resolveBaseObservedDateForYear(it, year) }
      .groupBy { it.observedDate }
      .flatMap { (date, dayList) -> applyPrecedenceRulesForDay(date, dayList) }
  }

  fun resolveOfficesForDate(
    offices: List<LiturgicalOffice>,
    date: LiturgicalDate,
  ): List<ResolvedOffice> {
    return resolveOfficesForYear(offices, date.year)
      .filter { it.observedDate == date }
  }

  fun resolveActiveOfficesForDate(
    offices: List<LiturgicalOffice>,
    date: LiturgicalDate,
  ): List<ResolvedOffice> {
    return resolveOfficesForDate(offices, date).filter { !it.isSuppressed }
  }

  fun findNextUpcomingFeast(
    offices: List<LiturgicalOffice>,
    fromDate: LiturgicalDate,
  ): ResolvedOffice? {
    val nonAppendix = offices.filter { !it.isAppendix && it.month > 0 && it.day > 0 }
    if (nonAppendix.isEmpty()) return null

    val candidates = mutableListOf<ResolvedOffice>()
    for (year in fromDate.year..(fromDate.year + 1)) {
      candidates.addAll(
        resolveOfficesForYear(nonAppendix, year).filter {
          !it.isSuppressed && it.observedDate > fromDate
        }
      )
    }
    return candidates.minByOrNull { it.observedDate }
  }

  fun buildMonthGrid(
    offices: List<LiturgicalOffice>,
    year: Int,
    month: Int,
    today: LiturgicalDate = LiturgicalDate.today(),
  ): List<CalendarDayCell> {
    val firstOfMonth = LiturgicalDate(year, month, 1)
    val firstDayOfWeekOffset = firstOfMonth.dayOfWeek() - Calendar.SUNDAY // 0 = Sun .. 6 = Sat
    val daysCount = firstOfMonth.daysInMonth()

    val resolvedByDay =
      resolveOfficesForYear(offices, year)
        .filter { it.observedDate.year == year && it.observedDate.month == month }
        .groupBy { it.observedDate.day }

    val cells = mutableListOf<CalendarDayCell>()
    repeat(firstDayOfWeekOffset) {
      cells.add(CalendarDayCell(date = null, dayNumber = null, isToday = false, resolvedOffices = emptyList()))
    }
    for (day in 1..daysCount) {
      val date = LiturgicalDate(year, month, day)
      cells.add(
        CalendarDayCell(
          date = date,
          dayNumber = day,
          isToday = date == today,
          resolvedOffices = resolvedByDay[day].orEmpty(),
          universalCelebration = GeneralCalendarCelebrations.forDate(date),
        )
      )
    }
    while (cells.size % 7 != 0) {
      cells.add(CalendarDayCell(date = null, dayNumber = null, isToday = false, resolvedOffices = emptyList()))
    }
    return cells
  }
}
