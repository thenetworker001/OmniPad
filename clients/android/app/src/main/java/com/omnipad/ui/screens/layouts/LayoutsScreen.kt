package com.omnipad.ui.screens.layouts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omnipad.data.model.ControllerLayout
import com.omnipad.ui.components.PageHeader
import com.omnipad.ui.theme.*
import com.omnipad.ui.viewmodel.LayoutViewModel

@Composable
fun LayoutsScreen(
    layoutViewModel: LayoutViewModel,
    onOpenLayout: (String) -> Unit,
    onCreateLayout: () -> Unit,
    onEditLayout: (String) -> Unit
) {
    val layoutsFromViewModel by
    layoutViewModel.layouts.collectAsStateWithLifecycle()

    val activeLayoutId by
    layoutViewModel.activeLayoutId.collectAsStateWithLifecycle()

    val layouts = layoutsFromViewModel.sortedWith(
        compareBy<ControllerLayout> {
            when {
                it.id == activeLayoutId -> 0
                it.isBuiltIn -> 2
                else -> 1
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        // -------------------------------------------------
        // Page Header
        // -------------------------------------------------

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (maxWidth >= 500.dp) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PageHeader(
                        title = "LAYOUTS"
                    )

                    CreateLayoutButton(
                        onClick = onCreateLayout
                    )
                }

            } else {

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PageHeader(
                        title = "LAYOUTS"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CreateLayoutButton(
                        onClick = onCreateLayout,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // -------------------------------------------------
        // Layout Collection
        // -------------------------------------------------

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 240.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = layouts,
                key = { it.id }
            ) { layout ->

                LayoutCard(
                    layout = layout,
                    isActive = activeLayoutId == layout.id,

                    onActivate = {
                        layoutViewModel.activateLayout(layout.id)
                    },

                    onDuplicate = {
                        layoutViewModel.duplicateLayout(layout)
                    },

                    onDelete = {
                        layoutViewModel.deleteLayout(layout.id)
                    },

                    onOpen = {
                        onOpenLayout(layout.id)
                    },

                    onRename = { newName ->
                        layoutViewModel.renameLayout(layout.id, newName)
                    },

                    onEdit = {
                        onEditLayout(layout.id)
                    }
                )
            }
        }
    }
}


// -----------------------------------------------------
// Create Layout Button
// -----------------------------------------------------

@Composable
private fun CreateLayoutButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("+ Create Layout")
    }
}


// -----------------------------------------------------
// Layout Card
// -----------------------------------------------------

@Composable
private fun LayoutCard(
    layout: ControllerLayout,
    isActive: Boolean,
    onActivate: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onRename: (String) -> Unit,
    onEdit: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    var newLayoutName by remember(layout.id) {
        mutableStateOf(layout.name)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        border = if (isActive) {
            BorderStroke(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.35f
                )
            )
        },

        colors = CardDefaults.cardColors(
            containerColor = OmniSurface
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // ---------------------------------------------
            // Card Header
            // ---------------------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    // Active indicator

                    if (isActive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        CircleShape
                                    )
                            )

                            Text(
                                text = "ACTIVE LAYOUT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Layout name

                    Text(
                        text = layout.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = OmniTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Layout type

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.65f
                        )
                    ) {
                        Text(
                            text = if (layout.isBuiltIn) {
                                "DEFAULT"
                            } else {
                                "CUSTOM"
                            },
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = OmniTextSecondary
                        )
                    }
                }

                // -----------------------------------------
                // Overflow Menu
                // -----------------------------------------

                Box {
                    IconButton(
                        onClick = {
                            menuExpanded = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Layout options",
                            tint = OmniTextSecondary
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        containerColor = OmniSurface,
                        tonalElevation = 0.dp,
                        shadowElevation = 8.dp
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Set as Active",
                                    color = OmniTextPrimary
                                )
                            },
                            enabled = !isActive,
                            onClick = {
                                menuExpanded = false
                                onActivate()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Duplicate",
                                    color = OmniTextPrimary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Rename",
                                    color = OmniTextPrimary
                                )
                            },
                            enabled = !layout.isBuiltIn,
                            onClick = {
                                menuExpanded = false
                                newLayoutName = layout.name
                                showRenameDialog = true
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            enabled = !layout.isBuiltIn,
                            onClick = {
                                menuExpanded = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.35f
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ---------------------------------------------
            // Card Actions
            // ---------------------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = onEdit,
                    enabled = !layout.isBuiltIn,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = onOpen,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = "Open Layout",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }


    // -------------------------------------------------
    // Delete Confirmation
    // -------------------------------------------------

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            shape = RoundedCornerShape(20.dp),
            containerColor = OmniSurface,
            tonalElevation = 0.dp,

            titleContentColor = OmniTextPrimary,
            textContentColor = OmniTextSecondary,

            title = {
                Text("Delete Layout?")
            },

            text = {
                Text(
                    "Are you sure you want to delete \"${layout.name}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }


    // -------------------------------------------------
    // Rename Dialog
    // -------------------------------------------------

    if (showRenameDialog) {

        AlertDialog(
            onDismissRequest = {
                showRenameDialog = false
            },

            shape = RoundedCornerShape(20.dp),
            containerColor = OmniSurface,
            tonalElevation = 0.dp,

            titleContentColor = OmniTextPrimary,
            textContentColor = OmniTextSecondary,

            title = {
                Text("Rename Layout")
            },

            text = {
                OutlinedTextField(
                    value = newLayoutName,
                    onValueChange = {
                        newLayoutName = it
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
                        onRename(newLayoutName.trim())
                        showRenameDialog = false
                    },
                    enabled = newLayoutName.isNotBlank() &&
                            newLayoutName.trim() != layout.name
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