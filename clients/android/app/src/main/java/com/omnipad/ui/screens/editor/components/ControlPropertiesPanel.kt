package com.omnipad.ui.screens.editor.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.omnipad.data.model.ControlInstance
import com.omnipad.data.model.ControlShape
import com.omnipad.data.model.ControlType
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf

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
    val hideIcon = if (onRight) {
        Icons.Default.KeyboardArrowRight
    } else {
        Icons.Default.KeyboardArrowLeft
    }

    val showIcon = if (onRight) {
        Icons.Default.KeyboardArrowLeft
    } else {
        Icons.Default.KeyboardArrowRight
    }

    Surface(
        modifier = Modifier
            .align(if (onRight) Alignment.CenterEnd else Alignment.CenterStart)
            .width(if (expanded) 230.dp else 48.dp)
            .heightIn(max = 500.dp),
        shape = if (expanded) {
            RoundedCornerShape(0.dp)
        } else if (onRight) {
            RoundedCornerShape(
                topStart = 20.dp,
                bottomStart = 20.dp
            )
        } else {
            RoundedCornerShape(
                topEnd = 20.dp,
                bottomEnd = 20.dp
            )
        },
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

                // Panel actions: Switch Side | Delete | Hide
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onSwitchSide) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch panel side",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onDeleteControl,
                        modifier = Modifier
                            .width(68.dp)
                            .height(36.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 6.dp,
                            vertical = 0.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(
                            text = "Delete",
                            maxLines = 1
                        )
                    }

                    IconButton(onClick = onToggleExpanded) {
                        Icon(
                            imageVector = hideIcon,
                            contentDescription = "Hide properties panel",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider()

                Spacer(modifier = Modifier.height(12.dp))

                // Shape
                if (selectedControl.definition.type == ControlType.BUTTON) {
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
                                            ControlShape.RECTANGLE -> "Rectangle"
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Color
                val currentColor = selectedControl.appearance.color

                var colorMenuExpanded by remember {
                    mutableStateOf(false)
                }

                val selectedComposeColor = Color(
                    red = currentColor.red,
                    green = currentColor.green,
                    blue = currentColor.blue
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Color",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Box {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(selectedComposeColor)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape
                                )
                                .clickable {
                                    colorMenuExpanded = true
                                }
                        )

                        DropdownMenu(
                            expanded = colorMenuExpanded,
                            onDismissRequest = { colorMenuExpanded = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            CONTROL_COLOR_PALETTE.chunked(4).forEach { colorRow ->

                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 4.dp
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    colorRow.forEach { swatchColor ->

                                        val red = (swatchColor.red * 255).roundToInt()
                                        val green = (swatchColor.green * 255).roundToInt()
                                        val blue = (swatchColor.blue * 255).roundToInt()

                                        val isSelected =
                                            currentColor.red == red &&
                                                    currentColor.green == green &&
                                                    currentColor.blue == blue

                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    },
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onUpdateControl(
                                                        selectedControl.copy(
                                                            appearance = selectedControl.appearance.copy(
                                                                color = currentColor.copy(
                                                                    red = red,
                                                                    green = green,
                                                                    blue = blue
                                                                )
                                                            )
                                                        )
                                                    )

                                                    colorMenuExpanded = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected color",
                                                    tint = if (swatchColor.luminance() > 0.5f) {
                                                        Color.Black
                                                    } else {
                                                        Color.White
                                                    },
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Opacity: ${(currentColor.opacity * 100).toInt()}%"
                )

                ControlPropertySlider(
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

                // Size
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

                    ControlPropertySlider(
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

                    ControlPropertySlider(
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

                    ControlPropertySlider(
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

                // Corner Radius
                val supportsCornerRadius =
                    selectedControl.appearance.shape == ControlShape.RECTANGLE &&
                            (
                                    selectedControl.definition.type == ControlType.BUTTON ||
                                            selectedControl.definition.type == ControlType.ANALOG_TRIGGER
                                    )

                if (supportsCornerRadius) {
                    Text(
                        "Corner Radius: ${(selectedControl.appearance.cornerRadius * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall
                    )

                    ControlPropertySlider(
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

                    ControlPropertySlider(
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

                // Position
                var horizontalValue by remember(selectedControl.definition.id) {
                    mutableFloatStateOf(selectedControl.position.centerX)
                }

                Text("Horizontal: ${(horizontalValue * 100).toInt()}%")

                ControlPropertySlider(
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

                ControlPropertySlider(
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

                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            Column(
                modifier = Modifier.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = onToggleExpanded) {
                    Icon(
                        imageVector = showIcon,
                        contentDescription = "Show properties panel",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onSwitchSide) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch panel side",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private val CONTROL_COLOR_PALETTE = listOf(
    Color(0xFFA78BFA), // Violet
    Color(0xFFEF4444), // Red
    Color(0xFFF97316), // Orange
    Color(0xFFFACC15), // Yellow

    Color(0xFF84CC16), // Lime
    Color(0xFF22C55E), // Green
    Color(0xFF14B8A6), // Teal
    Color(0xFF06B6D4), // Cyan

    Color(0xFF3B82F6), // Blue
    Color(0xFF6366F1), // Indigo
    Color(0xFF8B5CF6), // Purple
    Color(0xFFEC4899), // Pink

    Color(0xFFF43F5E), // Rose
    Color(0xFFFFFFFF), // White
    Color(0xFF9CA3AF), // Grey
    Color(0xFF374151)  // Dark Grey
)

@Composable
private fun ControlPropertySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = Modifier.height(36.dp),
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}