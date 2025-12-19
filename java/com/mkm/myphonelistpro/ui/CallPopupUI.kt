package com.mkm.myphonelistpro.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mkm.myphonelistpro.R

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CallPopupUI(
    name: String,
    number: String,
    direction: String,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { -100 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -100 }) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .background(
                    Color(0xFF101010).copy(alpha = 0.85f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ... your icon + texts as before ...
                val iconRes = if (direction == "Incoming")
                    R.drawable.ic_call_incoming
                else
                    R.drawable.ic_call_outgoing

                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (direction == "Incoming")
                        Color(0xFF4CAF50)
                    else
                        Color(0xFFFF9800)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = number,
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )
                    Text(
                        text = direction,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close popup",
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDismiss() }
                )
            }
        }
    }
}

