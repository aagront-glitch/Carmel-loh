package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LiturgicalRepository
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.domain.CalendarDayCell
import com.example.domain.LiturgicalCalendarResolver
import com.example.domain.LiturgicalDate
import com.example.domain.LiturgicalDayContext
import com.example.domain.ResolvedOffice
import com.example.model.LiturgicalOffice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CarmelUiState(
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val today: LiturgicalDate = LiturgicalDate.today(),
  val todayDayContext: LiturgicalDayContext = LiturgicalCalendarResolver.describeDay(today),
  val allOffices: List<LiturgicalOffice> = emptyList(),
  val todayOffices: List<ResolvedOffice> = emptyList(),
  val todaySuppressedOffices: List<ResolvedOffice> = emptyList(),
  val nextUpcomingFeast: ResolvedOffice? = null,
  val appendixOffice: LiturgicalOffice? = null,
  val displayedYear: Int = LiturgicalDate.today().year,
  val displayedMonth: Int = LiturgicalDate.today().month,
  val selectedDate: LiturgicalDate = LiturgicalDate.today(),
  val selectedDateContext: LiturgicalDayContext = LiturgicalCalendarResolver.describeDay(selectedDate),
  val monthCells: List<CalendarDayCell> = emptyList(),
  val selectedDateOffices: List<ResolvedOffice> = emptyList(),
  val searchQuery: String = "",
  val showBookmarksOnly: Boolean = false,
  val fontScale: Float = UserPreferences.DEFAULT_FONT_SCALE,
  val bookmarkedIds: Set<String> = emptySet(),
) {
  val regularOffices: List<LiturgicalOffice>
    get() = allOffices.filter { !it.isAppendix }

  val filteredDirectoryOffices: List<LiturgicalOffice>
    get() {
      val query = searchQuery.trim().lowercase()
      return regularOffices.filter { office ->
        val matchesBookmark = !showBookmarksOnly || bookmarkedIds.contains(office.id)
        val matchesQuery =
          query.isEmpty() ||
            office.title.lowercase().contains(query) ||
            office.subtitle.lowercase().contains(query) ||
            office.dateLabel.lowercase().contains(query) ||
            office.rankLabel.lowercase().contains(query)
        matchesBookmark && matchesQuery
      }
    }
}

