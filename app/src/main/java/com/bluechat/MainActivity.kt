package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var deviceList: LinearLayout
    private lateinit var scanner: BluetoothScanner

    private val connectionManager by lazy {
        BluetoothConnection(this)
    }

    private val pairingManager by lazy {
        BluetoothPairingManager(this)
    }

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
            text = "Bluetooth Ready"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
            setPadding(0, 25, 0, 25)
        }

        val serverButton = Button(this).apply {
            text = "MENUNGGU KONEKSI"
            setOnClickListener {
                startServer()
            }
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
        layout.addView(serverButton)
        layout.addView(scanButton)
        layout.addView(deviceTitle)
        layout.addView(deviceList)

        setContentView(layout)
    }

    private fun checkBluetoothPermission() {

        if (BluetoothPermissionManager.hasPermissions(this)) {
            status.text = "Bluetooth siap digunakan"
        } else {
            BluetoothPermissionManager.requestPermissions(this)
        }
    }

    // MODE SERVER
    private fun startServer() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            val manager = BlueBluetoothManager(this)

            if (!manager.isBluetoothEnabled()) {
                status.text = "Aktifkan Bluetooth dahulu"
                return
            }

            status.text = "Menunggu koneksi dari HP lain..."

            connectionManager.startServer(

                onConnected = { socket ->
                    runOnUiThread {
                        ChatSession.setConnection(socket)
                        status.text = "Berhasil terhubung!"
                        openChat()
                    }
                },

                onError = { error ->
                    runOnUiThread {
                        status.text =
                            "Server error: ${error.message}"
                    }
                }
            )

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth diperlukan"
        }
    }

    // SCAN BLUETOOTH
    private fun startBluetoothScan() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            val manager = BlueBluetoothManager(this)

            if (!manager.isBluetoothEnabled()) {
                status.text = "Aktifkan Bluetooth dahulu"
                return
            }

            if (::scanner.isInitialized) {
                scanner.stopScan()
            }

            deviceList.removeAllViews()

            scanner = BluetoothScanner(this) { device ->
                runOnUiThread {
                    addDevice(device)
                }
            }

            status.text = "Mencari perangkat..."
            scanner.startScan()

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth ditolak"
        }
    }

    // MENAMPILKAN PERANGKAT
    private fun addDevice(device: BluetoothDevice) {

        val name = try {
            device.name ?: "Unknown Device"
        } catch (e: SecurityException) {
            "Bluetooth Device"
        }

        val item = Button(this).apply {
            text = "📱 $name\nHubungkan"

            setOnClickListener {
                connectToDevice(device)
            }
        }

        deviceList.addView(item)
    }

    // MODE CLIENT + PAIRING OTOMATIS
    private fun connectToDevice(device: BluetoothDevice) {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            if (::scanner.isInitialized) {
                scanner.stopScan()
            }

            if (device.bondState != BluetoothDevice.BOND_BONDED) {

                status.text = "Memulai proses pairing..."

                pairingManager.startPairing(
                    device,

                    onPaired = {
                        runOnUiThread {
                            status.text =
                                "Pairing berhasil! Menghubungkan..."

                            connectToDevice(device)
                        }
                    },

                    onFailed = { error ->
                        runOnUiThread {
                            status.text = error
                        }
                    }
                )

                return
            }

            status.text = "Menghubungkan ke perangkat..."

            connectionManager.connect(
                device,

                onConnected = { socket ->
                    runOnUiThread {
                        ChatSession.setConnection(socket)
                        status.text = "Terhubung!"
                        openChat()
                    }
                },

                onError = { error ->
                    runOnUiThread {
                        status.text =
                            "Koneksi gagal: ${error.message}"
                    }
                }
            )

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth ditolak"
        }
    }

    private fun openChat() {
        startActivity(
            Intent(this, ChatActivity::class.java)
        )
    }

    override fun onDestroy() {

        if (::scanner.isInitialized) {
            scanner.stopScan()
        }

        pairingManager.stop()

        super.onDestroy()
    }
}
