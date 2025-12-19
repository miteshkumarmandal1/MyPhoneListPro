package com.mkm.myphonelistpro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.mkm.myphonelistpro.data.Contact

@Composable
fun ContactDialog(
    contact: Contact? = null,
    onDismiss: () -> Unit,
    onSave: (Contact) -> Unit
) {
    var name by remember { mutableStateOf(TextFieldValue(contact?.name ?: "")) }
    var number by remember { mutableStateOf(TextFieldValue(contact?.number ?: "")) }
    var email by remember { mutableStateOf(TextFieldValue(contact?.email ?: "")) }
    var tags by remember { mutableStateOf(TextFieldValue(contact?.tags ?: "")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (name.text.isBlank() || number.text.isBlank()) return@Button
                    val updatedContact = contact?.copy(
                        name = name.text.trim(),
                        number = number.text.trim(),
                        email = email.text.trim(),
                        tags = tags.text.trim()
                    ) ?: Contact(
                        name = name.text.trim(),
                        number = number.text.trim(),
                        email = email.text.trim(),
                        tags = tags.text.trim(),
                        isFavorite = false
                    )
                    onSave(updatedContact)
                    onDismiss()
                }
            ) {
                Text(text = if (contact == null) "Add" else "Update")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Text(text = if (contact == null) "Add New Contact" else "Edit Contact")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (optional)") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
            }
        }
    )
}
