package com.mkm.myphonelistpro

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.mkm.myphonelistpro.service.CallStateService
import com.mkm.myphonelistpro.ui.CallPopupUI

class CallOverlayActivity : ComponentActivity() {

    private val callEndedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == CallStateService.ACTION_CALL_ENDED) {
                // Call ended → close overlay
                finish()
                overridePendingTransition(0, 0)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        overridePendingTransition(0, 0)
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra("name") ?: "Unknown"
        val number = intent.getStringExtra("number") ?: "Unknown"
        val direction = intent.getStringExtra("direction") ?: "Incoming"

        // Make overlay not focus main window
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        // Centered popup window
        val params = window.attributes
        params.width = WindowManager.LayoutParams.WRAP_CONTENT
        params.height = WindowManager.LayoutParams.WRAP_CONTENT
        params.gravity = android.view.Gravity.CENTER
        window.attributes = params

        val activity = this@CallOverlayActivity

        val dismiss: () -> Unit = {
            activity.finish()
            activity.overridePendingTransition(0, 0)
        }

        setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // 👇 Double-tap anywhere on the screen to dismiss
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                dismiss()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                CallPopupUI(
                    name = name,
                    number = number,
                    direction = direction,
                    onDismiss = { dismiss() }  // X button still works
                )
            }

            // ❌ Removed auto-dismiss LaunchedEffect
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(
            callEndedReceiver,
            IntentFilter(CallStateService.ACTION_CALL_ENDED),
            Context.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(callEndedReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }
}
