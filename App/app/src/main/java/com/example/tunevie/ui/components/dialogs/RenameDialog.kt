package com.example.tunevie.ui.components.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun RenameDialog(
    title: String,
    label: String,
    initialValue: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit)
{
    var name by remember {
        mutableStateOf(initialValue)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text =
            {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(label) }
                )
            },

        confirmButton = { TextButton(onClick = { onConfirm(name) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}