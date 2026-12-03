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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.LiturgicalOffice
import com.example.ui.CarmelUiState
import com.example.ui.theme.LocalCarmelColors

@Composable
fun DirectoryScreen(
  uiState: CarmelUiState,
  onSearchQueryChange: (String) -> Unit,
  onToggleBookmarksFilter: () -> Unit,
  onOpenOffice: (String, String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filtered = uiState.filteredDirectoryOffices

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "directory_header") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = stringResource(R.string.nav_directory),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
          )
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(text = stringResource(R.string.search_offices_hint)) },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChange("") },
                  modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = stringResource(R.string.back),
                  )
                }
              }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().testTag("directory_search_input"),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !uiState.showBookmarksOnly,
              onClick = {
                if (uiState.showBookmarksOnly) onToggleBookmarksFilter()
              },
              label = {
                Text(text = stringResource(R.string.all_offices, uiState.regularOffices.size))
              },
              modifier = Modifier.sizeIn(minHeight = 48.dp),
            )
            FilterChip(
              selected = uiState.showBookmarksOnly,
              onClick = {
                if (!uiState.showBookmarksOnly) onToggleBookmarksFilter()
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Bookmark,
                  contentDescription = null,
                )
              },
              label = {
                Text(text = stringResource(R.string.bookmarks_only, uiState.bookmarkedIds.size))
              },
              modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("bookmarks_filter_chip"),
            )
          }
        }
      }

      val appendix = uiState.appendixOffice
      if (appendix != null && !uiState.showBookmarksOnly && uiState.searchQuery.isBlank()) {
        item(key = "appendix_section") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.appendix_section_header).uppercase(),
              style = MaterialTheme.typography.labelMedium,
              color = LocalCarmelColors.current.rubricText,
            )
            Card(
              onClick = { onOpenOffice(appendix.id, null) },
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
              modifier = Modifier.fillMaxWidth().testTag("directory_appendix_card"),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = appendix.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Text(
                    text = appendix.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = stringResource(R.string.open_appendix),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
      }

      item(key = "feasts_section_label") {
        Text(
          text = stringResource(R.string.feasts_section_header).uppercase(),
          style = MaterialTheme.typography.labelMedium,
          color = LocalCarmelColors.current.rubricText,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      if (filtered.isEmpty()) {
        item(key = "directory_empty") {
          Text(
            text =
              stringResource(
                if (uiState.showBookmarksOnly) {
                  R.string.no_bookmarks_empty
                } else {
                  R.string.no_search_results
                }
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 24.dp),
          )
        }
      } else {
        items(
          items = filtered,
          key = { it.id },
        ) { office ->
          DirectoryOfficeCard(
            office = office,
            isBookmarked = uiState.bookmarkedIds.contains(office.id),
            onClick = { onOpenOffice(office.id, null) },
          )
        }
      }

      item(key = "directory_bottom_spacer") {
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun DirectoryOfficeCard(
  office: LiturgicalOffice,
  isBookmarked: Boolean,
  onClick: () -> Unit,
) {
  OutlinedCard(
    onClick = onClick,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors =
      CardDefaults.outlinedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
      ),
    modifier = Modifier.fillMaxWidth().testTag("directory_office_card_${office.id}"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = office.dateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = LocalCarmelColors.current.rubricText,
          )
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.extraSmall,
          ) {
            Text(
              text = office.rankLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = office.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (office.subtitle.isNotBlank()) {
          Text(
            text = office.subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (isBookmarked) {
        Icon(
          imageVector = Icons.Filled.Bookmark,
          contentDescription = stringResource(R.string.bookmark_remove),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(end = 6.dp),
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
