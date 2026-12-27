package de.mpdeluxe.phoneautomation

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

/**
 * Wartet im Hintergrund auf kabelloses Laden. Ein dauerhafter Dienst ist nötig, weil
 * Android Lademeldungen nicht an Apps zustellt, die gerade nicht laufen.
 */
class ChargeMonitorService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val trigger = WirelessChargeTrigger()
    private val connectTask = Runnable { connector.connect() }
    private lateinit var connector: BluetoothConnector
    private lateinit var settings: Settings
    private lateinit var wakeLock: PowerManager.WakeLock

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            when (trigger.update(plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS)) {
                WirelessChargeTrigger.Event.STARTED -> scheduleConnection()
                WirelessChargeTrigger.Event.STOPPED -> cancelConnection()
                null -> Unit
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        settings = Settings(this)
        connector = BluetoothConnector(this)
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PhoneAutomation:connect")
            .apply { setReferenceCounted(false) }
        startForeground(
            NOTIFICATION_ID,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE,
        )
        registerReceiver(
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            Context.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        unregisterReceiver(batteryReceiver)
        handler.removeCallbacks(connectTask)
        if (wakeLock.isHeld) wakeLock.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun scheduleConnection() {
        // Hält das Handy wach, bis Wartezeit und Verbindungsaufbau vorbei sind.
        wakeLock.acquire(DELAY_MS + (BluetoothConnector.CONNECT_TIMEOUT_SECONDS + 5) * 1_000L)
        settings.reportStatus(getString(R.string.status_waiting))
        handler.postDelayed(connectTask, DELAY_MS)
    }

    private fun cancelConnection() {
        if (!handler.hasCallbacks(connectTask)) return
        handler.removeCallbacks(connectTask)
        settings.reportStatus(getString(R.string.status_cancelled))
        if (wakeLock.isHeld) wakeLock.release()
    }

    private fun buildNotification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_MIN),
        )
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "monitor"
        private const val NOTIFICATION_ID = 1
        private const val DELAY_MS = 5_000L

        /** Startet oder beendet den Dienst passend zu den Einstellungen. */
        fun sync(context: Context) {
            val intent = Intent(context, ChargeMonitorService::class.java)
            if (Settings(context).enabled && BluetoothConnector.hasPermission(context)) {
                context.startForegroundService(intent)
            } else {
                context.stopService(intent)
            }
        }
    }
}
