package com.omnipad.ui.screens.editor.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxScope

@Composable
fun BoxScope.EditorToolbar(
    layoutName: String,
    expanded: Boolean,
    saveEnabled: Boolean,
    validationErrors: List<String>,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onAddControl: () -> Unit,
    onSave: () -> Unit,
    onCollapse: () -> Unit,
    onExpand: () -> Unit
) {
    if (expanded) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            tonalElevation = 6.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 4.dp,
                        vertical = 4.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onBack) {
                        Text("←")
                    }

                    TextButton(onClick = onRename) {
                        Text(
                            text = "$layoutName ✎",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(onClick = onAddControl) {
                        Text("+ Add Control")
                    }

                    Button(
                        onClick = onSave,
                        enabled = saveEnabled
                    ) {
                        Text("Save")
                    }

                    TextButton(onClick = onCollapse) {
                        Text("⌃")
                    }
                }

                if (validationErrors.isNotEmpty()) {
                    Text(
                        text = validationErrors.joinToString("\n"),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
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
                onClick = onExpand,
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 0.dp
                )
            ) {
                Text("⌄")
            }
        }
    }
}