package com.richie.skip15

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/** Handles taps on the -15 / +15 buttons in the notification. */
class SkipReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val delta = intent.getLongExtra(EXTRA_DELTA_MS, 0L)
        if (delta == 0L) return
        MediaSkipper.skip(context, delta)?.let { problem ->
            Toast.makeText(context, problem, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_DELTA_MS = "delta_ms"
    }
}
