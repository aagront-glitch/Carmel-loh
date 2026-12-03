package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.LiturgicalCalendarResolver
import com.example.domain.LiturgicalSeason
import com.example.model.LiturgicalBlock
import com.example.ui.theme.LiturgicalSans
import com.example.ui.theme.LiturgicalSerif
import com.example.ui.theme.LocalCarmelColors

@Composable
fun LiturgicalBlockView(
  block: LiturgicalBlock,
  fontScale: Float,
  onOpenOffice: (String) -> Unit,
  modifier: Modifier = Modifier,
  season: LiturgicalSeason? = null,
) {
  when (block) {
    is LiturgicalBlock.Rubric -> RubricBlockView(block, fontScale, modifier)
    is LiturgicalBlock.Hymn -> HymnBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.BilingualHymn -> BilingualHymnBlockView(block, fontScale, modifier)
    is LiturgicalBlock.Antiphon -> AntiphonBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.Psalm -> PsalmBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.Versicle -> VersicleBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.Reading -> ReadingBlockView(block, fontScale, modifier)
    is LiturgicalBlock.Responsory -> ResponsoryBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.Intercessions -> IntercessionsBlockView(block, fontScale, modifier)
    is LiturgicalBlock.Prayer -> PrayerBlockView(block, fontScale, season, modifier)
    is LiturgicalBlock.CrossReference ->
      CrossReferenceBlockView(block, fontScale, onOpenOffice, modifier)
  }
}

