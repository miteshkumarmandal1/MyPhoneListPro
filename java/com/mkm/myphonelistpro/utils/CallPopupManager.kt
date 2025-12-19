package com.mkm.myphonelistpro.utils

import android.content.Context
import android.content.Intent
import com.mkm.myphonelistpro.CallOverlayActivity

object CallPopupManager {

    fun showPopup(context: Context, number: String, direction: String, name: String? = null) {
        val intent = Intent(context, CallOverlayActivity::class.java).apply {
            putExtra("name", name ?: "Unknown")
            putExtra("number", number)
            putExtra("direction", direction)

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        }

        context.startActivity(intent)
    }
}
