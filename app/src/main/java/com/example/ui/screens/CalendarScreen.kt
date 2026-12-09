package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CalendarDayCell
import com.example.domain.LiturgicalDate
import com.example.domain.LiturgicalDayContext
import com.example.domain.ResolvedOffice
import com.example.model.LiturgicalRank
import com.example.ui.CarmelUiState
import com.example.ui.theme.LocalCarmelColors

@Composable
fun CalendarScreen(
  uiState: CarmelUiState,
  onSelectDate: (LiturgicalDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToToday: () -> Unit,
  onOpenOffice: (String, String?, LiturgicalDate?) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 840.dp
    if (isWide) {
      Row(
        modifier =
          Modifier.widthIn(max = 1040.dp).fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Column(modifier = Modifier.weight(1.1f)) {
          MonthCalendarPanel(
            uiState = uiState,
            onSelectDate = onSelectDate,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onJumpToToday = onJumpToToday,
          )
        }
        LazyColumn(
          modifier = Modifier.weight(0.9f).fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item(key = "selected_header") {
            SelectedDateHeader(uiState.selectedDate, uiState.today, uiState.selectedDateContext)
          }
          selectedDateOfficesItems(uiState.selectedDateOffices, uiState.selectedDate, onOpenOffice)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("calendar_lazy_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item(key = "calendar_panel") {
          MonthCalendarPanel(
            uiState = uiState,
            onSelectDate = onSelectDate,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onJumpToToday = onJumpToToday,
          )
        }
        item(key = "selected_header") {
          SelectedDateHeader(uiState.selectedDate, uiState.today, uiState.selectedDateContext)
        }
        selectedDateOfficesItems(uiState.selectedDateOffices, uiState.selectedDate, onOpenOffice)
      }
    }
  }
}

private fun androidx.compose.foundation.lazy.LazyListScope.selectedDateOfficesItems(
  selectedOffices: List<ResolvedOffice>,
  selectedDate: LiturgicalDate,
  onOpenOffice: (String, String?, LiturgicalDate?) -> Unit,
) {
  if (selectedOffices.isEmpty()) {
    item(key = "empty_date") {
      Card(
        colors =
          CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("calendar_empty_date_card"),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.no_office_for_selected_date),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.no_office_for_selected_date_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  } else {
    items(
      items = selectedOffices,
      key = { "cal_office_${it.office.id}" },
    ) { resolved ->
      CalendarResolvedOfficeCard(
        resolved = resolved,
        onOpen = {
          onOpenOffice(resolved.office.id, resolved.transferredFromNote, selectedDate)
        },
      )
    }
  }
}

@Composable
private fun SelectedDateHeader(
  selectedDate: LiturgicalDate,
  today: LiturgicalDate,
  dayContext: LiturgicalDayContext,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = selectedDate.formattedFull(),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.weight(1f).semantics { heading() },
      )
      if (selectedDate == today) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = MaterialTheme.shapes.extraSmall,
        ) {
          Text(
            text = stringResource(R.string.today_badge),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }
    val celebration = dayContext.universalCelebration
    if (celebration != null) {
      Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.extraSmall,
      ) {
        Text(
          text = "${celebration.rankLabel} • ${celebration.title}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
          modifier =
            Modifier
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("calendar_day_celebration_badge"),
        )
      }
    }
    Text(
      text = "${dayContext.seasonLabel} • ${dayContext.alleluiaRule}",
      style = MaterialTheme.typography.bodySmall,
      color = LocalCarmelColors.current.rubricText,
    )
  }
}

