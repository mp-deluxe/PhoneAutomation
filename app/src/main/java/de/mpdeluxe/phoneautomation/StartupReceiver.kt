package de.mpdeluxe.phoneautomation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Startet die Überwachung nach einem Neustart oder App-Update wieder. */
class StartupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED ->
                ChargeMonitorService.sync(context)
        }
    }
}
