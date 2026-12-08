package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.test.core.app.ApplicationProvider
import com.example.data.LiturgicalRepository
import com.example.data.UserPreferencesRepository
import com.example.domain.GeneralCalendarCelebrations
import com.example.domain.LiturgicalCalendarResolver
import com.example.domain.LiturgicalDate
import com.example.domain.LiturgicalSeason
import com.example.model.LiturgicalRank
import com.example.ui.CarmelViewModel
import com.example.ui.theme.DailyCarmelPrayersTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CarmelCalendarTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun repository_loadsAll81Offices_withPreservedSaintsAndPocketAdditions() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val offices = LiturgicalRepository(context).loadAllOffices()

    assertEquals(81, offices.size)
    assertEquals(1, offices.count { it.isAppendix })
    assertEquals(80, offices.count { !it.isAppendix })

    for (office in offices) {
      assertTrue("Office ${office.id} should have hours", office.hours.isNotEmpty())
      for (hour in office.hours) {
        assertTrue(
          "Hour ${hour.id} in ${office.id} should have blocks",
          hour.blocks.isNotEmpty(),
        )
      }
    }

    // Verify all Obligatory Memorials match the reference table
    val expectedObligatoryIds = setOf(
      "may_25_mary_magdalen_de_pazzi",
      "jul_13_teresa_of_los_andes",
      "jul_23_mother_of_divine_grace",
      "aug_07_albert_of_trapani",
      "aug_09_teresa_benedicta",
      "aug_25_mary_of_jesus_crucified",
      "sep_01_teresa_margaret_redi",
      "nov_08_elizabeth_of_the_trinity",
      "nov_13_frances_xavier_cabrini",
      "nov_15_all_carmelite_souls",
      "nov_19_raphael_kalinowski",
      "dec_11_maria_maravillas_of_jesus",
    )
    val actualObligatory = offices.filter { !it.isAppendix && it.rank == LiturgicalRank.MEMORIAL }
    assertEquals(expectedObligatoryIds, actualObligatory.map { it.id }.toSet())
    assertTrue(actualObligatory.all { it.rankLabel == "Obligatory Memorial" })

    // Verify corrected Optional Memorials match the reference table
    val expectedOptionalIds = listOf(
      "jun_07_anne_of_st_bartholomew",
      "jun_14_elisha",
      "jun_14_maria_candida",
      "jul_17_teresa_of_st_augustine",
      "sep_12_mary_of_jesus",
      "nov_29_denis_and_redemptus",
    )
    for (optionalId in expectedOptionalIds) {
      val office = offices.first { it.id == optionalId }
      assertEquals(LiturgicalRank.OPTIONAL_MEMORIAL, office.rank)
      assertEquals("Optional Memorial", office.rankLabel)
    }
    assertTrue(
      offices
        .filter { !it.isAppendix && it.rank == LiturgicalRank.OPTIONAL_MEMORIAL }
        .all { it.rankLabel == "Optional Memorial" }
    )

    // Pre-existing saints preserved untouched on their original dates
    assertEquals(1, offices.first { it.id == "jan_03_kuriakos_elias_chavara" }.month)
    assertEquals(3, offices.first { it.id == "jan_03_kuriakos_elias_chavara" }.day)
    assertEquals(4, offices.first { it.id == "apr_01_nuno_alvares_pereira" }.month)
    assertEquals(1, offices.first { it.id == "apr_01_nuno_alvares_pereira" }.day)
    assertEquals(11, offices.first { it.id == "nov_06_josepha_naval_girbes" }.month)
    assertEquals(6, offices.first { it.id == "nov_06_josepha_naval_girbes" }.day)

    // Existing multi-entry and cross-reference checks
    val june14 = offices.filter { it.month == 6 && it.day == 14 }
    assertEquals(2, june14.size)

    val july24 = offices.filter { it.month == 7 && it.day == 24 }
    assertEquals(3, july24.size)

    val apr28 = offices.filter { it.month == 4 && it.day == 28 }
    assertEquals(3, apr28.size)

    val aug26 = offices.first { it.month == 8 && it.day == 26 }
    assertEquals("oct_15_teresa_of_jesus", aug26.crossReference?.targetOfficeId)
    assertTrue(offices.any { it.id == "oct_15_teresa_of_jesus" })
  }

  @Test
  fun calendarResolver_appliesCarmeliteTransferAndGilhRulesAccurately() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val offices = LiturgicalRepository(context).loadAllOffices()

    // Easter dates
    assertEquals(LiturgicalDate(2024, 3, 31), LiturgicalCalendarResolver.computeEasterSunday(2024))
    assertEquals(LiturgicalDate(2025, 4, 20), LiturgicalCalendarResolver.computeEasterSunday(2025))
    assertEquals(LiturgicalDate(2008, 3, 23), LiturgicalCalendarResolver.computeEasterSunday(2008))

    // March 19, 2023 is Sunday of Lent -> transferred to March 20, 2023
    assertTrue(
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2023, 3, 19))
        .isEmpty()
    )
    val mar20_2023 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2023, 3, 20))
    assertEquals(1, mar20_2023.size)
    assertEquals(3, mar20_2023.first().office.month)
    assertEquals(19, mar20_2023.first().office.day)
    assertNotNull(mar20_2023.first().transferredFromNote)

    // March 19, 2008 falls in Holy Week (Easter is March 23, 2008) -> Monday after Octave = March 31
    assertTrue(
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2008, 3, 19))
        .isEmpty()
    )
    val mar31_2008 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2008, 3, 31))
    assertEquals(1, mar31_2008.size)
    assertEquals(3, mar31_2008.first().office.month)

    // July 16, 2023 is Sunday -> NOT transferred
    val jul16_2023 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2023, 7, 16))
    assertEquals(1, jul16_2023.size)
    assertEquals(7, jul16_2023.first().office.month)
    assertFalse(jul16_2023.first().isSuppressed)

    // October 15, 2023 is Sunday -> NOT transferred
    val oct15_2023 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2023, 10, 15))
    assertEquals(1, oct15_2023.size)
    assertEquals("oct_15_teresa_of_jesus", oct15_2023.first().office.id)
    assertFalse(oct15_2023.first().isSuppressed)

    // November 15, 2026 is Sunday -> transferred to November 16, 2026
    assertTrue(
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2026, 11, 15))
        .isEmpty()
    )
    val nov16_2026 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2026, 11, 16))
    assertEquals(1, nov16_2026.size)
    assertEquals("nov_15_all_carmelite_souls", nov16_2026.first().office.id)
    assertFalse(nov16_2026.first().isSuppressed)

    // December 14, 2025 is Sunday -> transferred to December 15, 2025
    assertTrue(
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2025, 12, 14))
        .isEmpty()
    )
    val dec15_2025 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2025, 12, 15))
    assertEquals(1, dec15_2025.size)
    assertEquals("dec_14_john_of_the_cross", dec15_2025.first().office.id)

    // Rules.pdf GILH #237: Memorial falling on Sunday is disregarded
    val jan04_2026 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2026, 1, 4))
    assertEquals(1, jan04_2026.size)
    assertTrue(jan04_2026.first().isSuppressed)
    assertTrue(
      LiturgicalCalendarResolver.resolveActiveOfficesForDate(offices, LiturgicalDate(2026, 1, 4))
        .isEmpty()
    )

    // Rules.pdf GILH #231-233: Feast of a Saint falling on Sunday is not observed
    val oct01_2023 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2023, 10, 1))
    assertEquals(1, oct01_2023.size)
    assertTrue(oct01_2023.first().isSuppressed)

    // Rules.pdf: Sacred Heart takes precedence over Memorials (2024-06-07)
    val jun07_2024 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2024, 6, 7))
    assertEquals(1, jun07_2024.size)
    assertTrue(jun07_2024.first().isSuppressed)

    // Rules.pdf GILH #238-239: Lenten weekday memorial gets commemoration rule
    val apr01_2025 =
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, LiturgicalDate(2025, 4, 1))
    assertEquals(1, apr01_2025.size)
    assertFalse(apr01_2025.first().isSuppressed)
    assertTrue(apr01_2025.first().observanceNote?.contains("GILH #238–239") == true)

    // Rules.pdf Part Two §2: Seasonal Alleluia formatting
    val sampleAntiphon = "He is good to those who seek him (alleluia)."
    assertEquals(
      "He is good to those who seek him, alleluia.",
      LiturgicalCalendarResolver.formatSeasonalAlleluia(sampleAntiphon, LiturgicalSeason.EASTER),
    )
    assertEquals(
      "He is good to those who seek him.",
      LiturgicalCalendarResolver.formatSeasonalAlleluia(sampleAntiphon, LiturgicalSeason.LENT),
    )
    assertEquals(
      "He is good to those who seek him.",
      LiturgicalCalendarResolver.formatSeasonalAlleluia(sampleAntiphon, LiturgicalSeason.ORDINARY_TIME),
    )

    // Next upcoming feast from July 15 -> July 16
    val nextFromJul15 =
      LiturgicalCalendarResolver.findNextUpcomingFeast(offices, LiturgicalDate(2026, 7, 15))
    assertEquals(7, nextFromJul15?.observedDate?.month)
    assertEquals(16, nextFromJul15?.observedDate?.day)
  }

  @Test
  fun ui_todaysPrayers_fontControls_and_backToHomeNavigation() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val viewModel =
      CarmelViewModel(
        liturgicalRepository = LiturgicalRepository(context),
        preferencesRepository = UserPreferencesRepository(context),
        initialToday = LiturgicalDate(2026, 7, 16),
      )

    composeRule.setContent {
      DailyCarmelPrayersTheme {
        DailyCarmelPrayersApp(viewModel = viewModel)
      }
    }

    composeRule.waitUntil(timeoutMillis = 5_000) {
      !viewModel.uiState.value.isLoading
    }

    // Open Today's Prayers
    composeRule.onNodeWithTag("open_todays_prayers_button").assertIsDisplayed().performClick()

    // Seasonal pacing card and guide toggle are visible
    composeRule.onNodeWithTag("seasonal_pacing_card").assertIsDisplayed()
    composeRule.onNodeWithTag("pacing_guide_toggle").assertIsDisplayed()

    // Reader controls & Back to Home are visible
    composeRule.onNodeWithTag("font_scale_label").assertIsDisplayed().assertTextEquals("100%")
    composeRule.onNodeWithTag("increase_font_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("font_scale_label").assertTextEquals("110%")
    composeRule.onNodeWithTag("decrease_font_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("font_scale_label").assertTextEquals("100%")

    // Back to Home returns to HomeScreen
    composeRule.onNodeWithTag("back_to_home_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("home_lazy_list").assertIsDisplayed()
    composeRule.onNodeWithTag("home_lazy_list").performScrollToKey("choose_particular_day")
    composeRule.onNodeWithTag("open_calendar_button").assertIsDisplayed()
  }

  @Test
  fun ui_emptyTodayShowsNextUpcomingFeast_and_calendarSelectsDate() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val viewModel =
      CarmelViewModel(
        liturgicalRepository = LiturgicalRepository(context),
        preferencesRepository = UserPreferencesRepository(context),
        initialToday = LiturgicalDate(2026, 7, 14),
      )

    composeRule.setContent {
      DailyCarmelPrayersTheme {
        DailyCarmelPrayersApp(viewModel = viewModel)
      }
    }

    composeRule.waitUntil(timeoutMillis = 5_000) {
      !viewModel.uiState.value.isLoading
    }

    composeRule.onNodeWithTag("no_proper_today_card").assertIsDisplayed()
    composeRule.onNodeWithTag("next_feast_card").assertIsDisplayed()

    composeRule.onNodeWithTag("home_lazy_list").performScrollToKey("choose_particular_day")
    composeRule.onNodeWithTag("open_calendar_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("calendar_month_grid").assertIsDisplayed()
    composeRule.onNodeWithTag("calendar_day_16").performClick()
    composeRule.onNodeWithTag("calendar_month_title").assertIsDisplayed()
  }

  @Test
  fun universalis2026And2027_containsOnlyFeastsAndSolemnities() {
    val celebrations2026 = GeneralCalendarCelebrations.allForYear(2026)
    val celebrations2027 = GeneralCalendarCelebrations.allForYear(2027)

    assertEquals(33, celebrations2026.size)
    assertEquals(37, celebrations2027.size)
    assertTrue(
      (celebrations2026 + celebrations2027).all {
        it.rank == LiturgicalRank.SOLEMNITY || it.rank == LiturgicalRank.FEAST
      }
    )

    // Spot-check 2026 & 2027 Feasts and Solemnities
    val dec08_2026 = LiturgicalCalendarResolver.describeDay(LiturgicalDate(2026, 12, 8)).universalCelebration
    assertEquals(LiturgicalRank.SOLEMNITY, dec08_2026?.rank)
    assertEquals("Solemnity", dec08_2026?.rankLabel)
    assertEquals("The Immaculate Conception of the Blessed Virgin Mary", dec08_2026?.title)

    val aug06_2026 = LiturgicalCalendarResolver.describeDay(LiturgicalDate(2026, 8, 6)).universalCelebration
    assertEquals(LiturgicalRank.FEAST, aug06_2026?.rank)
    assertEquals("Feast", aug06_2026?.rankLabel)

    val apr05_2027 = LiturgicalCalendarResolver.describeDay(LiturgicalDate(2027, 4, 5)).universalCelebration
    assertEquals(LiturgicalRank.SOLEMNITY, apr05_2027?.rank)
    assertEquals("The Annunciation of the Lord", apr05_2027?.title)

    val may31_2027 = LiturgicalCalendarResolver.describeDay(LiturgicalDate(2027, 5, 31)).universalCelebration
    assertEquals(LiturgicalRank.FEAST, may31_2027?.rank)
    assertEquals("The Visitation of the Blessed Virgin Mary", may31_2027?.title)

    // Non-Feast/Solemnity dates and other years are excluded
    assertNull(GeneralCalendarCelebrations.forDate(LiturgicalDate(2025, 12, 8)))
    assertNull(GeneralCalendarCelebrations.forDate(LiturgicalDate(2028, 12, 8)))
    assertNull(GeneralCalendarCelebrations.forDate(LiturgicalDate(2026, 11, 2)))
    assertNull(GeneralCalendarCelebrations.forDate(LiturgicalDate(2026, 12, 7)))
  }

  @Test
  fun ui_openingOnUniversalisSolemnityOrFeast_labelsDisplayedDate() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val viewModel =
      CarmelViewModel(
        liturgicalRepository = LiturgicalRepository(context),
        preferencesRepository = UserPreferencesRepository(context),
        initialToday = LiturgicalDate(2026, 12, 8),
      )

    composeRule.setContent {
      DailyCarmelPrayersTheme {
        DailyCarmelPrayersApp(viewModel = viewModel)
      }
    }

    composeRule.waitUntil(timeoutMillis = 5_000) {
      !viewModel.uiState.value.isLoading
    }

    composeRule
      .onNodeWithTag("home_date_label")
      .assertIsDisplayed()
      .assertTextContains("SOLEMNITY", substring = true)
    composeRule
      .onNodeWithTag("home_day_celebration_badge")
      .assertIsDisplayed()
      .assertTextEquals("Solemnity • The Immaculate Conception of the Blessed Virgin Mary")

    composeRule.onNodeWithTag("home_lazy_list").performScrollToKey("choose_particular_day")
    composeRule.onNodeWithTag("open_calendar_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("calendar_day_8").performClick()
    composeRule.onNodeWithTag("calendar_lazy_list").performScrollToKey("selected_header")
    composeRule
      .onNodeWithTag("calendar_day_celebration_badge")
      .assertIsDisplayed()
      .assertTextEquals("Solemnity • The Immaculate Conception of the Blessed Virgin Mary")
  }
}