@Composable
private fun MonthCalendarPanel(
  uiState: CarmelUiState,
  onSelectDate: (LiturgicalDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToToday: () -> Unit,
) {
  val displayedDate = LiturgicalDate(uiState.displayedYear, uiState.displayedMonth, 1)
  val weekdays =
    listOf(
      stringResource(R.string.weekday_sun),
      stringResource(R.string.weekday_mon),
      stringResource(R.string.weekday_tue),
      stringResource(R.string.weekday_wed),
      stringResource(R.string.weekday_thu),
      stringResource(R.string.weekday_fri),
      stringResource(R.string.weekday_sat),
    )

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("calendar_month_grid"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onPreviousMonth,
          modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("prev_month_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.previous_month),
          )
        }
        Text(
          text = displayedDate.formattedMonthYear(),
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f).testTag("calendar_month_title"),
        )
        TextButton(
          onClick = onJumpToToday,
          modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("calendar_today_button"),
        ) {
          Text(text = stringResource(R.string.today_action))
        }
        IconButton(
          onClick = onNextMonth,
          modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("next_month_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.next_month),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEach { dayName ->
          Text(
            text = dayName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
          )
        }
      }

      val weeks = uiState.monthCells.chunked(7)
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        weeks.forEach { week ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            week.forEach { cell ->
              CalendarDayCellView(
                cell = cell,
                isSelected = cell.date == uiState.selectedDate,
                onClick = { cell.date?.let(onSelectDate) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      CalendarLegendRow()
    }
  }
}

@Composable
private fun CalendarDayCellView(
  cell: CalendarDayCell,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (cell.date == null || cell.dayNumber == null) {
    Spacer(modifier = modifier.height(48.dp))
    return
  }

  val semColors = LocalCarmelColors.current
  val celebration = cell.universalCelebration
  val hasOffices = cell.resolvedOffices.isNotEmpty()
  val hasActiveOffices = cell.resolvedOffices.any { !it.isSuppressed }
  val hasCarmelSolemnityOrFeast =
    cell.resolvedOffices.any {
      !it.isSuppressed &&
        (it.office.rank == LiturgicalRank.SOLEMNITY || it.office.rank == LiturgicalRank.FEAST)
    }
  val bgColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primary
      hasActiveOffices -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
      celebration != null -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
      hasOffices -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
      else -> Color.Transparent
    }
  val textColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary
      cell.isToday -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.onSurface
    }
  val borderModifier =
    if (cell.isToday && !isSelected) {
      Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
    } else {
      Modifier
    }

  Column(
    modifier =
      modifier
        .height(48.dp)
        .clip(MaterialTheme.shapes.small)
        .background(bgColor)
        .then(borderModifier)
        .clickable(onClick = onClick)
        .testTag("calendar_day_${cell.dayNumber}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = cell.dayNumber.toString(),
      style =
        MaterialTheme.typography.bodyMedium.copy(
          fontWeight =
            if (isSelected || hasActiveOffices || celebration != null || cell.isToday) {
              FontWeight.Bold
            } else {
              FontWeight.Normal
            }
        ),
      color = textColor,
    )
    if (hasOffices || celebration != null) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.padding(top = 2.dp),
      ) {
        cell.resolvedOffices.take(2).forEach { resolved ->
          val dotColor =
            if (isSelected) {
              MaterialTheme.colorScheme.onPrimary
            } else {
              when (resolved.office.rank) {
                LiturgicalRank.SOLEMNITY,
                LiturgicalRank.FEAST -> semColors.solemnityDot
                LiturgicalRank.MEMORIAL,
                LiturgicalRank.OPTIONAL_MEMORIAL,
                LiturgicalRank.COMMEMORATION -> semColors.memorialDot
                else -> semColors.otherDot
              }
            }
          if (resolved.isSuppressed && !isSelected) {
            Box(
              modifier =
                Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .border(1.dp, dotColor.copy(alpha = 0.75f), CircleShape)
            )
          } else {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
          }
        }
        if (celebration != null && !hasCarmelSolemnityOrFeast) {
          val dotColor =
            if (isSelected) MaterialTheme.colorScheme.onPrimary else semColors.solemnityDot
          Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegendRow() {
  val semColors = LocalCarmelColors.current
  FlowRow(
    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    LegendItem(color = semColors.solemnityDot, label = stringResource(R.string.calendar_legend_solemnity))
    LegendItem(color = semColors.memorialDot, label = stringResource(R.string.calendar_legend_memorial))
    LegendItem(color = semColors.otherDot, label = stringResource(R.string.calendar_legend_other))
  }
}

@Composable
private fun LegendItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun CalendarResolvedOfficeCard(
  resolved: ResolvedOffice,
  onOpen: () -> Unit,
) {
  val office = resolved.office
  Card(
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (resolved.isSuppressed) {
            MaterialTheme.colorScheme.surfaceContainerLow
          } else {
            MaterialTheme.colorScheme.surfaceContainer
          }
      ),
    border =
      BorderStroke(
        1.dp,
        if (resolved.isSuppressed) {
          MaterialTheme.colorScheme.outlineVariant
        } else {
          MaterialTheme.colorScheme.outline
        },
      ),
    modifier = Modifier.fillMaxWidth().testTag("calendar_office_card_${office.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          shape = MaterialTheme.shapes.extraSmall,
        ) {
          Text(
            text = office.rankLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        if (resolved.isSuppressed) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.extraSmall,
          ) {
            Text(
              text = stringResource(R.string.disregarded_today_badge),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
      Text(
        text = office.title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (office.subtitle.isNotBlank()) {
        Text(
          text = office.subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (!resolved.transferredFromNote.isNullOrBlank()) {
        Text(
          text = resolved.transferredFromNote,
          style = MaterialTheme.typography.bodySmall,
          color = LocalCarmelColors.current.rubricText,
        )
      }
      if (!resolved.observanceNote.isNullOrBlank()) {
        Text(
          text = resolved.observanceNote,
          style = MaterialTheme.typography.bodySmall,
          color = LocalCarmelColors.current.rubricText,
        )
      }
      Button(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
      ) {
        Text(
          text =
            stringResource(
              if (resolved.isSuppressed) R.string.view_memorial_text else R.string.open_office
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
      }
    }
  }
}
