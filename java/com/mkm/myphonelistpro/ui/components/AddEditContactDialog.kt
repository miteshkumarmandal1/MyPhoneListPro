package com.mkm.myphonelistpro.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.mkm.myphonelistpro.data.Contact

@Composable
fun AddEditContactDialog(
    existing: Contact? = null,
    onDismiss: () -> Unit,
    onSave: (Contact) -> Unit
) {
    var name by remember { mutableStateOf(TextFieldValue(existing?.name ?: "")) }
    var number by remember { mutableStateOf(TextFieldValue(existing?.number ?: "")) }
    var email by remember { mutableStateOf(TextFieldValue(existing?.email ?: "")) }
    var tags by remember { mutableStateOf(TextFieldValue(existing?.tags ?: "")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Contact" else "Edit Contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.text.isNotBlank() && number.text.isNotBlank()) {
                    val updated = Contact(
                        id = existing?.id ?: 0,
                        name = name.text.trim(),
                        number = number.text.trim(),
                        email = email.text.trim(),
                        tags = tags.text.trim(),
                        isFavorite = existing?.isFavorite ?: false
                    )
                    onSave(updated)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
