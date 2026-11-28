package com.businesstracker.mileage.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.businesstracker.mileage.R
import com.businesstracker.mileage.ui.theme.SlateNeutral

@Composable
internal fun IllustratedVehicleBackground(
    vehicleName: String,
    surface: Color,
    clearWidth: Dp,
    modifier: Modifier = Modifier,
    fadeBottom: Boolean = false
) {
    val artwork = when {
        vehicleName.contains("Model 3", ignoreCase = true) -> R.drawable.vehicle_model3_red
        vehicleName.contains("Model Y", ignoreCase = true) -> R.drawable.vehicle_modely_white
        else -> R.drawable.vehicle_unknown
    }
    val filter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.60f) })
    }
    Box(modifier) {
        Image(
            painter = painterResource(artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomEnd,
            colorFilter = filter,
            modifier = Modifier.matchParentSize()
        )
        Canvas(Modifier.matchParentSize()) {
            // Widen the fade toward the text. End it before the front of the car.
            val slope = 0.40f
            val fadeX = size.width * 0.40f / (1 + slope * slope)
            val textAdjustment = (clearWidth.toPx() - size.width * 0.54f)
                .coerceIn(0f, size.width * 0.04f)
            val start = Offset(size.width * 0.12f + textAdjustment, size.height * 0.64f)
            drawRect(
                Brush.linearGradient(
                    0f to surface,
                    0.20f to surface.copy(alpha = 0.93f),
                    0.50f to surface.copy(alpha = 0.57f),
                    0.80f to surface.copy(alpha = 0.13f),
                    1f to surface.copy(alpha = 0f),
                    start = start,
                    end = start + Offset(fadeX, fadeX * slope)
                )
            )
            if (fadeBottom) {
                // Protect the live metric header without extending its wider mask over the car.
                drawRect(
                    Brush.verticalGradient(
                        0f to surface.copy(alpha = 0.92f),
                        0.30f to surface.copy(alpha = 0.78f),
                        0.58f to surface.copy(alpha = 0f),
                        endY = size.height
                    )
                )
                drawRect(
                    Brush.verticalGradient(
                        colors = listOf(surface.copy(alpha = 0f), surface),
                        startY = size.height * 0.82f,
                        endY = size.height
                    )
                )
            }
        }
    }
}

@Composable
internal fun RoadHighwayIcon(
    modifier: Modifier = Modifier,
    tint: Color = SlateNeutral
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.2.dp.toPx()

        // Left lane border (angled /)
        drawLine(
            color = tint,
            start = Offset(w * 0.40f, 0f),
            end = Offset(w * 0.16f, h),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Right lane border (angled \)
        drawLine(
            color = tint,
            start = Offset(w * 0.60f, 0f),
            end = Offset(w * 0.84f, h),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Dashed center line (|)
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.08f),
            end = Offset(w * 0.50f, h * 0.40f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.60f),
            end = Offset(w * 0.50f, h * 0.92f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}
