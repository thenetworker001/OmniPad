package com.omnipad.ui.components.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.sp
import com.omnipad.data.model.ControlAppearance
import com.omnipad.data.model.ControlShape

@Composable
fun TriggerControl(
    appearance: ControlAppearance,
    //label: String,
    modifier: Modifier = Modifier,
    interactionEnabled: Boolean = false,
    onValueChange: (Float) -> Unit = {}
) {
    var triggerValue by remember {
        mutableFloatStateOf(0f)
    }

    val animatedValue by animateFloatAsState(
        targetValue = triggerValue,
        label = "triggerValue"
    )

    val triggerColor = Color(
        red = appearance.color.red / 255f,
        green = appearance.color.green / 255f,
        blue = appearance.color.blue / 255f,
        alpha = appearance.color.opacity
    )

    val backgroundColor = lerp(
        start = triggerColor,
        stop = Color.Black.copy(alpha = triggerColor.alpha),
        fraction = 0.65f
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

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .pointerInput(interactionEnabled, onValueChange) {

                if (interactionEnabled) {
                    awaitEachGesture {

                        val down = awaitFirstDown(
                            requireUnconsumed = false
                        )

                        fun updateValue(position: Offset) {
                            val value = (
                                    1f - position.y / size.height
                                    ).coerceIn(0f, 1f)

                            triggerValue = value
                            onValueChange(value)
                        }

                        updateValue(down.position)
                        down.consume()

                        try {
                            var pointerPressed = true

                            while (pointerPressed) {
                                val event = awaitPointerEvent()

                                val change = event.changes
                                    .firstOrNull { it.id == down.id }
                                    ?: break

                                if (change.pressed) {
                                    updateValue(change.position)
                                    change.consume()
                                }

                                pointerPressed = change.pressed
                            }
                        } finally {
                            triggerValue = 0f
                            onValueChange(0f)
                        }
                    }
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {

        // Analog pressure indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(animatedValue)
                .clip(shape)
                .background(triggerColor)
        )

//        // Trigger label
//        Text(
//            //text = label,
//            color = Color.White,
//            fontSize = 16.sp,
//            modifier = Modifier.align(Alignment.Center)
//        )
    }
}