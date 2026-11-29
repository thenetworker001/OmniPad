package com.omnipad.ui.components.controls

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun AnalogStickControl(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    interactionEnabled: Boolean = false,
    onValueChange: (Float, Float) -> Unit = { _, _ -> }
) {
    var thumbOffset by remember {
        mutableStateOf(Offset.Zero)
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)

    val backgroundColor = androidx.compose.ui.graphics.lerp(
        color,
        Color.Black.copy(alpha = color.alpha),
        0.75f
    )

    val interactionModifier = if (interactionEnabled) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    thumbOffset = Offset.Zero
                    currentOnValueChange(0f, 0f)
                },
                onDragCancel = {
                    thumbOffset = Offset.Zero
                    currentOnValueChange(0f, 0f)
                }
            ) { change, dragAmount ->

                change.consume()

                val newX = thumbOffset.x + dragAmount.x
                val newY = thumbOffset.y + dragAmount.y

                val distance = sqrt(newX * newX + newY * newY)
                val maxDistance = size.width * 0.30f

                thumbOffset = if (distance > maxDistance) {
                    val scale = maxDistance / distance
                    Offset(newX * scale, newY * scale)
                } else {
                    Offset(newX, newY)
                }

                val normalizedX =
                    (thumbOffset.x / maxDistance).coerceIn(-1f, 1f)

                val normalizedY =
                    (thumbOffset.y / maxDistance).coerceIn(-1f, 1f)

                currentOnValueChange(normalizedX, normalizedY)
            }
        }
    } else {
        Modifier
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .then(interactionModifier),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = backgroundColor
        ) {}

        Surface(
            modifier = Modifier
                .size(maxWidth * 0.4f)
                .offset {
                    IntOffset(
                        thumbOffset.x.roundToInt(),
                        thumbOffset.y.roundToInt()
                    )
                },
            shape = CircleShape,
            color = color,
            shadowElevation = 4.dp
        ) {}
    }
}