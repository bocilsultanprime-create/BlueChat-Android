package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.bluetooth.BluetoothDevice

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var deviceList: LinearLayout
    private lateinit var scanner: BluetoothScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        checkBluetoothPermission()
    }

    private fun createInterface() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(25, 35, 25, 25)
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        val title = TextView(this).apply {
            text = "BlueChat"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        status = TextView(this).apply {
            text = "Bluetooth belum diperiksa"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 25)
        }

        val scanButton = Button(this).apply {
            text = "SCAN BLUETOOTH"

            setOnClickListener {
                startBluetoothScan()
            }
        }

        val deviceTitle = TextView(this).apply {
            text = "Perangkat ditemukan:"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 15)
        }

        deviceList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(scanButton)
        layout.addView(deviceTitle)
        layout.addView(deviceList)

        setContentView(layout)
    }

    private fun checkBluetoothPermission() {

        if (BluetoothPermissionManager.hasPermissions(this)) {
            status.text = "Bluetooth siap digunakan"
            status.setTextColor(Color.GREEN)
        } else {
            BluetoothPermissionManager.requestPermissions(this)
        }
    }

    private fun startBluetoothScan() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        val manager = BlueBluetoothManager(this)

        if (!manager.isBluetoothAvailable()) {
            status.text = "Bluetooth tidak tersedia"
            return
        }

        if (!manager.isBluetoothEnabled()) {
            status.text = "Aktifkan Bluetooth terlebih dahulu"
            return
        }

        try {
            scanner = BluetoothScanner(this) { device ->
                addDevice(device)
            }

            deviceList.removeAllViews()

            status.text = "Sedang mencari perangkat..."

            scanner.startScan()

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth diperlukan"
        }
    }

    private fun addDevice(device: BluetoothDevice) {

        val deviceName = try {
            device.name ?: "Perangkat tidak dikenal"
        } catch (e: SecurityException) {
            "Perangkat Bluetooth"
        }

        val item = TextView(this).apply {
            text = "📱 $deviceName"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(15, 20, 15, 20)
            setBackgroundColor(Color.rgb(30, 45, 65))
        }

        deviceList.addView(
            item,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    override fun onDestroy() {
        if (::scanner.isInitialized) {
            scanner.stopScan()
        }

        super.onDestroy()
    }
}
