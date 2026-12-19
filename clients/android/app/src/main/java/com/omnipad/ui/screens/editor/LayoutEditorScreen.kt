package com.omnipad.ui.screens.editor

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.DisposableEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.omnipad.data.model.BuiltInLayouts
import com.omnipad.data.model.ControlInstance
import com.omnipad.data.model.ControlPosition
import com.omnipad.data.model.ControlShape
import com.omnipad.ui.components.controls.ControlRenderer
import com.omnipad.data.model.ControlType
import com.omnipad.data.model.ControlColor
import com.omnipad.ui.viewmodel.LayoutViewModel
import com.omnipad.data.model.ControllerLayout
import java.util.UUID

@Composable
fun LayoutEditorScreen(
    layoutViewModel: LayoutViewModel,
    initialLayout: ControllerLayout? = null,
    onBack: () -> Unit
) {
    val view = LocalView.current
    val activity = view.context as Activity

    // Hide system bars while editing.
    DisposableEffect(activity) {
        val window = activity.window

        val controller = WindowCompat.getInsetsController(
            window,
            view
        )

        val previousBehavior = controller.systemBarsBehavior

        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        controller.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = previousBehavior
        }
    }

    var layoutName by remember(initialLayout?.id) {
        mutableStateOf(initialLayout?.name ?: "Untitled Layout")
    }

    var showRenameDialog by remember {
        mutableStateOf(false)
    }

    var editedName by remember(initialLayout?.id) {
        mutableStateOf(layoutName)
    }

    var showTopToolbar by remember {
        mutableStateOf(false)
    }

    var showAddControlDialog by remember {
        mutableStateOf(false)
    }

    var expandedControlCategory by remember {
        mutableStateOf<String?>(null)
    }

    val editorControls = remember(initialLayout?.id) {
        mutableStateListOf<ControlInstance>().apply {
            addAll(initialLayout?.controls.orEmpty())
        }
    }

    var selectedControlId by remember {
        mutableStateOf<String?>(null)
    }

    var isPropertiesPanelExpanded by remember {
        mutableStateOf(true)
    }

    var propertiesPanelOnRight by remember {
        mutableStateOf(true)
    }

    val selectedControl = editorControls.firstOrNull {
        it.definition.id == selectedControlId
    }

    fun updateSelectedControl(updatedControl: ControlInstance) {
        val index = editorControls.indexOfFirst {
            it.definition.id == updatedControl.definition.id
        }

        if (index != -1) {
            editorControls[index] = updatedControl
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // -------------------------------------------------
        // Workspace grid
        // -------------------------------------------------

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val cellSize = size.width / 10f
            val columns = 10
            val rows = (size.height / cellSize).toInt() + 1

            val gridColor = Color.Gray.copy(alpha = 0.15f)

            for (i in 0..columns) {
                val x = i * cellSize

                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }

            for (i in 0..rows) {
                val y = i * cellSize

                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // -------------------------------------------------
        // Controls workspace
        // -------------------------------------------------

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val density = LocalDensity.current

            val canvasWidthPx = with(density) {
                maxWidth.toPx()
            }

            val canvasHeightPx = with(density) {
                maxHeight.toPx()
            }

            editorControls.forEach { control ->

                val controlWidth =
                    maxWidth * control.appearance.width

                val controlHeight =
                    maxHeight * control.appearance.height

                val actualWidth: androidx.compose.ui.unit.Dp
                val actualHeight: androidx.compose.ui.unit.Dp

                if (control.appearance.shape == ControlShape.CIRCLE) {
                    val diameter = minOf(controlWidth, controlHeight)
                    actualWidth = diameter
                    actualHeight = diameter
                } else {
                    actualWidth = controlWidth
                    actualHeight = controlHeight
                }

                // Actual reusable control component.
                ControlRenderer(
                    control = control,
                    modifier = Modifier.fillMaxSize(),
                    interactionEnabled = false
                )

                // Transparent selection and drag area.
                Box(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * control.position.centerX -
                                    actualWidth / 2,

                            y = maxHeight * control.position.centerY -
                                    actualHeight / 2
                        )
                        .size(
                            width = actualWidth,
                            height = actualHeight
                        )
                        .background(Color.Transparent)
                        .border(
                            width = if (
                                selectedControlId == control.definition.id
                            ) 2.dp else 0.dp,

                            color = Color.Cyan,

                            shape = when (control.appearance.shape) {
                                ControlShape.CIRCLE -> CircleShape
                                ControlShape.SQUARE -> RoundedCornerShape(0.dp)
                                else -> RoundedCornerShape(8.dp)
                            }
                        )
                        .clickable {
                            selectedControlId = control.definition.id
                        }
                        .pointerInput(control.definition.id) {
                            detectDragGestures(
                                onDragStart = {
                                    selectedControlId = control.definition.id
                                }
                            ) { change, dragAmount ->

                                change.consume()

                                val index = editorControls.indexOfFirst {
                                    it.definition.id == control.definition.id
                                }

                                if (index != -1) {
                                    val currentControl = editorControls[index]

                                    editorControls[index] = currentControl.copy(
                                        position = ControlPosition(
                                            centerX = (
                                                    currentControl.position.centerX +
                                                            dragAmount.x / canvasWidthPx
                                                    ).coerceIn(0f, 1f),

                                            centerY = (
                                                    currentControl.position.centerY +
                                                            dragAmount.y / canvasHeightPx
                                                    ).coerceIn(0f, 1f)
                                        )
                                    )
                                }
                            }
                        }
                )
            }
        }

        // -------------------------------------------------
        // Top toolbar
        // -------------------------------------------------

        if (showTopToolbar) {

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),

                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 4.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Back
                    TextButton(onClick = onBack) {
                        Text("←")
                    }

                    // Layout name
                    TextButton(
                        onClick = {
                            editedName = layoutName
                            showRenameDialog = true
                        }
                    ) {
                        Text(
                            text = "$layoutName ✎",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Add Control
                    Button(
                        onClick = {
                            showAddControlDialog = true
                        }
                    ) {
                        Text("+ Add Control")
                    }

                    // Save (will be connected later)
                    Button(
                        onClick = {
                            layoutViewModel.saveLayout(
                                existingLayoutId = initialLayout?.id,
                                name = layoutName,
                                controls = editorControls.toList(),
                                onSaved = onBack
                            )
                        }
                    ) {
                        Text("Save")
                    }

                    // Collapse toolbar
                    TextButton(
                        onClick = {
                            showTopToolbar = false
                        }
                    ) {
                        Text("⌃")
                    }
                }
            }

        } else {

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),

                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                tonalElevation = 4.dp
            ) {
                TextButton(
                    onClick = {
                        showTopToolbar = true
                    },
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 0.dp
                    )
                ) {
                    Text("⌄")
                }
            }
        }


        // -------------------------------------------------