class CarmelViewModel(
  private val liturgicalRepository: LiturgicalRepository,
  private val preferencesRepository: UserPreferencesRepository,
  initialToday: LiturgicalDate = LiturgicalDate.today(),
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      CarmelUiState(
        today = initialToday,
        todayDayContext = LiturgicalCalendarResolver.describeDay(initialToday),
        displayedYear = initialToday.year,
        displayedMonth = initialToday.month,
        selectedDate = initialToday,
        selectedDateContext = LiturgicalCalendarResolver.describeDay(initialToday),
      )
    )
  val uiState: StateFlow<CarmelUiState> = _uiState.asStateFlow()

  init {
    loadData()
    observePreferences()
  }

  private fun loadData() {
    viewModelScope.launch {
      try {
        val offices = liturgicalRepository.loadAllOffices()
        _uiState.update { state ->
          val allToday = LiturgicalCalendarResolver.resolveOfficesForDate(offices, state.today)
          val todayOffices = allToday.filter { !it.isSuppressed }
          val todaySuppressed = allToday.filter { it.isSuppressed }
          val nextFeast =
            LiturgicalCalendarResolver.findNextUpcomingFeast(offices, state.today)
          val appendix = offices.firstOrNull { it.isAppendix }
          val monthCells =
            LiturgicalCalendarResolver.buildMonthGrid(
              offices = offices,
              year = state.displayedYear,
              month = state.displayedMonth,
              today = state.today,
            )
          val selectedOffices =
            LiturgicalCalendarResolver.resolveOfficesForDate(offices, state.selectedDate)

          state.copy(
            isLoading = false,
            errorMessage = null,
            todayDayContext = LiturgicalCalendarResolver.describeDay(state.today),
            allOffices = offices,
            todayOffices = todayOffices,
            todaySuppressedOffices = todaySuppressed,
            nextUpcomingFeast = nextFeast,
            appendixOffice = appendix,
            monthCells = monthCells,
            selectedDateOffices = selectedOffices,
            selectedDateContext = LiturgicalCalendarResolver.describeDay(state.selectedDate),
          )
        }
      } catch (e: Exception) {
        _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Error") }
      }
    }
  }

  private fun observePreferences() {
    viewModelScope.launch {
      preferencesRepository.preferencesFlow.collect { prefs ->
        _uiState.update { state ->
          state.copy(
            fontScale = prefs.fontScale,
            bookmarkedIds = prefs.bookmarkedIds,
          )
        }
      }
    }
  }

  fun selectDate(date: LiturgicalDate) {
    _uiState.update { state ->
      val monthChanged =
        date.year != state.displayedYear || date.month != state.displayedMonth
      val newCells =
        if (monthChanged) {
          LiturgicalCalendarResolver.buildMonthGrid(
            offices = state.allOffices,
            year = date.year,
            month = date.month,
            today = state.today,
          )
        } else {
          state.monthCells
        }
      state.copy(
        displayedYear = date.year,
        displayedMonth = date.month,
        selectedDate = date,
        selectedDateContext = LiturgicalCalendarResolver.describeDay(date),
        monthCells = newCells,
        selectedDateOffices =
          LiturgicalCalendarResolver.resolveOfficesForDate(state.allOffices, date),
      )
    }
  }

  fun previousMonth() {
    _uiState.update { state ->
      val (newYear, newMonth) =
        if (state.displayedMonth == 1) {
          state.displayedYear - 1 to 12
        } else {
          state.displayedYear to state.displayedMonth - 1
        }
      updateMonthInternal(state, newYear, newMonth)
    }
  }

  fun nextMonth() {
    _uiState.update { state ->
      val (newYear, newMonth) =
        if (state.displayedMonth == 12) {
          state.displayedYear + 1 to 1
        } else {
          state.displayedYear to state.displayedMonth + 1
        }
      updateMonthInternal(state, newYear, newMonth)
    }
  }

  fun jumpToTodayMonth() {
    selectDate(_uiState.value.today)
  }

  private fun updateMonthInternal(
    state: CarmelUiState,
    newYear: Int,
    newMonth: Int,
  ): CarmelUiState {
    val newCells =
      LiturgicalCalendarResolver.buildMonthGrid(
        offices = state.allOffices,
        year = newYear,
        month = newMonth,
        today = state.today,
      )
    val clampedDay =
      state.selectedDate.day.coerceAtMost(LiturgicalDate(newYear, newMonth, 1).daysInMonth())
    val nextSelected = LiturgicalDate(newYear, newMonth, clampedDay)
    return state.copy(
      displayedYear = newYear,
      displayedMonth = newMonth,
      selectedDate = nextSelected,
      selectedDateContext = LiturgicalCalendarResolver.describeDay(nextSelected),
      monthCells = newCells,
      selectedDateOffices =
        LiturgicalCalendarResolver.resolveOfficesForDate(state.allOffices, nextSelected),
    )
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleBookmarksFilter() {
    _uiState.update { it.copy(showBookmarksOnly = !it.showBookmarksOnly) }
  }

  fun toggleBookmark(officeId: String) {
    _uiState.update { state ->
      val updated = state.bookmarkedIds.toMutableSet()
      if (!updated.add(officeId)) {
        updated.remove(officeId)
      }
      state.copy(bookmarkedIds = updated)
    }
    viewModelScope.launch { preferencesRepository.toggleBookmark(officeId) }
  }

  fun increaseFontScale() {
    val next =
      (_uiState.value.fontScale + UserPreferences.FONT_SCALE_STEP)
        .coerceAtMost(UserPreferences.MAX_FONT_SCALE)
    _uiState.update { it.copy(fontScale = next) }
    viewModelScope.launch { preferencesRepository.setFontScale(next) }
  }

  fun decreaseFontScale() {
    val next =
      (_uiState.value.fontScale - UserPreferences.FONT_SCALE_STEP)
        .coerceAtLeast(UserPreferences.MIN_FONT_SCALE)
    _uiState.update { it.copy(fontScale = next) }
    viewModelScope.launch { preferencesRepository.setFontScale(next) }
  }

  fun getOfficeById(officeId: String): LiturgicalOffice? =
    _uiState.value.allOffices.firstOrNull { it.id == officeId }

  fun getResolvedInfo(office: LiturgicalOffice, targetDate: LiturgicalDate? = null): ResolvedOffice? {
    if (office.isAppendix) return null
    val offices = _uiState.value.allOffices
    return if (targetDate != null) {
      LiturgicalCalendarResolver.resolveOfficesForDate(offices, targetDate)
        .firstOrNull { it.office.id == office.id }
        ?: LiturgicalCalendarResolver.resolveObservedDateForYear(office, targetDate.year)
    } else {
      LiturgicalCalendarResolver.resolveOfficesForYear(offices, _uiState.value.today.year)
        .firstOrNull { it.office.id == office.id }
        ?: LiturgicalCalendarResolver.resolveObservedDateForYear(office, _uiState.value.today.year)
    }
  }

  fun getDayContextForOffice(
    office: LiturgicalOffice,
    targetDate: LiturgicalDate? = null,
  ): LiturgicalDayContext? {
    if (office.isAppendix) return null
    val effectiveDate =
      targetDate ?: getResolvedInfo(office)?.observedDate ?: return null
    return LiturgicalCalendarResolver.describeDay(effectiveDate)
  }

  class Factory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val appContext = context.applicationContext
      return CarmelViewModel(
        liturgicalRepository = LiturgicalRepository(appContext),
        preferencesRepository = UserPreferencesRepository(appContext),
      ) as T
    }
  }
}
