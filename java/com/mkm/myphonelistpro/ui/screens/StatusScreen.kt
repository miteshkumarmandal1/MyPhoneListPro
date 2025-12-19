package com.mkm.myphonelistpro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mkm.myphonelistpro.data.Status
import com.mkm.myphonelistpro.ui.components.StatusItem
import com.mkm.myphonelistpro.ui.viewmodel.ContactViewModel


@Composable
fun StatusScreen(viewModel: ContactViewModel) {
    val statusUiState by viewModel.statusUiState.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 🔹 1. Status Sharing Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Status Sharing", modifier = Modifier.weight(1f))
            Switch(
                checked = statusUiState.isStatusSharingEnabled,
                onCheckedChange = { viewModel.toggleStatusSharing() }
            )
        }

        Divider()

        // 🔹 2. My Status Dropdown
        Text(
            "My Status",
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium
        )

        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedTextField(
                value = statusUiState.selectedStatusName ?: "Select Status",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Text("▼") // Unicode arrow as dropdown
                    }
                }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                statusUiState.statusList.forEach { status ->
                    DropdownMenuItem(
                        text = { Text(status.name) },
                        onClick = {
                            viewModel.selectStatus(status)
                            expanded = false
                        }
                    )
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        // 🔹 3. Status List + Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("All Statuses", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { viewModel.showAddStatusDialog() }) {
                Text("+")
            }
        }

        LazyColumn(modifier=Modifier.weight(1f).fillMaxHeight()) {
            items(statusUiState.statusList) { status ->
                StatusItem(
                    status = status,
                    onEdit = { viewModel.editStatus(status) },
                    onDelete = { viewModel.deleteStatus(status) }
                )
            }
        }

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        // 🔹 4. Name Popup During Call
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Name Popup During Call", modifier = Modifier.weight(1f))
            Switch(
                checked = statusUiState.isNamePopupEnabled,
                onCheckedChange = { viewModel.togglePopupDuringCall() }
            )
        }

        Divider()

        // 🔹 5. Ring on Urgent
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ring on Urgent", modifier = Modifier.weight(1f))
            Switch(
                checked = statusUiState.isRingOnUrgentEnabled,
                onCheckedChange = { viewModel.toggleRingOnUrgent() }
            )
        }
    }

    // 🔹 Dialog for Adding/Editing Status
    if (statusUiState.showAddEditDialog) {
        AddEditStatusDialog(
            initialStatus = statusUiState.editingStatus,
            onDismiss = { viewModel.dismissAddEditDialog() },
            onSave = { name, msg, group ->
                val newStatus = Status(
                    name = name,
                    message = msg,
                    group = group
                )
                viewModel.insertStatus(newStatus)
                viewModel.dismissAddEditDialog()
            }
        )
    }

}


@Composable
fun AddEditStatusDialog(
    initialStatus: Status? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, message: String, group: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialStatus?.name ?: "") }
    var message by remember { mutableStateOf(initialStatus?.message ?: "") }
    var group by remember { mutableIntStateOf(initialStatus?.group ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialStatus == null) "Add Status" else "Edit Status"
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = group.toString(),
                    onValueChange = { group = it.toInt() },
                    label = { Text("Group (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(name, message, group)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
