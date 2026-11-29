package com.omnipad.ui.components.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.omnipad.data.model.ControlAppearance
import com.omnipad.data.model.ControlShape

@Composable
fun ButtonControl(
    appearance: ControlAppearance,
    label: String,
    modifier: Modifier = Modifier,
    interactionEnabled: Boolean = false,
    onPressed: () -> Unit = {},
    onReleased: () -> Unit = {}
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        label = "buttonPressScale"
    )

    val shape = when (appearance.shape) {
        ControlShape.CIRCLE -> CircleShape
        ControlShape.SQUARE -> RectangleShape
        ControlShape.ROUNDED_RECTANGLE -> RoundedCornerShape(
            percent = (appearance.cornerRadius * 100)
                .toInt()
                .coerceIn(0, 50)
        )
    }

    val buttonColor = Color(
        red = appearance.color.red / 255f,
        green = appearance.color.green / 255f,
        blue = appearance.color.blue / 255f,
        alpha = appearance.color.opacity
    )

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (interactionEnabled) {
                    Modifier.pointerInput(interactionEnabled) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                try {
                                    onPressed()
                                    tryAwaitRelease()
                                } finally {
                                    isPressed = false
                                    onReleased()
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
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .background(buttonColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}