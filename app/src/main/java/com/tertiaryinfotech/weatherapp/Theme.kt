package com.tertiaryinfotech.weatherapp

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF1C1B19)
private val Paper = Color(0xFFF3F1EB)

// LahLah Ember, the look the LahLah apps share (same palette as the iOS app): warm paper pages
// with white cards in Light, warm charcoal in Dark, and one ember accent.
// Cards use surfaceContainerHighest.
private val LightColors = lightColorScheme(
    primary = Color(0xFFB24A18),              // deep ember: readable as text and under white text
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE3D7),
    onPrimaryContainer = Color(0xFF5E2508),
    secondary = Color(0xFF6B6961),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE3D7),   // selected tab / segment
    onSecondaryContainer = Color(0xFF5E2508),
    tertiary = Color(0xFF9A6200),
    onTertiary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper,                          // top app bars sit on the page colour
    onSurface = Ink,
    surfaceVariant = Paper,
    onSurfaceVariant = Color(0xFF6B6961),
    outline = Color(0xFF8C887D),
    outlineVariant = Color(0xFFE4E0D6),       // hairline card edge
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF2935F),
    onPrimary = Ink,
    primaryContainer = Color(0xFF5A3420),
    onPrimaryContainer = Color(0xFFFFD9C6),
    secondary = Color(0xFFB3AFA5),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF5A3420),
    onSecondaryContainer = Color(0xFFFFD9C6),
    tertiary = Color(0xFFF2B155),
    onTertiary = Ink,
    background = Ink,
    onBackground = Paper,
    surface = Ink,
    onSurface = Paper,
    surfaceVariant = Color(0xFF383530),
    onSurfaceVariant = Color(0xFFB3AFA5),
    outline = Color(0xFF8C887D),
    outlineVariant = Color(0xFF45423D),
    surfaceContainerLowest = Ink,
    surfaceContainerLow = Color(0xFF262421),
    surfaceContainer = Color(0xFF262421),
    surfaceContainerHigh = Color(0xFF2D2B28),
    surfaceContainerHighest = Color(0xFF2D2B28),   // cards: lighter than the page
)

/** The user's theme choice. Light is the default. */
enum class Appearance(val title: String) { LIGHT("Light"), DARK("Dark"), SYSTEM("System") }

/** Holds the theme choice as Compose state and keeps it in SharedPreferences. */
object AppearanceStore {
    private const val PREFS = "settings"
    private const val KEY = "appearance"

    var current by mutableStateOf(Appearance.LIGHT)
        private set

    fun load(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        current = Appearance.entries.firstOrNull { it.name == saved } ?: Appearance.LIGHT
    }

    fun set(context: Context, value: Appearance) {
        current = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
    }
}

/** Whether the app should draw dark right now, from the user's choice. */
@Composable
fun appearanceIsDark(): Boolean = when (AppearanceStore.current) {
    Appearance.LIGHT -> false
    Appearance.DARK -> true
    Appearance.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun WeatherAppTheme(darkTheme: Boolean = appearanceIsDark(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
