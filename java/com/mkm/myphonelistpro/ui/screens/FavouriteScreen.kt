package com.mkm.myphonelistpro.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.mkm.myphonelistpro.data.Contact
import com.mkm.myphonelistpro.ui.components.ContactDialog
import com.mkm.myphonelistpro.ui.components.ContactRow
import com.mkm.myphonelistpro.ui.viewmodel.ContactViewModel
import com.mkm.myphonelistpro.ui.viewmodel.DialogAction
import com.mkm.myphonelistpro.utils.makePhoneCall
import com.mkm.myphonelistpro.utils.openWhatsApp
import com.mkm.myphonelistpro.utils.sendSms

@Composable
fun FavouriteScreen(viewModel: ContactViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var imported by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<Contact?>(null) }
    // Filter favourite contacts only
    val favouriteContacts = uiState.contacts.filter { it.isFavorite }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = favouriteContacts,
                    key = { it.id }
                ) { contact ->
                    ContactRow(
                        contact = contact,
                        isExpanded = uiState.expandedContactId == contact.id,
                        onExpandToggle = viewModel::toggleExpand,
                        onFavoriteClick = viewModel::requestFavoriteChange,
                        onDeleteClick = viewModel::requestDelete,
                        onEditClick = {
                            editingContact = it
                            showDialog = true
                        }, // optional if dialog used elsewhere
                        onCallClick = { makePhoneCall(context, contact.number) },
                        onMessageClick = { sendSms(context, contact.number) },
                        onWhatsAppClick = { openWhatsApp(context, contact.number) }
                    )
                }
            }
        }
    }


    // ✨ Show Add/Edit Dialog
    if (showDialog) {
        ContactDialog(
            contact = editingContact,
            onDismiss = { showDialog = false },
            onSave = { newOrUpdated ->
                if (editingContact == null || imported) {
                    viewModel.insertContact(newOrUpdated)
                    imported = false;
                } else viewModel.updateContact(newOrUpdated)
            }
        )
    }

    // 🗑️ Show confirmation dialog for delete/favorite toggle
    if (uiState.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDialog,
            confirmButton = {
                Button(onClick = viewModel::confirmAction) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::dismissDialog) {
                    Text("Cancel")
                }
            },
            title = { Text("Are you sure?") },
            text = {
                Text(
                    when (uiState.dialogAction) {
                        DialogAction.DELETE -> "Delete this contact?"
                        DialogAction.FAVORITE -> "Mark as favorite?"
                        DialogAction.UNFAVORITE -> "Remove from favorites?"
                        else -> ""
                    }
                )
            }
        )
    }
}