// Control Properties Panel
// -------------------------------------------------

        if (selectedControl != null) {

            val panelAlignment = if (propertiesPanelOnRight) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            }

            Surface(
                modifier = Modifier
                    .align(panelAlignment)
                    .padding(
                        horizontal = 12.dp
                    )
                    .width(if (isPropertiesPanelExpanded) 230.dp else 48.dp)
                    .heightIn(max = 500.dp),

                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {

                if (isPropertiesPanelExpanded) {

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

                            TextButton(
                                onClick = {
                                    isPropertiesPanelExpanded = false
                                }
                            ) {
                                Text(if (propertiesPanelOnRight) "→" else "←")
                            }
                        }

                        HorizontalDivider()

                        // Switch panel side
                        TextButton(
                            onClick = {
                                propertiesPanelOnRight = !propertiesPanelOnRight
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("⇄ Switch Side")
                        }

                        HorizontalDivider()

                        // -------------------------
// Shape
// -------------------------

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
                                            updateSelectedControl(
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

                        // -------------------------
                        // Size
                        // -------------------------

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

                                    updateSelectedControl(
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

                                    updateSelectedControl(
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

                                    updateSelectedControl(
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

                        // -------------------------
                        // Corner Radius
                        // -------------------------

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
                                    updateSelectedControl(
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

                        // -------------------------
                        // Rotation
                        // -------------------------

                        if (selectedControl.definition.type == ControlType.ANALOG_TRIGGER) {

                            Text(
                                "Rotation: ${selectedControl.appearance.rotationDegrees.toInt()}°",
                                style = MaterialTheme.typography.titleSmall
                            )

                            Slider(
                                value = selectedControl.appearance.rotationDegrees.coerceIn(0f, 360f),
                                onValueChange = { newValue ->
                                    updateSelectedControl(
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

                        // -------------------------
                        // Color
                        // -------------------------

                        Text(
                            "Color",
                            style = MaterialTheme.typography.titleSmall
                        )

                        val currentColor = selectedControl.appearance.color

                        // Red
                        Text("Red: ${currentColor.red}")

                        Slider(
                            value = currentColor.red.toFloat(),
                            onValueChange = { newValue ->
                                updateSelectedControl(
                                    selectedControl.copy(
                                        appearance = selectedControl.appearance.copy(
                                            color = currentColor.copy(red = newValue.toInt())
                                        )
                                    )
                                )
                            },
                            valueRange = 0f..255f
                        )

                        // Green
                        Text("Green: ${currentColor.green}")

                        Slider(
                            value = currentColor.green.toFloat(),
                            onValueChange = { newValue ->
                                updateSelectedControl(
                                    selectedControl.copy(
                                        appearance = selectedControl.appearance.copy(
                                            color = currentColor.copy(green = newValue.toInt())
                                        )
                                    )
                                )
                            },
                            valueRange = 0f..255f
                        )

                        // Blue
                        Text("Blue: ${currentColor.blue}")

                        Slider(
                            value = currentColor.blue.toFloat(),
                            onValueChange = { newValue ->
                                updateSelectedControl(
                                    selectedControl.copy(
                                        appearance = selectedControl.appearance.copy(
                                            color = currentColor.copy(blue = newValue.toInt())
                                        )
                                    )
                                )
                            },
                            valueRange = 0f..255f
                        )

                        // Opacity
                        Text(
                            "Opacity: ${(currentColor.opacity * 100).toInt()}%"
                        )

                        Slider(
                            value = currentColor.opacity,
                            onValueChange = { newValue ->
                                updateSelectedControl(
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

                        // -------------------------
                        // Position
                        // -------------------------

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

                                updateSelectedControl(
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

                                updateSelectedControl(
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

                        // Delete Button
                        Button(
                            onClick = {
                                editorControls.removeAll {
                                    it.definition.id == selectedControl.definition.id
                                }
                                selectedControlId = null
                            },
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

                        // Expand
                        TextButton(
                            onClick = {
                                isPropertiesPanelExpanded = true
                            }
                        ) {
                            Text(if (propertiesPanelOnRight) "←" else "→")
                        }

                        // Switch side
                        TextButton(
                            onClick = {
                                propertiesPanelOnRight = !propertiesPanelOnRight
                            }
                        ) {
                            Text("⇄")
                        }
                    }
                }
            }
        }
    }

    // -------------------------------------------------
    // Add Control dialog
    // -------------------------------------------------

    if (showAddControlDialog) {

        val categories = listOf(
            "Face Buttons" to listOf(
                "A" to "button_a",
                "B" to "button_b",
                "X" to "button_x",
                "Y" to "button_y"
            ),

            "Shoulder Buttons" to listOf(
                "L1" to "left_bumper",
                "R1" to "right_bumper"
            ),

            "D-pad" to listOf(
                "D-pad" to "dpad"
            ),

            "Analog Sticks" to listOf(
                "Left Analog Stick" to "left_stick",
                "Right Analog Stick" to "right_stick"
            ),

            "Stick Clicks" to listOf(
                "L3 - Left Stick Click" to "left_stick_click",
                "R3 - Right Stick Click" to "right_stick_click"
            ),

            "Triggers" to listOf(
                "L2" to "left_trigger",
                "R2" to "right_trigger"
            ),

            "System Buttons" to listOf(
                "Start" to "start_button",
                "Back / Select" to "back_button",
                "Guide / Home" to "guide_button"
            )
        )

        AlertDialog(
            onDismissRequest = {
                showAddControlDialog = false
            },

            title = {
                Text("Add Control")
            },

            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {

                    categories.forEach { (category, controls) ->

                        TextButton(
                            onClick = {
                                expandedControlCategory =
                                    if (expandedControlCategory == category) {
                                        null
                                    } else {
                                        category
                                    }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(category)

                                Text(
                                    if (expandedControlCategory == category) {
                                        "⌃"
                                    } else {
                                        "⌄"
                                    }
                                )
                            }
                        }

                        if (expandedControlCategory == category) {

                            controls.forEach { (label, controlId) ->

                                val defaultControl =
                                    BuiltInLayouts.DEFAULT_GAMEPAD.controls
                                        .firstOrNull {
                                            it.definition.id == controlId
                                        }

                                val alreadyAdded = defaultControl != null &&
                                        editorControls.any {
                                            it.definition.type == defaultControl.definition.type &&
                                                    it.definition.mapping == defaultControl.definition.mapping
                                        }

                                TextButton(
                                    onClick = {

                                        if (defaultControl != null && !alreadyAdded) {

                                            val newControl = defaultControl.copy(
                                                definition = defaultControl.definition.copy(
                                                    id = UUID.randomUUID().toString()
                                                ),
                                                position = ControlPosition(
                                                    centerX = 0.5f,
                                                    centerY = 0.5f
                                                )
                                            )

                                            editorControls.add(newControl)
                                            selectedControlId = newControl.definition.id
                                        }

                                        showAddControlDialog = false
                                        expandedControlCategory = null
                                    },

                                    enabled = !alreadyAdded,

                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (alreadyAdded) {
                                            "$label (Added)"
                                        } else {
                                            label
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showAddControlDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // -------------------------------------------------
    // Rename dialog
    // -------------------------------------------------

    if (showRenameDialog) {

        AlertDialog(
            onDismissRequest = {
                showRenameDialog = false
            },

            title = {
                Text("Rename Layout")
            },

            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = {
                        editedName = it
                    },
                    label = {
                        Text("Layout name")
                    },
                    singleLine = true
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        layoutName = editedName.trim()
                        showRenameDialog = false
                    },
                    enabled = editedName.isNotBlank()
                ) {
                    Text("Save")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showRenameDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}