package com.mkm.myphonelistpro.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mkm.myphonelistpro.data.Status

@Composable
fun StatusItem(
    status: Status,
    onEdit: (Status) -> Unit,
    onDelete: (Status) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left side → Status info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = status.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = status.message,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Group: ${status.group}",
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Right side → Action buttons
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onEdit(status) }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Status"
                    )
                }
                IconButton(onClick = { onDelete(status) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Status"
                    )
                }
            }
        }
    }
}
