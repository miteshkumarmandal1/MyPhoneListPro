package com.mkm.myphonelistpro.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

fun makePhoneCall(context: Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = "tel:$number".toUri()
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
    }
}

fun sendSms(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_VIEW)
    intent.data = "sms:$number".toUri()
    context.startActivity(intent)
}

fun openWhatsApp(context: Context, number: String) {
    val formattedNumber = if (number.startsWith("+")) number else "+91$number"
    val uri = "https://wa.me/${formattedNumber.replace(" ", "")}".toUri()
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
    }
}
