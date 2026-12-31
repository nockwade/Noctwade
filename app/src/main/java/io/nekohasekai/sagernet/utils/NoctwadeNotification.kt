package io.nekohasekai.sagernet.utils

import android.content.Context
import androidx.core.app.NotificationCompat
import io.nekohasekai.sagernet.R

/** Use one status mask; System UI supplies the app badge from the package icon. */
internal fun noctwadeNotification(context: Context, channel: String): NotificationCompat.Builder =
    NotificationCompat.Builder(context, channel)
        .setSmallIcon(R.drawable.nw_lake_status)
