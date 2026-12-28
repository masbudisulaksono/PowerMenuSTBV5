package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BackgroundPreset
import com.example.data.PowerMenuSettings
import com.example.ui.theme.LocalPowerMenuExtras
import java.io.File

@Composable
fun BackgroundLayer(
    settings: PowerMenuSettings,
    modifier: Modifier = Modifier,
) {
    val extras = LocalPowerMenuExtras.current
    val baseColor = MaterialTheme.colorScheme.background
    val accentColor = MaterialTheme.colorScheme.primary
    val preset = settings.backgroundPreset
    val bgModel: Any? = remember(preset, settings.customBackgroundPath) {
        when (preset) {
            BackgroundPreset.NONE -> null
            BackgroundPreset.CUSTOM -> settings.customBackgroundPath
                ?.takeIf { it.isNotBlank() && File(it).exists() }
                ?.let { File(it) }
            else -> preset.drawableRes
        }
    }

    val previewPainter = if (LocalInspectionMode.current && preset.drawableRes != null) {
        painterResource(preset.drawableRes)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Base atmospheric gradient always rendered beneath images for seamless crossfade.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            baseColor,
                            extras.gradientEnd,
                            baseColor,
                        )
                    )
                )
        )

        // Subtle radial accent glow for theme-gradient mode or behind translucent imagery.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (bgModel == null) 0.20f else 0.08f),
                            Color.Transparent,
                        ),
                        radius = 1100f,
                    )
                )
        )

        Crossfade(
            targetState = bgModel,
            animationSpec = tween(durationMillis = 360),
            label = "bg_crossfade",
        ) { model ->
            if (model != null) {
                AsyncImage(
                    model = model,
                    contentDescription = stringResource(R.string.cd_background_image),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // User-controlled darkness overlay ensures cards and text stay crisp on bright photos.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(baseColor.copy(alpha = settings.bgDimAlpha))
        )

        // Soft top-to-bottom vignette for cinematic depth.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.42f),
                        )
                    )
                )
        )
    }
}
