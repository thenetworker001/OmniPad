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
import com.omnipad.ui.screens.editor.components.EditorToolbar
import com.omnipad.ui.screens.editor.components.ControlPropertiesPanel
import com.omnipad.data.validation.LayoutValidator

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

    val currentControls = editorControls.toList()

    val validationLayout = ControllerLayout(
        id = initialLayout?.id ?: "editor-validation",
        name = layoutName,
        description = initialLayout?.description ?: "",
        isBuiltIn = false,
        controls = currentControls
    )

    val validationResult = remember(layoutName, currentControls) {
        LayoutValidator.validate(validationLayout)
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

        EditorToolbar(
            layoutName = layoutName,
            expanded = showTopToolbar,
            saveEnabled = validationResult.isValid,
            validationErrors = validationResult.errors,
            onBack = onBack,
            onRename = {
                editedName = layoutName
                showRenameDialog = true
            },
            onAddControl = {
                showAddControlDialog = true
            },
            onSave = {
                layoutViewModel.saveLayout(
                    existingLayoutId = initialLayout?.id,
                    name = layoutName,
                    controls = editorControls.toList(),
                    onSaved = onBack
                )
            },
            onCollapse = {
                showTopToolbar = false
            },
            onExpand = {
                showTopToolbar = true
            }
        )


        // -------------------------------------------------
// Control Properties Panel
// -------------------------------------------------

        if (selectedControl != null) {
            ControlPropertiesPanel(
                selectedControl = selectedControl,
                expanded = isPropertiesPanelExpanded,
                onRight = propertiesPanelOnRight,
                onUpdateControl = { updatedControl ->
                    updateSelectedControl(updatedControl)
                },
                onDeleteControl = {
                    editorControls.removeAll {
                        it.definition.id == selectedControl.definition.id
                    }
                    selectedControlId = null
                },
                onToggleExpanded = {
                    isPropertiesPanelExpanded = !isPropertiesPanelExpanded
                },
                onSwitchSide = {
                    propertiesPanelOnRight = !propertiesPanelOnRight
                }
            )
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