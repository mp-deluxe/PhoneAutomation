package de.mpdeluxe.phoneautomation

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.lang.reflect.InvocationTargetException

/**
 * Verbindet ein bereits gekoppeltes Gerät über das Medienprofil (A2DP).
 *
 * Android hat dafür keine öffentliche Funktion. `BluetoothA2dp.connect` ist versteckt,
 * für normale Apps mit BLUETOOTH_CONNECT aber per Reflection aufrufbar. Das
 * Telefonieprofil (HFP) verbindet Android einige Sekunden später von selbst.
 */
@SuppressLint("MissingPermission") // wird in connect() geprüft
class BluetoothConnector(context: Context) {

    private val context = context.applicationContext
    private val settings = Settings(this.context)
    private val handler = Handler(Looper.getMainLooper())

    fun connect() {
        if (!hasPermission(context)) return report(R.string.status_no_permission)
        val address = settings.deviceAddress ?: return report(R.string.status_no_device)
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
        if (adapter == null || !adapter.isEnabled) return report(R.string.status_bluetooth_off)

        val device = adapter.getRemoteDevice(address)
        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                requestConnection(adapter, proxy as BluetoothA2dp, device)
            }

            override fun onServiceDisconnected(profile: Int) = Unit
        }
        if (!adapter.getProfileProxy(context, listener, BluetoothProfile.A2DP)) {
            report(R.string.status_error, "A2DP")
        }
    }

    private fun requestConnection(adapter: BluetoothAdapter, a2dp: BluetoothA2dp, device: BluetoothDevice) {
        val name = displayName(device)
        fun finish(message: Int, argument: String = name) {
            report(message, argument)
            adapter.closeProfileProxy(BluetoothProfile.A2DP, a2dp)
        }

        if (a2dp.getConnectionState(device) == BluetoothProfile.STATE_CONNECTED) {
            return finish(R.string.status_already_connected)
        }

        val accepted = try {
            BluetoothA2dp::class.java
                .getMethod("connect", BluetoothDevice::class.java)
                .invoke(a2dp, device) as Boolean
        } catch (e: ReflectiveOperationException) {
            val cause = (e as? InvocationTargetException)?.targetException ?: e
            Log.e(TAG, "BluetoothA2dp.connect fehlgeschlagen", cause)
            return finish(R.string.status_error, cause.toString())
        }
        if (!accepted) return finish(R.string.status_rejected)

        report(R.string.status_connecting, name)
        var checksLeft = CONNECT_TIMEOUT_SECONDS
        val check = object : Runnable {
            override fun run() {
                when {
                    a2dp.getConnectionState(device) == BluetoothProfile.STATE_CONNECTED ->
                        finish(R.string.status_connected)
                    --checksLeft <= 0 -> finish(R.string.status_timeout)
                    else -> handler.postDelayed(this, 1_000)
                }
            }
        }
        handler.postDelayed(check, 1_000)
    }

    private fun report(message: Int, vararg arguments: Any) =
        settings.reportStatus(context.getString(message, *arguments))

    companion object {
        private const val TAG = "BluetoothConnector"
        const val CONNECT_TIMEOUT_SECONDS = 15

        fun hasPermission(context: Context) =
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

        fun displayName(device: BluetoothDevice): String =
            device.alias ?: device.name ?: device.address
    }
}
