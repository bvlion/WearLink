package info.bvlion.wearlink.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.protolayout.types.argb

// 指定しない役割には Material 3 の既定色（紫系）が使われるため、primary 系以外もブランドの赤でそろえる
internal val wearColorScheme = ColorScheme(
  primary = Color(0xFFFF5252),
  primaryDim = Color(0xFFF4081F),
  primaryContainer = Color(0xFF5C1A1E),
  onPrimary = Color(0xFFFFFFFF),
  onPrimaryContainer = Color(0xFFFFDAD8),
  secondary = Color(0xFFF4081F),
  secondaryDim = Color(0xFFC20619),
  secondaryContainer = Color(0xFF4E1519),
  onSecondary = Color(0xFFFFFFFF),
  onSecondaryContainer = Color(0xFFFFDAD8),
  tertiary = Color(0xFFFF8A80),
  tertiaryDim = Color(0xFFE5736A),
  tertiaryContainer = Color(0xFF5C2A26),
  onTertiary = Color(0xFF000000),
  onTertiaryContainer = Color(0xFFFFDAD5),
  surfaceContainerLow = Color(0xFF17181A),
  surfaceContainer = Color(0xFF202124),
  surfaceContainerHigh = Color(0xFF303134),
  onSurface = Color(0xFFFFFFFF),
  onSurfaceVariant = Color(0xFFBDBDBD),
  outline = Color(0xFF8E8E8E),
  outlineVariant = Color(0xFF444444),
  background = Color(0xFF000000),
  onBackground = Color(0xFFFFFFFF),
  error = Color(0xFFCF6679),
  onError = Color(0xFF000000),
)

internal val tileColorScheme = androidx.wear.protolayout.material3.ColorScheme(
  primary = wearColorScheme.primary.toArgb().argb,
  onPrimary = wearColorScheme.onPrimary.toArgb().argb,
  surfaceContainer = wearColorScheme.surfaceContainer.toArgb().argb,
  onSurface = wearColorScheme.onSurface.toArgb().argb,
  background = wearColorScheme.background.toArgb().argb,
  onBackground = wearColorScheme.onBackground.toArgb().argb,
)

@Composable
fun WearLinkTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = wearColorScheme,
    content = content
  )
}
