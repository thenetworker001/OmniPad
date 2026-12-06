package com.omnipad.ui.components.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DPadControl(
    color: Color,
    modifier: Modifier = Modifier,
    interactionEnabled: Boolean = false,
    onUpPressed: () -> Unit = {},
    onUpReleased: () -> Unit = {},
    onDownPressed: () -> Unit = {},
    onDownReleased: () -> Unit = {},
    onLeftPressed: () -> Unit = {},
    onLeftReleased: () -> Unit = {},
    onRightPressed: () -> Unit = {},
    onRightReleased: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = modifier.aspectRatio(1f)
    ) {
        val cellSize = maxWidth / 3

        // Up
        DPadSegment(
            label = "▲",
            color = color,
            modifier = Modifier
                .offset(x = cellSize, y = 0.dp)
                .size(cellSize),
            interactionEnabled = interactionEnabled,
            onPressed = onUpPressed,
            onReleased = onUpReleased
        )

        // Left
        DPadSegment(
            label = "◀",
            color = color,
            modifier = Modifier
                .offset(x = 0.dp, y = cellSize)
                .size(cellSize),
            interactionEnabled = interactionEnabled,
            onPressed = onLeftPressed,
            onReleased = onLeftReleased
        )

        // Center
        Box(
            modifier = Modifier
                .offset(x = cellSize, y = cellSize)
                .size(cellSize)
                .padding(2.dp)
                .clip(RectangleShape)
                .background(color)
        )

        // Right
        DPadSegment(
            label = "▶",
            color = color,
            modifier = Modifier
                .offset(x = cellSize * 2, y = cellSize)
                .size(cellSize),
            interactionEnabled = interactionEnabled,
            onPressed = onRightPressed,
            onReleased = onRightReleased
        )

        // Down
        DPadSegment(
            label = "▼",
            color = color,
            modifier = Modifier
                .offset(x = cellSize, y = cellSize * 2)
                .size(cellSize),
            interactionEnabled = interactionEnabled,
            onPressed = onDownPressed,
            onReleased = onDownReleased
        )
    }
}

@Composable
private fun DPadSegment(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    interactionEnabled: Boolean = false,
    onPressed: () -> Unit = {},
    onReleased: () -> Unit = {}
) {
    var isPressed by remember { mutableStateOf(false) }
    val currentOnPressed by rememberUpdatedState(onPressed)
    val currentOnReleased by rememberUpdatedState(onReleased)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        label = "dpadPressScale"
    )

    Box(
        modifier = modifier
            .then(
                if (interactionEnabled) {
                    Modifier.pointerInput(interactionEnabled) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                try {
                                    currentOnPressed()
                                    tryAwaitRelease()
                                } finally {
                                    isPressed = false
                                    currentOnReleased()
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RectangleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 20.sp
            )
        }
    }
}