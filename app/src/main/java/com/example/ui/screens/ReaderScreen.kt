package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserPreferences
import com.example.domain.LiturgicalDayContext
import com.example.model.LiturgicalOffice
import com.example.model.LiturgicalRank
import com.example.ui.components.LiturgicalBlockView
import com.example.ui.theme.LocalCarmelColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
  office: LiturgicalOffice,
  transferredFromNote: String?,
  fontScale: Float,
  isBookmarked: Boolean,
  onDecreaseFontSize: () -> Unit,
  onIncreaseFontSize: () -> Unit,
  onToggleBookmark: () -> Unit,
  onOpenOffice: (String) -> Unit,
  onNavigateBack: () -> Unit,
  onBackToHome: () -> Unit,
  modifier: Modifier = Modifier,
  dayContext: LiturgicalDayContext? = null,
  observanceNote: String? = null,
) {
  var selectedHourId by rememberSaveable(office.id) {
    mutableStateOf(office.hours.firstOrNull()?.id.orEmpty())
  }
  var biographyExpanded by rememberSaveable(office.id) { mutableStateOf(false) }
  var pacingExpanded by rememberSaveable(office.id) { mutableStateOf(false) }

  val activeHour =
    office.hours.firstOrNull { it.id == selectedHourId } ?: office.hours.firstOrNull()
  val listState = rememberLazyListState()

  LaunchedEffect(office.id, activeHour?.id) {
    listState.scrollToItem(0)
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      Column {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("reader_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
              )
            }
          },
          title = {
            Column {
              Text(
                text = office.dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = LocalCarmelColors.current.rubricText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = office.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          },
          actions = {
            IconButton(
              onClick = onToggleBookmark,
              modifier =
                Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("bookmark_button"),
            ) {
              Icon(
                imageVector =
                  if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription =
                  stringResource(
                    if (isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                  ),
                tint =
                  if (isBookmarked) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
              )
            }
          },
        )
        FontSizeAccessibilityBar(
          fontScale = fontScale,
          onDecreaseFontSize = onDecreaseFontSize,
          onIncreaseFontSize = onIncreaseFontSize,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Button(
              onClick = onBackToHome,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier =
                Modifier
                  .widthIn(max = 640.dp)
                  .fillMaxWidth()
                  .sizeIn(minHeight = 48.dp)
                  .testTag("back_to_home_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = null,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.back_to_home),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("reader_lazy_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        item(key = "office_header") {
          OfficeHeaderSection(
            office = office,
            dayContext = dayContext,
            transferredFromNote = transferredFromNote,
            observanceNote = observanceNote,
            fontScale = fontScale,
            biographyExpanded = biographyExpanded,
            pacingExpanded = pacingExpanded,
            onToggleBiography = { biographyExpanded = !biographyExpanded },
            onTogglePacing = { pacingExpanded = !pacingExpanded },
            onOpenOffice = onOpenOffice,
          )
        }

        if (office.hours.isNotEmpty()) {
          item(key = "hour_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              if (office.hours.size > 1) {
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  office.hours.forEach { hour ->
                    val selected = hour.id == activeHour?.id
                    FilterChip(
                      selected = selected,
                      onClick = { selectedHourId = hour.id },
                      label = { Text(text = hour.title) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                      modifier =
                        Modifier.sizeIn(minHeight = 48.dp).testTag("hour_tab_${hour.id}"),
                    )
                  }
                }
              }
              if (activeHour != null) {
                Text(
                  text = activeHour.title,
                  style =
                    MaterialTheme.typography.headlineSmall.copy(
                      fontSize = (22f * fontScale).sp,
                      lineHeight = (28f * fontScale).sp,
                    ),
                  color = LocalCarmelColors.current.rubricText,
                  modifier = Modifier.semantics { heading() },
                )
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
          }
        }

        if (activeHour != null) {
          items(
            items = activeHour.blocks.withIndex().toList(),
            key = { (index, _) -> "${activeHour.id}_$index" },
          ) { (_, block) ->
            LiturgicalBlockView(
              block = block,
              fontScale = fontScale,
              onOpenOffice = onOpenOffice,
              season = dayContext?.season,
            )
          }
        }

        item(key = "reader_bottom_spacer") {
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun FontSizeAccessibilityBar(
  fontScale: Float,
  onDecreaseFontSize: () -> Unit,
  onIncreaseFontSize: () -> Unit,
) {
  val canDecrease = fontScale > UserPreferences.MIN_FONT_SCALE + 0.01f
  val canIncrease = fontScale < UserPreferences.MAX_FONT_SCALE - 0.01f
  val percent = (fontScale * 100f).roundToInt()

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.font_size_label),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDecreaseFontSize,
            enabled = canDecrease,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier =
              Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("decrease_font_button"),
          ) {
            Text(
              text = "A-",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
          Text(
            text = stringResource(R.string.font_scale_percent, percent),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("font_scale_label"),
          )
          OutlinedButton(
            onClick = onIncreaseFontSize,
            enabled = canIncrease,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier =
              Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("increase_font_button"),
          ) {
            Text(
              text = "A+",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OfficeHeaderSection(
  office: LiturgicalOffice,
  dayContext: LiturgicalDayContext?,
  transferredFromNote: String?,
  observanceNote: String?,
  fontScale: Float,
  biographyExpanded: Boolean,
  pacingExpanded: Boolean,
  onToggleBiography: () -> Unit,
  onTogglePacing: () -> Unit,
  onOpenOffice: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      if (!office.isAppendix) {
        Text(
          text = office.dateLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Text(
      text = office.title,
      style =
        MaterialTheme.typography.displaySmall.copy(
          fontSize = (30f * fontScale).sp,
          lineHeight = (36f * fontScale).sp,
        ),
      color = MaterialTheme.colorScheme.onBackground,
      modifier = Modifier.semantics { heading() },
    )

    if (office.subtitle.isNotBlank()) {
      Text(
        text = office.subtitle,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontStyle = FontStyle.Italic,
            fontSize = (16f * fontScale).sp,
            lineHeight = (22f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (dayContext != null || !observanceNote.isNullOrBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("seasonal_pacing_card"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (dayContext != null) {
            val celebration = dayContext.universalCelebration
            if (celebration != null) {
              Text(
                text = "${celebration.rankLabel.uppercase()} • ${celebration.title}",
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontSize = (13f * fontScale).sp,
                    lineHeight = (18f * fontScale).sp,
                  ),
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = "${dayContext.seasonLabel.uppercase()} • ${dayContext.alleluiaRule}",
              style =
                MaterialTheme.typography.bodySmall.copy(
                  fontSize = (13.5f * fontScale).sp,
                  lineHeight = (19f * fontScale).sp,
                ),
              color = LocalCarmelColors.current.rubricText,
            )
          }
          if (!observanceNote.isNullOrBlank()) {
            Text(
              text = observanceNote,
              style =
                MaterialTheme.typography.bodySmall.copy(
                  fontSize = (13.5f * fontScale).sp,
                  lineHeight = (19f * fontScale).sp,
                ),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    if (!transferredFromNote.isNullOrBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = transferredFromNote,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    if (!office.transferRule.isNullOrBlank()) {
      Text(
        text = stringResource(R.string.transfer_rule_label, office.transferRule),
        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
        color = LocalCarmelColors.current.rubricText,
      )
    }

    if (!office.devotionalNotice.isNullOrBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = office.devotionalNotice,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    if (!office.commonRef.isNullOrBlank()) {
      Text(
        text = stringResource(R.string.common_ref_label, office.commonRef),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (office.crossReference != null) {
      Surface(
        onClick = { onOpenOffice(office.crossReference.targetOfficeId) },
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("cross_reference_button"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = office.crossReference.label,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (office.crossReference.note.isNotBlank()) {
              Text(
                text = office.crossReference.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = stringResource(R.string.jump_to_referenced_office),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    if (!office.isAppendix) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
                .clickable(onClick = onTogglePacing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("pacing_guide_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.pacing_guide_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector =
                if (pacingExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription =
                stringResource(
                  if (pacingExpanded) R.string.hide_pacing_guide else R.string.show_pacing_guide
                ),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          AnimatedVisibility(visible = pacingExpanded) {
            val rankRuleRes =
              when (office.rank) {
                LiturgicalRank.SOLEMNITY -> R.string.pacing_solemnity_rule
                LiturgicalRank.FEAST -> R.string.pacing_feast_rule
                else -> R.string.pacing_memorial_rule
              }
            val bodyStyle =
              MaterialTheme.typography.bodyMedium.copy(
                fontSize = (14.5f * fontScale).sp,
                lineHeight = (21f * fontScale).sp,
              )
            Column(
              modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(rankRuleRes),
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.pacing_hours_rule),
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = stringResource(R.string.pacing_posture_rule),
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = stringResource(R.string.pacing_lay_closing),
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    if (office.biography.isNotBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
                .clickable(onClick = onToggleBiography)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("biography_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.biography_section_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector =
                if (biographyExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription =
                stringResource(
                  if (biographyExpanded) R.string.hide_biography else R.string.show_biography
                ),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          AnimatedVisibility(visible = biographyExpanded) {
            Text(
              text = office.biography,
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontSize = (15f * fontScale).sp,
                  lineHeight = (22f * fontScale).sp,
                ),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
            )
          }
        }
      }
    }
  }
}
