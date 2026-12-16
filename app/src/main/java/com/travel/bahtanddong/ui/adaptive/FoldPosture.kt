package com.travel.bahtanddong.ui.adaptive

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

enum class ScreenPosture {
    COMPACT_COVER,     // Fold 8 cover screen or standard phone
    UNFOLDED_DUAL,     // Fold 8 unfolded (book / dual-pane 4:3)
    FLEX_TABLETOP      // Fold 8 half-opened horizontally (top display, bottom controls)
}

data class AdaptiveWindowState(
    val posture: ScreenPosture,
    val hingeWidthDp: Dp = 0.dp,
    val hingeHeightDp: Dp = 0.dp,
    val screenWidthDp: Int = 360
) {
    val isDualPane: Boolean get() = posture == ScreenPosture.UNFOLDED_DUAL
    val isFlexMode: Boolean get() = posture == ScreenPosture.FLEX_TABLETOP
}

@Composable
fun rememberAdaptiveWindowState(): AdaptiveWindowState {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val widthDp = configuration.screenWidthDp

    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }

    LaunchedEffect(context) {
        val activity = context as? Activity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { layoutInfo ->
                foldingFeature = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
            }
    }

    val feature = foldingFeature
    val posture = when {
        feature != null &&
            feature.state == FoldingFeature.State.HALF_OPENED &&
            feature.orientation == FoldingFeature.Orientation.HORIZONTAL -> {
            ScreenPosture.FLEX_TABLETOP
        }
        feature != null &&
            feature.orientation == FoldingFeature.Orientation.VERTICAL -> {
            ScreenPosture.UNFOLDED_DUAL
        }
        widthDp >= 600 -> ScreenPosture.UNFOLDED_DUAL
        else -> ScreenPosture.COMPACT_COVER
    }

    val hingeWidthDp = if (feature != null && feature.orientation == FoldingFeature.Orientation.VERTICAL) {
        with(density) { feature.bounds.width().toDp() }.coerceAtLeast(16.dp)
    } else if (posture == ScreenPosture.UNFOLDED_DUAL) {
        20.dp // Safe center gutter for Z Fold 8 crease
    } else {
        0.dp
    }

    val hingeHeightDp = if (feature != null && feature.orientation == FoldingFeature.Orientation.HORIZONTAL) {
        with(density) { feature.bounds.height().toDp() }.coerceAtLeast(16.dp)
    } else {
        0.dp
    }

    return AdaptiveWindowState(
        posture = posture,
        hingeWidthDp = hingeWidthDp,
        hingeHeightDp = hingeHeightDp,
        screenWidthDp = widthDp
    )
}
