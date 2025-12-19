package com.mkm.myphonelistpro.ui.components
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mkm.myphonelistpro.R
import com.mkm.myphonelistpro.data.Contact

@Composable
fun ContactRow(
    contact: Contact,
    isExpanded: Boolean,
    onExpandToggle: (Int) -> Unit,
    onFavoriteClick: (Contact) -> Unit,
    onDeleteClick: (Contact) -> Unit,
    onEditClick: (Contact) -> Unit,
    onCallClick: (Contact) -> Unit,
    onMessageClick: (Contact) -> Unit,
    onWhatsAppClick: (Contact) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onExpandToggle(contact.id) },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = contact.name, fontWeight = FontWeight.Bold)
                    Text(text = contact.number, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { onFavoriteClick(contact) }) {
                    val iconRes =
                        if (contact.isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = "Favorite"
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    if (contact.email.isNotEmpty())
                        Text("Email: ${contact.email}")
                    if (contact.tags.isNotEmpty())
                        Text("Tags: ${contact.tags}")

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { onEditClick(contact) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit),
                                contentDescription = "Edit"
                            )
                        }

                        IconButton(onClick = { onDeleteClick(contact) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_delete),
                                contentDescription = "Delete"
                            )
                        }

                        IconButton(onClick = { onCallClick(contact) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_call),
                                contentDescription = "Call"
                            )
                        }

                        IconButton(onClick = { onMessageClick(contact) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_message),
                                contentDescription = "Message"
                            )
                        }

                        IconButton(onClick = { onWhatsAppClick(contact) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = "WhatsApp"
                            )
                        }
                    }

                }
            }
        }
    }
}

@Composable
fun ActionButton(icon: Int, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            tonalElevation = 2.dp,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = label,
                modifier = Modifier.padding(6.dp)
            )
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
