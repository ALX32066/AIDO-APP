package com.aido.app.ui.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val Scheme = lightColorScheme(
    primary = AidoColors.Royal,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = AidoColors.RoyalLight,
    background = AidoColors.Pearl,
    onBackground = AidoColors.Navy,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = AidoColors.Navy,
    outline = AidoColors.Border,
    error = AidoColors.Danger,
)

@Composable
fun AidoTheme(
    reduceMotionSetting: Boolean,
    largerText: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // Phone-level "remove animations" / animator scale 0 also counts as reduced motion.
    val systemReduce = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val density = LocalDensity.current
    val scaled = if (largerText) Density(density.density, density.fontScale * 1.15f) else density

    CompositionLocalProvider(
        LocalReduceMotion provides (reduceMotionSetting || systemReduce),
        LocalDensity provides scaled,
    ) {
        MaterialTheme(colorScheme = Scheme, typography = AidoTypography, content = content)
    }
}
