package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LiturgicalDate
import com.example.domain.ResolvedOffice
import com.example.ui.CarmelUiState
import com.example.ui.theme.LocalCarmelColors

@Composable
fun HomeScreen(
  uiState: CarmelUiState,
  onOpenOffice: (String, String?, LiturgicalDate?) -> Unit,
  onOpenCalendar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (uiState.isLoading) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@Box
    }

    LazyColumn(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("home_lazy_list"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item(key = "home_header") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          val celebration = uiState.todayDayContext.universalCelebration
          val dateLine =
            if (celebration != null) {
              "${uiState.today.formattedFull().uppercase()} • ${celebration.rankLabel.uppercase()} • ${uiState.todayDayContext.seasonLabel.uppercase()}"
            } else {
              "${uiState.today.formattedFull().uppercase()} • ${uiState.todayDayContext.seasonLabel.uppercase()}"
            }
          Text(
            text = dateLine,
            style = MaterialTheme.typography.labelMedium,
            color = LocalCarmelColors.current.rubricText,
            modifier = Modifier.testTag("home_date_label"),
          )
          if (celebration != null) {
            Surface(
              color = MaterialTheme.colorScheme.tertiaryContainer,
              shape = MaterialTheme.shapes.extraSmall,
              modifier = Modifier.padding(top = 2.dp),
            ) {
              Text(
                text = "${celebration.rankLabel} • ${celebration.title}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier =
                  Modifier
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_day_celebration_badge"),
              )
            }
          }
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
          )
          Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item(key = "todays_prayers_section_label") {
        Text(
          text = stringResource(R.string.todays_prayers_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.semantics { heading() },
        )
      }

      if (uiState.todayOffices.isNotEmpty()) {
        items(
          items = uiState.todayOffices,
          key = { "today_${it.office.id}" },
        ) { resolved ->
          TodayOfficeHeroCard(
            resolved = resolved,
            onOpen = {
              onOpenOffice(resolved.office.id, resolved.transferredFromNote, uiState.today)
            },
          )
        }
      } else {
        item(key = "no_proper_today") {
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().testTag("no_proper_today_card"),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.WbSunny,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = stringResource(R.string.no_proper_today_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = stringResource(R.string.no_proper_today_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (uiState.todaySuppressedOffices.isNotEmpty()) {
                uiState.todaySuppressedOffices.forEach { suppressed ->
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(
                      modifier = Modifier.padding(12.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text =
                          stringResource(
                            R.string.suppressed_today_notice,
                            suppressed.office.title,
                            suppressed.observanceNote.orEmpty(),
                          ),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalCarmelColors.current.rubricText,
                      )
                      FilledTonalButton(
                        onClick = {
                          onOpenOffice(
                            suppressed.office.id,
                            suppressed.transferredFromNote,
                            uiState.today,
                          )
                        },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                      ) {
                        Text(text = stringResource(R.string.view_memorial_text))
                      }
                    }
                  }
                }
              }
            }
          }
        }

        val nextFeast = uiState.nextUpcomingFeast
        if (nextFeast != null) {
          item(key = "next_upcoming_feast") {
            OutlinedCard(
              onClick = {
                onOpenOffice(
                  nextFeast.office.id,
                  nextFeast.transferredFromNote,
                  nextFeast.observedDate,
                )
              },
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              colors =
                CardDefaults.outlinedCardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
              modifier = Modifier.fillMaxWidth().testTag("next_feast_card"),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text =
                      "${stringResource(R.string.next_upcoming_feast).uppercase()} • ${nextFeast.observedDate.formattedShortMonthDay().uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalCarmelColors.current.rubricText,
                  )
                  Text(
                    text = nextFeast.office.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = nextFeast.office.rankLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = stringResource(R.string.open_office),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }

      item(key = "choose_particular_day") {
        Card(
          colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
              )
              Column {
                Text(
                  text = stringResource(R.string.choose_date_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.choose_date_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            FilledTonalButton(
              onClick = onOpenCalendar,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .sizeIn(minHeight = 48.dp)
                  .testTag("open_calendar_button"),
            ) {
              Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.open_calendar_cta))
            }
          }
        }
      }

      val bookmarkedOffices =
        uiState.allOffices.filter { uiState.bookmarkedIds.contains(it.id) }
      if (bookmarkedOffices.isNotEmpty()) {
        item(key = "bookmarks_heading") {
          Text(
            text = stringResource(R.string.bookmarks_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
          )
        }
        items(
          items = bookmarkedOffices,
          key = { "bookmark_${it.id}" },
        ) { office ->
          OutlinedCard(
            onClick = { onOpenOffice(office.id, null, null) },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().testTag("home_bookmark_card_${office.id}"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.Bookmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = office.dateLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = LocalCarmelColors.current.rubricText,
                )
                Text(
                  text = office.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.open_office),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      val appendix = uiState.appendixOffice
      if (appendix != null) {
        item(key = "appendix_card") {
          OutlinedCard(
            onClick = { onOpenOffice(appendix.id, null, null) },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors =
              CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
              ),
            modifier = Modifier.fillMaxWidth().testTag("open_appendix_button"),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = stringResource(R.string.appendix_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.appendix_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.open_appendix),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      item(key = "home_bottom_spacer") {
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun TodayOfficeHeroCard(
  resolved: ResolvedOffice,
  onOpen: () -> Unit,
) {
  val office = resolved.office
  Card(
    colors =
      CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    modifier = Modifier.fillMaxWidth().testTag("today_office_card_${office.id}"),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.EventAvailable,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          shape = MaterialTheme.shapes.extraSmall,
        ) {
          Text(
            text = office.rankLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
      Text(
        text = office.title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      if (office.subtitle.isNotBlank()) {
        Text(
          text = office.subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
        )
      }
      if (!resolved.transferredFromNote.isNullOrBlank()) {
        Text(
          text = resolved.transferredFromNote,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      if (!resolved.observanceNote.isNullOrBlank()) {
        Text(
          text = resolved.observanceNote,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
        )
      }
      Button(
        onClick = onOpen,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 48.dp)
            .testTag("open_todays_prayers_button"),
      ) {
        Text(text = stringResource(R.string.open_todays_prayers))
        Spacer(modifier = Modifier.width(8.dp))
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
      }
    }
  }
}
