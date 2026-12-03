package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.carmelDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "carmel_preferences")

data class UserPreferences(
  val fontScale: Float = DEFAULT_FONT_SCALE,
  val bookmarkedIds: Set<String> = emptySet(),
) {
  companion object {
    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.60f
    const val DEFAULT_FONT_SCALE = 1.0f
    const val FONT_SCALE_STEP = 0.10f
  }
}

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val BOOKMARKS = stringSetPreferencesKey("bookmarked_office_ids")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.carmelDataStore.data.map { prefs ->
      val rawScale = prefs[Keys.FONT_SCALE] ?: UserPreferences.DEFAULT_FONT_SCALE
      val clampedScale =
        rawScale.coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE)
      UserPreferences(
        fontScale = clampedScale,
        bookmarkedIds = prefs[Keys.BOOKMARKS] ?: emptySet(),
      )
    }

  suspend fun setFontScale(scale: Float) {
    val clamped =
      scale.coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE)
    context.carmelDataStore.edit { prefs -> prefs[Keys.FONT_SCALE] = clamped }
  }

  suspend fun toggleBookmark(officeId: String) {
    context.carmelDataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKS]?.toMutableSet() ?: mutableSetOf()
      if (!current.add(officeId)) {
        current.remove(officeId)
      }
      prefs[Keys.BOOKMARKS] = current
    }
  }
}
