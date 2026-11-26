package app.datalatch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colours for the three rules. Each rule also has its own icon, so colour is never the only cue. */
@Immutable
data class RuleColors(val both: Color, val wifi: Color, val blocked: Color, val hero: Color, val onHero: Color, val heroMuted: Color)

private val LightRules = RuleColors(
    both = Color(0xFF0F766E), wifi = Color(0xFFB45309), blocked = Color(0xFFB42318),
    hero = Color(0xFF0E2A26), onHero = Color.White, heroMuted = Color(0xFFB7D3CE),
)
private val DarkRules = RuleColors(
    both = Color(0xFF0F766E), wifi = Color(0xFFB45309), blocked = Color(0xFFB42318),
    hero = Color(0xFF12332E), onHero = Color.White, heroMuted = Color(0xFFB7D3CE),
)

val LocalRuleColors = staticCompositionLocalOf { LightRules }

private val Light = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6F4F1),
    onPrimaryContainer = Color(0xFF0F4D47),
    secondary = Color(0xFFB45309),
    background = Color(0xFFF5F6F4),
    onBackground = Color(0xFF141A18),
    surface = Color(0xFFF5F6F4),
    onSurface = Color(0xFF141A18),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEEF0EE),
    onSurfaceVariant = Color(0xFF5B6461),
    outline = Color(0xFFC9CFCC),
    outlineVariant = Color(0xFFE3E6E3),
    error = Color(0xFFB42318),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF06302B),
    primaryContainer = Color(0xFF134E48),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF77),
    background = Color(0xFF111514),
    onBackground = Color(0xFFE8ECEA),
    surface = Color(0xFF111514),
    onSurface = Color(0xFFE8ECEA),
    surfaceContainer = Color(0xFF1C2220),
    surfaceContainerLow = Color(0xFF1C2220),
    surfaceVariant = Color(0xFF2A302E),
    onSurfaceVariant = Color(0xFFA9B3AF),
    outline = Color(0xFF4A5450),
    outlineVariant = Color(0xFF2A302E),
    error = Color(0xFFFF8A80),
)

@Composable
fun DataLatchTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    androidx.compose.runtime.CompositionLocalProvider(LocalRuleColors provides if (dark) DarkRules else LightRules) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
    }
}
