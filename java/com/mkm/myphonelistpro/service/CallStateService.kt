package com.mkm.myphonelistpro.service
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log

class CallStateService : Service() {

    companion object {
        const val ACTION_CALL_ENDED = "com.mkm.myphonelistpro.CALL_ENDED"
    }

    private lateinit var telephonyManager: TelephonyManager

    // Track last state to detect real end of call
    private var lastState: Int = TelephonyManager.CALL_STATE_IDLE

    private val callStateListener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            super.onCallStateChanged(state, phoneNumber)

            Log.d("CallStateService", "onCallStateChanged: state=$state, number=$phoneNumber")

            when (state) {
                TelephonyManager.CALL_STATE_RINGING -> {
                    // phone is ringing
                }
                TelephonyManager.CALL_STATE_OFFHOOK -> {
                    // active call (outgoing or answered incoming)
                }
                TelephonyManager.CALL_STATE_IDLE -> {
                    // 👉 transitioned to idle from ringing/offhook → call ended
                    if (lastState == TelephonyManager.CALL_STATE_OFFHOOK ||
                        lastState == TelephonyManager.CALL_STATE_RINGING
                    ) {
                        Log.d("CallStateService", "Call ended, sending broadcast")
                        sendBroadcast(Intent(ACTION_CALL_ENDED))
                        stopSelf()
                    }
                }
            }

            lastState = state
        }
    }

    override fun onCreate() {
        super.onCreate()
        telephonyManager = getSystemService(TELEPHONY_SERVICE) as TelephonyManager

        telephonyManager.listen(
            callStateListener,
            PhoneStateListener.LISTEN_CALL_STATE
        )
    }

    override fun onDestroy() {
        telephonyManager.listen(callStateListener, PhoneStateListener.LISTEN_NONE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
