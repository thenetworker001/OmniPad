package com.omnipad.ui.screens.editor.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omnipad.data.model.ControlInstance
import com.omnipad.data.model.ControlShape
import com.omnipad.data.model.ControlType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember

@Composable
fun BoxScope.ControlPropertiesPanel(
    selectedControl: ControlInstance,
    expanded: Boolean,
    onRight: Boolean,
    onUpdateControl: (ControlInstance) -> Unit,
    onDeleteControl: () -> Unit,
    onToggleExpanded: () -> Unit,
    onSwitchSide: () -> Unit
) {
    val panelAlignment = if (onRight) {
        Alignment.CenterEnd
    } else {
        Alignment.CenterStart
    }

    Surface(
        modifier = Modifier
            .align(panelAlignment)
            .padding(horizontal = 12.dp)
            .width(if (expanded) 230.dp else 48.dp)
            .heightIn(max = 500.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        if (expanded) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Panel header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Properties",
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextButton(onClick = onToggleExpanded) {
                        Text(if (onRight) "→" else "←")
                    }
                }

                HorizontalDivider()

                // Switch panel side
                TextButton(
                    onClick = onSwitchSide,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⇄ Switch Side")
                }

                HorizontalDivider()

                // Shape
                if (selectedControl.definition.type == ControlType.BUTTON) {
                    Text(
                        "Shape",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ControlShape.entries.forEach { shape ->
                            FilterChip(
                                selected = selectedControl.appearance.shape == shape,
                                onClick = {
                                    onUpdateControl(
                                        selectedControl.copy(
                                            appearance = selectedControl.appearance.copy(
                                                shape = shape
                                            )
                                        )
                                    )
                                },
                                label = {
                                    Text(
                                        when (shape) {
                                            ControlShape.CIRCLE -> "Circle"
                                            ControlShape.SQUARE -> "Square"
                                            ControlShape.ROUNDED_RECTANGLE -> "Rounded"
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Size
                Text(
                    "Size",
                    style = MaterialTheme.typography.titleSmall
                )

                val isCircular =
                    selectedControl.definition.type == ControlType.ANALOG_STICK ||
                            (
                                    selectedControl.definition.type == ControlType.BUTTON &&
                                            selectedControl.appearance.shape == ControlShape.CIRCLE
                                    )

                val isDpad =
                    selectedControl.definition.type == ControlType.DPAD

                if (isCircular || isDpad) {
                    val sizeValue = minOf(
                        selectedControl.appearance.width,
                        selectedControl.appearance.height
                    )

                    Text(
                        if (isCircular) {
                            "Diameter: ${(sizeValue * 100).toInt()}%"
                        } else {
                            "Size: ${(sizeValue * 100).toInt()}%"
                        }
                    )

                    Slider(
                        value = sizeValue.coerceIn(0.05f, 0.60f),
                        onValueChange = { newValue ->
                            onUpdateControl(
                                selectedControl.copy(
                                    appearance = selectedControl.appearance.copy(
                                        width = newValue,
                                        height = newValue
                                    )
                                )
                            )
                        },
                        valueRange = 0.05f..0.60f
                    )
                } else {
                    Text(
                        "Width: ${(selectedControl.appearance.width * 100).toInt()}%"
                    )

                    Slider(
                        value = selectedControl.appearance.width.coerceIn(0.05f, 0.60f),
                        onValueChange = { newValue ->
                            onUpdateControl(
                                selectedControl.copy(
                                    appearance = selectedControl.appearance.copy(
                                        width = newValue
                                    )
                                )
                            )
                        },
                        valueRange = 0.05f..0.60f
                    )

                    Text(
                        "Height: ${(selectedControl.appearance.height * 100).toInt()}%"
                    )

                    Slider(
                        value = selectedControl.appearance.height.coerceIn(0.05f, 0.60f),
                        onValueChange = { newValue ->
                            onUpdateControl(
                                selectedControl.copy(
                                    appearance = selectedControl.appearance.copy(
                                        height = newValue
                                    )
                                )
                            )
                        },
                        valueRange = 0.05f..0.60f
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Spacer(modifier = Modifier.height(12.dp))

                // Corner Radius
                val supportsCornerRadius =
                    selectedControl.appearance.shape == ControlShape.ROUNDED_RECTANGLE &&
                            (
                                    selectedControl.definition.type == ControlType.BUTTON ||
                                            selectedControl.definition.type == ControlType.ANALOG_TRIGGER
                                    )

                if (supportsCornerRadius) {
                    Text(
                        "Corner Radius: ${(selectedControl.appearance.cornerRadius * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Slider(
                        value = selectedControl.appearance.cornerRadius.coerceIn(0f, 0.5f),
                        onValueChange = { newValue ->
                            onUpdateControl(
                                selectedControl.copy(
                                    appearance = selectedControl.appearance.copy(
                                        cornerRadius = newValue
                                    )
                                )
                            )
                        },
                        valueRange = 0f..0.5f
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Rotation
                if (selectedControl.definition.type == ControlType.ANALOG_TRIGGER) {
                    Text(
                        "Rotation: ${selectedControl.appearance.rotationDegrees.toInt()}°",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Slider(
                        value = selectedControl.appearance.rotationDegrees.coerceIn(0f, 360f),
                        onValueChange = { newValue ->
                            onUpdateControl(
                                selectedControl.copy(
                                    appearance = selectedControl.appearance.copy(
                                        rotationDegrees = newValue
                                    )
                                )
                            )
                        },
                        valueRange = 0f..360f
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Color
                Text(
                    "Color",
                    style = MaterialTheme.typography.titleSmall
                )

                val currentColor = selectedControl.appearance.color

                Text("Red: ${currentColor.red}")

                Slider(
                    value = currentColor.red.toFloat(),
                    onValueChange = { newValue ->
                        onUpdateControl(
                            selectedControl.copy(
                                appearance = selectedControl.appearance.copy(
                                    color = currentColor.copy(red = newValue.toInt())
                                )
                            )
                        )
                    },
                    valueRange = 0f..255f
                )

                Text("Green: ${currentColor.green}")

                Slider(
                    value = currentColor.green.toFloat(),
                    onValueChange = { newValue ->
                        onUpdateControl(
                            selectedControl.copy(
                                appearance = selectedControl.appearance.copy(
                                    color = currentColor.copy(green = newValue.toInt())
                                )
                            )
                        )
                    },
                    valueRange = 0f..255f
                )

                Text("Blue: ${currentColor.blue}")

                Slider(
                    value = currentColor.blue.toFloat(),
                    onValueChange = { newValue ->
                        onUpdateControl(
                            selectedControl.copy(
                                appearance = selectedControl.appearance.copy(
                                    color = currentColor.copy(blue = newValue.toInt())
                                )
                            )
                        )
                    },
                    valueRange = 0f..255f
                )

                Text(
                    "Opacity: ${(currentColor.opacity * 100).toInt()}%"
                )

                Slider(
                    value = currentColor.opacity,
                    onValueChange = { newValue ->
                        onUpdateControl(
                            selectedControl.copy(
                                appearance = selectedControl.appearance.copy(
                                    color = currentColor.copy(opacity = newValue)
                                )
                            )
                        )
                    },
                    valueRange = 0f..1f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Position
                Text(
                    "Position",
                    style = MaterialTheme.typography.titleSmall
                )

                var horizontalValue by remember(selectedControl.definition.id) {
                    mutableFloatStateOf(selectedControl.position.centerX)
                }

                Text("Horizontal: ${(horizontalValue * 100).toInt()}%")

                Slider(
                    value = horizontalValue,
                    onValueChange = { newValue ->
                        horizontalValue = newValue

                        onUpdateControl(
                            selectedControl.copy(
                                position = selectedControl.position.copy(
                                    centerX = newValue
                                )
                            )
                        )
                    },
                    valueRange = 0f..1f
                )

                var verticalValue by remember(selectedControl.definition.id) {
                    mutableFloatStateOf(selectedControl.position.centerY)
                }

                Text("Vertical: ${(verticalValue * 100).toInt()}%")

                Slider(
                    value = verticalValue,
                    onValueChange = { newValue ->
                        verticalValue = newValue

                        onUpdateControl(
                            selectedControl.copy(
                                position = selectedControl.position.copy(
                                    centerY = newValue
                                )
                            )
                        )
                    },
                    valueRange = 0f..1f
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Delete
                Button(
                    onClick = onDeleteControl,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete Control")
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextButton(onClick = onToggleExpanded) {
                    Text(if (onRight) "←" else "→")
                }

                TextButton(onClick = onSwitchSide) {
                    Text("⇄")
                }
            }
        }
    }
}