@Composable
private fun BlockSectionHeader(
  label: String,
  isAlternative: Boolean = false,
  fontScale: Float,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = label.uppercase(),
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontSize = (12f * fontScale).sp,
          lineHeight = (16f * fontScale).sp,
          letterSpacing = 0.8.sp,
        ),
      color = rubricColor,
    )
    if (isAlternative) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.extraSmall,
      ) {
        Text(
          text = stringResource(R.string.alternative_badge),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun RubricBlockView(
  block: LiturgicalBlock.Rubric,
  fontScale: Float,
  modifier: Modifier = Modifier,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  Text(
    text = block.text,
    style =
      MaterialTheme.typography.bodyMedium.copy(
        fontFamily = LiturgicalSans,
        fontStyle = FontStyle.Italic,
        fontSize = (14f * fontScale).sp,
        lineHeight = (21f * fontScale).sp,
      ),
    color = rubricColor,
    modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
  )
}

@Composable
private fun HymnBlockView(
  block: LiturgicalBlock.Hymn,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val bodySize = (19f * fontScale).sp
  val lineHeight = (29f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (block.label.isNotBlank()) {
      BlockSectionHeader(
        label = block.label,
        isAlternative = block.isAlternative,
        fontScale = fontScale,
      )
    }
    block.stanzas.forEach { stanza ->
      Text(
        text = LiturgicalCalendarResolver.formatSeasonalAlleluia(stanza, season),
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
            lineHeight = lineHeight,
          ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 6.dp),
      )
    }
    val metaParts = listOfNotNull(
      block.meter.takeIf { it.isNotBlank() },
      block.attribution.takeIf { it.isNotBlank() },
    )
    if (metaParts.isNotEmpty()) {
      Text(
        text = metaParts.joinToString(" • "),
        style =
          MaterialTheme.typography.bodySmall.copy(
            fontStyle = FontStyle.Italic,
            fontSize = (13f * fontScale).sp,
            lineHeight = (18f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun BilingualHymnBlockView(
  block: LiturgicalBlock.BilingualHymn,
  fontScale: Float,
  modifier: Modifier = Modifier,
) {
  val bodySize = (18f * fontScale).sp
  val lineHeight = (26f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (block.label.isNotBlank()) {
      BlockSectionHeader(label = block.label, fontScale = fontScale)
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val stacked = maxWidth < 360.dp || fontScale > 1.3f
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        block.stanzas.forEachIndexed { index, stanza ->
          if (stacked) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stanza.left,
                  style =
                    MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = LiturgicalSerif,
                      fontStyle = FontStyle.Italic,
                      fontSize = bodySize,
                      lineHeight = lineHeight,
                    ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                  text = stanza.right,
                  style =
                    MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = LiturgicalSerif,
                      fontSize = bodySize,
                      lineHeight = lineHeight,
                    ),
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = stanza.left,
                style =
                  MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = LiturgicalSerif,
                    fontStyle = FontStyle.Italic,
                    fontSize = bodySize,
                    lineHeight = lineHeight,
                  ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = stanza.right,
                style =
                  MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = LiturgicalSerif,
                    fontSize = bodySize,
                    lineHeight = lineHeight,
                  ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
              )
            }
            if (index < block.stanzas.lastIndex) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
          }
        }
      }
    }
    val metaParts = listOfNotNull(
      block.meter.takeIf { it.isNotBlank() },
      block.attribution.takeIf { it.isNotBlank() },
    )
    if (metaParts.isNotEmpty()) {
      Text(
        text = metaParts.joinToString(" • "),
        style =
          MaterialTheme.typography.bodySmall.copy(
            fontStyle = FontStyle.Italic,
            fontSize = (13f * fontScale).sp,
            lineHeight = (18f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AntiphonBlockView(
  block: LiturgicalBlock.Antiphon,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  val bodySize = (18.5f * fontScale).sp
  val lineHeight = (27f * fontScale).sp
  val resolvedText = LiturgicalCalendarResolver.formatSeasonalAlleluia(block.text, season)
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.small,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (block.section.isNotBlank()) {
        Text(
          text = block.section.uppercase(),
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontSize = (11f * fontScale).sp,
              lineHeight = (15f * fontScale).sp,
            ),
          color = rubricColor,
        )
      }
      val annotated = buildAnnotatedString {
        if (block.label.isNotBlank()) {
          withStyle(
            SpanStyle(
              color = rubricColor,
              fontFamily = LiturgicalSans,
              fontWeight = FontWeight.SemiBold,
              fontSize = (14f * fontScale).sp,
            )
          ) {
            append(block.label)
            append("  ")
          }
        }
        withStyle(
          SpanStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
          )
        ) {
          append(resolvedText)
        }
      }
      Text(text = annotated, lineHeight = lineHeight)
    }
  }
}

@Composable
private fun PsalmBlockView(
  block: LiturgicalBlock.Psalm,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  val bodySize = (19f * fontScale).sp
  val lineHeight = (29f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (block.title.isNotBlank()) {
      Text(
        text = block.title,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontSize = (16f * fontScale).sp,
            lineHeight = (22f * fontScale).sp,
          ),
        color = rubricColor,
      )
    }
    block.stanzas.forEach { stanza ->
      Text(
        text = LiturgicalCalendarResolver.formatSeasonalAlleluia(stanza, season),
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
            lineHeight = lineHeight,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
  }
}

@Composable
private fun VersicleBlockView(
  block: LiturgicalBlock.Versicle,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  val bodySize = (18.5f * fontScale).sp
  val lineHeight = (27f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(
            SpanStyle(
              color = rubricColor,
              fontFamily = LiturgicalSans,
              fontWeight = FontWeight.Bold,
              fontSize = (15f * fontScale).sp,
            )
          ) {
            append("V. ")
          }
          withStyle(
            SpanStyle(
              color = MaterialTheme.colorScheme.onBackground,
              fontFamily = LiturgicalSerif,
              fontSize = bodySize,
            )
          ) {
            append(LiturgicalCalendarResolver.formatSeasonalAlleluia(block.verse, season))
          }
        },
      lineHeight = lineHeight,
    )
    Text(
      text =
        buildAnnotatedString {
          withStyle(
            SpanStyle(
              color = rubricColor,
              fontFamily = LiturgicalSans,
              fontWeight = FontWeight.Bold,
              fontSize = (15f * fontScale).sp,
            )
          ) {
            append("R. ")
          }
          withStyle(
            SpanStyle(
              color = MaterialTheme.colorScheme.onBackground,
              fontFamily = LiturgicalSerif,
              fontWeight = FontWeight.Medium,
              fontSize = bodySize,
            )
          ) {
            append(LiturgicalCalendarResolver.formatSeasonalAlleluia(block.response, season))
          }
        },
      lineHeight = lineHeight,
    )
  }
}

@Composable
private fun ReadingBlockView(
  block: LiturgicalBlock.Reading,
  fontScale: Float,
  modifier: Modifier = Modifier,
) {
  val bodySize = (19f * fontScale).sp
  val lineHeight = (30f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (block.label.isNotBlank()) {
      BlockSectionHeader(
        label = block.label,
        isAlternative = block.isAlternative,
        fontScale = fontScale,
      )
    }
    if (block.source.isNotBlank() || block.citation.isNotBlank()) {
      Text(
        text =
          listOfNotNull(
              block.source.takeIf { it.isNotBlank() },
              block.citation.takeIf { it.isNotBlank() },
            )
            .joinToString(" • "),
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontSize = (15.5f * fontScale).sp,
            lineHeight = (21f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    if (block.theme.isNotBlank()) {
      Text(
        text = block.theme,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontStyle = FontStyle.Italic,
            fontSize = (15f * fontScale).sp,
            lineHeight = (22f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    block.paragraphs.forEach { paragraph ->
      Text(
        text = paragraph,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
            lineHeight = lineHeight,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
  }
}

@Composable
private fun ResponsoryBlockView(
  block: LiturgicalBlock.Responsory,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val bodySize = (18.5f * fontScale).sp
  val lineHeight = (28f * fontScale).sp
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.small,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (block.label.isNotBlank()) {
        BlockSectionHeader(
          label = block.label,
          isAlternative = block.isAlternative,
          fontScale = fontScale,
        )
      }
      if (block.citation.isNotBlank()) {
        Text(
          text = block.citation,
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontSize = (12.5f * fontScale).sp,
              lineHeight = (17f * fontScale).sp,
            ),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      block.stanzas.forEach { stanza ->
        Text(
          text = LiturgicalCalendarResolver.formatSeasonalAlleluia(stanza, season),
          style =
            MaterialTheme.typography.bodyLarge.copy(
              fontFamily = LiturgicalSerif,
              fontSize = bodySize,
              lineHeight = lineHeight,
            ),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }
  }
}

@Composable
private fun IntercessionsBlockView(
  block: LiturgicalBlock.Intercessions,
  fontScale: Float,
  modifier: Modifier = Modifier,
) {
  val rubricColor = LocalCarmelColors.current.rubricText
  val bodySize = (18.5f * fontScale).sp
  val lineHeight = (28f * fontScale).sp
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (block.intro.isNotBlank()) {
      Text(
        text = block.intro,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
            lineHeight = lineHeight,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
    if (block.responseCue.isNotBlank()) {
      Text(
        text = block.responseCue,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            fontSize = (15.5f * fontScale).sp,
            lineHeight = (22f * fontScale).sp,
          ),
        color = rubricColor,
      )
    }
    block.petitions.forEach { petition ->
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = petition.lead,
          style =
            MaterialTheme.typography.bodyLarge.copy(
              fontFamily = LiturgicalSerif,
              fontSize = bodySize,
              lineHeight = lineHeight,
            ),
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (petition.reply.isNotBlank()) {
          Text(
            text = "— ${petition.reply}",
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = LiturgicalSerif,
                fontStyle = FontStyle.Italic,
                fontSize = bodySize,
                lineHeight = lineHeight,
              ),
            color = rubricColor,
            modifier = Modifier.padding(start = 12.dp),
          )
        }
      }
    }
    if (block.closing.isNotBlank()) {
      Text(
        text = block.closing,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LiturgicalSerif,
            fontSize = bodySize,
            lineHeight = lineHeight,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
  }
}

@Composable
private fun PrayerBlockView(
  block: LiturgicalBlock.Prayer,
  fontScale: Float,
  season: LiturgicalSeason?,
  modifier: Modifier = Modifier,
) {
  val bodySize = (19f * fontScale).sp
  val lineHeight = (29f * fontScale).sp
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (block.label.isNotBlank()) {
        BlockSectionHeader(
          label = block.label,
          isAlternative = block.isAlternative,
          fontScale = fontScale,
        )
      }
      block.lines.forEach { line ->
        Text(
          text = LiturgicalCalendarResolver.formatSeasonalAlleluia(line, season),
          style =
            MaterialTheme.typography.bodyLarge.copy(
              fontFamily = LiturgicalSerif,
              fontSize = bodySize,
              lineHeight = lineHeight,
            ),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }
  }
}

@Composable
private fun CrossReferenceBlockView(
  block: LiturgicalBlock.CrossReference,
  fontScale: Float,
  onOpenOffice: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = { onOpenOffice(block.targetOfficeId) },
    color = MaterialTheme.colorScheme.primaryContainer,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth(),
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
          text = block.label.ifBlank { stringResource(R.string.cross_reference_title) },
          style =
            MaterialTheme.typography.titleSmall.copy(
              fontSize = (14.5f * fontScale).sp,
              lineHeight = (20f * fontScale).sp,
            ),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (block.note.isNotBlank()) {
          Text(
            text = block.note,
            style =
              MaterialTheme.typography.bodySmall.copy(
                fontSize = (13.5f * fontScale).sp,
                lineHeight = (19f * fontScale).sp,
              ),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = stringResource(R.string.jump_to_referenced_office),
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
  }
}
