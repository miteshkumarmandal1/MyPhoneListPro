package com.mkm.myphonelistpro.service

import android.content.Intent
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import com.mkm.myphonelistpro.MyApp
import com.mkm.myphonelistpro.utils.CallPopupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyCallScreeningService : CallScreeningService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart ?: return

        val isIncoming = callDetails.callDirection == Call.Details.DIRECTION_INCOMING
        val direction = if (isIncoming) "Incoming" else "Outgoing"

        Log.d("CallScreeningService", "Detected $direction call: $number")

        // Let the call continue as normal ASAP
        respondToCall(callDetails, CallResponse.Builder().build())

        // Now do lookup in background
        scope.launch {
            val app = application as MyApp
            val repo = app.repository

            // Normalize number if needed
            val matchedContact = repo.getContactByNumber(number)
            val displayName = matchedContact?.name ?: "Unknown"

            // ✅ Add 1-second delay before showing popup
            delay(1000)

            // Start overlay Activity on main thread (UI-safe)
            withContext(Dispatchers.Main) {
                CallPopupManager.showPopup(
                    context = this@MyCallScreeningService,
                    number = number,
                    direction = direction,
                    name = displayName
                )
            }
        }

    }



    private fun allowCall(callDetails: Call.Details) {
        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSilenceCall(false)
            .build()

        respondToCall(callDetails, response)
    }

    private fun checkIfSpam(number: String): Boolean {
        // Fake example — replace with real logic
        return number.startsWith("+666") || number.endsWith("0000")
    }

    private fun blockSpamCall(callDetails: Call.Details) {
        val response = CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSilenceCall(true)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()

        respondToCall(callDetails, response)
    }
}
