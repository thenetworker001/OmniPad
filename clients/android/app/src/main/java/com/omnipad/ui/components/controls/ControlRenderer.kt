package com.omnipad.ui.components.controls

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.omnipad.data.model.ControlInstance
import com.omnipad.data.model.ControlMapping
import com.omnipad.data.model.ControlType
import com.omnipad.data.model.GamepadButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.omnipad.data.model.ControlShape
import com.omnipad.data.model.GamepadAxis
import androidx.compose.ui.graphics.graphicsLayer
@Composable
fun ControlRenderer(
    control: ControlInstance,
    modifier: Modifier = Modifier,
    interactionEnabled: Boolean = false,
    onButtonPressed: (GamepadButton) -> Unit = {},
    onButtonReleased: (GamepadButton) -> Unit = {},
    onTriggerValueChanged: (GamepadAxis, Float) -> Unit = { _, _ -> },
    onAxisValueChanged: (GamepadAxis, Float) -> Unit = { _, _ -> },
) {
    val appearance = control.appearance
    val position = control.position

    BoxWithConstraints(modifier = modifier) {

        val calculatedWidth = maxWidth * appearance.width
        val calculatedHeight = maxHeight * appearance.height

        val controlWidth: Dp
        val controlHeight: Dp

        if (appearance.shape == ControlShape.CIRCLE) {
            val diameter = minOf(calculatedWidth, calculatedHeight)
            controlWidth = diameter
            controlHeight = diameter
        } else {
            controlWidth = calculatedWidth
            controlHeight = calculatedHeight
        }

        Box(
            modifier = Modifier
                .offset(
                    x = maxWidth * position.centerX - controlWidth / 2,
                    y = maxHeight * position.centerY - controlHeight / 2
                )
                .size(
                    width = controlWidth,
                    height = controlHeight
                )
        ) {

            when (control.definition.type) {

                ControlType.BUTTON -> {

                    val mapping =
                        control.definition.mapping as? ControlMapping.ButtonMapping

                    if (mapping != null) {
                        val button = mapping.button

                        val label = when (button) {
                            GamepadButton.LEFT_BUMPER -> "L1"
                            GamepadButton.RIGHT_BUMPER -> "R1"
                            GamepadButton.START -> "START"
                            GamepadButton.BACK -> "BACK"
                            GamepadButton.GUIDE -> "GUIDE"
                            GamepadButton.LEFT_STICK -> "L3"
                            GamepadButton.RIGHT_STICK -> "R3"
                            else -> button.name
                        }

                        ButtonControl(
                            appearance = appearance,
                            label = label,
                            modifier = Modifier.fillMaxSize(),
                            interactionEnabled = interactionEnabled,
                            onPressed = {
                                onButtonPressed(button)
                            },
                            onReleased = {
                                onButtonReleased(button)
                            }
                        )
                    }
                }

                ControlType.DPAD -> {

                    val mapping =
                        control.definition.mapping as? ControlMapping.DpadMapping

                    if (mapping != null) {

                        val dpadColor = appearance.color

                        DPadControl(
                            color = Color(
                                red = dpadColor.red / 255f,
                                green = dpadColor.green / 255f,
                                blue = dpadColor.blue / 255f,
                                alpha = dpadColor.opacity
                            ),
                            modifier = Modifier.fillMaxSize(),
                            interactionEnabled = interactionEnabled,

                            onUpPressed = {
                                onButtonPressed(mapping.up)
                            },
                            onUpReleased = {
                                onButtonReleased(mapping.up)
                            },

                            onDownPressed = {
                                onButtonPressed(mapping.down)
                            },
                            onDownReleased = {
                                onButtonReleased(mapping.down)
                            },

                            onLeftPressed = {
                                onButtonPressed(mapping.left)
                            },
                            onLeftReleased = {
                                onButtonReleased(mapping.left)
                            },

                            onRightPressed = {
                                onButtonPressed(mapping.right)
                            },
                            onRightReleased = {
                                onButtonReleased(mapping.right)
                            }
                        )
                    }
                }

                ControlType.ANALOG_STICK -> {

                    val mapping =
                        control.definition.mapping as? ControlMapping.JoystickMapping

                    if (mapping != null) {
                        val stickColor = appearance.color

                        AnalogStickControl(
                            modifier = Modifier.fillMaxSize(),
                            color = Color(
                                red = stickColor.red / 255f,
                                green = stickColor.green / 255f,
                                blue = stickColor.blue / 255f,
                                alpha = stickColor.opacity
                            ),
                            interactionEnabled = interactionEnabled,
                            onValueChange = { x, y ->
                                onAxisValueChanged(mapping.xAxis, x)
                                onAxisValueChanged(mapping.yAxis, y)
                            }
                        )
                    }
                }

                ControlType.ANALOG_TRIGGER -> {

                    val mapping =
                        control.definition.mapping as? ControlMapping.TriggerMapping

                    if (mapping != null) {

//                        val label = when (mapping.axis) {
//                            GamepadAxis.LEFT_TRIGGER -> "L2"
//                            GamepadAxis.RIGHT_TRIGGER -> "R2"
//                            else -> ""
//                        }

                        TriggerControl(
                            appearance = appearance,
                            //label = label,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationZ = appearance.rotationDegrees
                                },
                            interactionEnabled = interactionEnabled,
                            onValueChange = { value ->
                                onTriggerValueChanged(mapping.axis, value)
                            }
                        )
                    }
                }
            }
        }
    }
}