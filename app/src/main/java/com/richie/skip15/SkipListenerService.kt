package com.richie.skip15

import android.content.ComponentName
import android.service.notification.NotificationListenerService

/**
 * Android keeps this running once notification access is granted.
 * We use it only to be allowed to read media sessions, and to keep the skip notification up.
 */
class SkipListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        SkipNotification.show(this)
    }

    override fun onListenerDisconnected() {
        // Ask Android to reconnect us if it ever drops the service.
        requestRebind(ComponentName(this, SkipListenerService::class.java))
    }
}
