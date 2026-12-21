package com.richie.skip15

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** One simple setup screen: grant the two permissions, then test the buttons. */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        status = TextView(this).apply { textSize = 18f }
        layout.addView(status)

        layout.addView(button("1. Allow notifications") { requestNotificationPermission() })
        layout.addView(button("2. Give notification access") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })

        val testRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        testRow.addView(button("-15s") { test(-SkipNotification.SKIP_MS) })
        testRow.addView(button("+15s") { test(SkipNotification.SKIP_MS) })
        layout.addView(testRow)

        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        val notifOk = hasNotificationPermission()
        val accessOk = hasListenerAccess()
        status.text = buildString {
            appendLine(if (notifOk) "✓ Notifications allowed" else "✗ Notifications not allowed yet")
            appendLine(if (accessOk) "✓ Notification access granted" else "✗ Notification access not granted yet")
            appendLine()
            if (notifOk && accessOk) {
                append("All set. Play something in Spotify and use the Skip 15 notification on your lock screen.")
            } else {
                append("Do steps 1 and 2 below.")
            }
        }
        if (notifOk && accessOk) SkipNotification.show(this)
    }

    private fun test(delta: Long) {
        val problem = MediaSkipper.skip(this, delta)
        Toast.makeText(this, problem ?: "Skipped", Toast.LENGTH_SHORT).show()
    }

    private fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        } else {
            Toast.makeText(this, "Already allowed on this Android version", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hasListenerAccess(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        return enabled.contains(packageName)
    }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { onClick() }
    }
}
