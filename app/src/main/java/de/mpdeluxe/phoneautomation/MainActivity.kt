package de.mpdeluxe.phoneautomation

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var settings: Settings
    private lateinit var enabledSwitch: Switch
    private lateinit var deviceList: ListView
    private lateinit var statusView: TextView
    private var devices: List<BluetoothDevice> = emptyList()

    private val statusListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == Settings.KEY_STATUS) statusView.text = settings.status
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        settings = Settings(this)
        enabledSwitch = findViewById(R.id.enabled)
        deviceList = findViewById(R.id.devices)
        statusView = findViewById(R.id.status)
        deviceList.emptyView = findViewById(R.id.empty)

        enabledSwitch.setOnClickListener { onEnabledClicked() }
        deviceList.setOnItemClickListener { _, _, position, _ ->
            settings.deviceAddress = devices[position].address
        }
        findViewById<Button>(R.id.connect).setOnClickListener {
            BluetoothConnector(this).connect()
        }
        findViewById<Button>(R.id.permission).setOnClickListener { openAppSettings() }

        if (!BluetoothConnector.hasPermission(this)) {
            requestPermissions(
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.POST_NOTIFICATIONS),
                0,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        settings.prefs.registerOnSharedPreferenceChangeListener(statusListener)
        refresh()
        ChargeMonitorService.sync(this)
    }

    override fun onPause() {
        settings.prefs.unregisterOnSharedPreferenceChangeListener(statusListener)
        super.onPause()
    }

    private fun refresh() {
        findViewById<View>(R.id.permission).visibility =
            if (BluetoothConnector.hasPermission(this)) View.GONE else View.VISIBLE
        enabledSwitch.isChecked = settings.enabled
        statusView.text = settings.status

        devices = pairedDevices()
        deviceList.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            devices.map(BluetoothConnector::displayName),
        )
        val selected = devices.indexOfFirst { it.address == settings.deviceAddress }
        if (selected >= 0) deviceList.setItemChecked(selected, true)
    }

    @SuppressLint("MissingPermission")
    private fun pairedDevices(): List<BluetoothDevice> {
        if (!BluetoothConnector.hasPermission(this)) return emptyList()
        val adapter = getSystemService(BluetoothManager::class.java)?.adapter
        return adapter?.bondedDevices.orEmpty()
            .sortedBy { BluetoothConnector.displayName(it).lowercase() }
    }

    private fun onEnabledClicked() {
        if (enabledSwitch.isChecked && settings.deviceAddress == null) {
            enabledSwitch.isChecked = false
            Toast.makeText(this, R.string.select_device_first, Toast.LENGTH_LONG).show()
            return
        }
        settings.enabled = enabledSwitch.isChecked
        ChargeMonitorService.sync(this)
    }

    private fun openAppSettings() {
        startActivity(
            Intent(ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
        )
    }
}
