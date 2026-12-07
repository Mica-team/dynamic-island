package com.mica.island.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.mica.island.state.IslandRepository

class IslandNotificationService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return

        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val isMedia = extras.containsKey(Notification.EXTRA_MEDIA_SESSION)

        IslandRepository.updateNotification(
            pkg = sbn.packageName,
            title = title,
            subtitle = text,
            isMedia = isMedia
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (IslandRepository.state.value.packageName == sbn.packageName) {
            IslandRepository.clearAlert()
        }
    }
}
