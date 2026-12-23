package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var deviceList: LinearLayout
    private lateinit var usernameText: TextView
    private lateinit var profileImage: ImageView
    private lateinit var scanner: BluetoothScanner

    private val connectionManager by lazy {
        BluetoothConnection(this)
    }

    private val pairingManager by lazy {
        BluetoothPairingManager(this)
    }

    private val bluetoothManager by lazy {
        BlueBluetoothManager(this)
    }

    // COLORS
    private val bgColor = Color.rgb(11, 16, 30)
    private val cardColor = Color.rgb(24, 33, 53)
    private val blue = Color.rgb(0, 170, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        checkBluetoothPermission()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 30)
        }

        // HEADER
        val header = TextView(this).apply {
            text = "BLUECHAT"
            textSize = 29f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Your private offline messenger"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        // CHATS BUTTON
        val chatsButton = createButton("💬  CHATS") {
            startActivity(
                Intent(
                    this@MainActivity,
                    ChatListActivity::class.java
                )
            )
        }

        // PROFILE CARD
        val profileCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(cardColor)
        }

        profileImage = ImageView(this).apply {
            setBackgroundColor(Color.rgb(45, 65, 90))
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipToOutline = true
        }

        val imageParams = LinearLayout.LayoutParams(65, 65)
        profileCard.addView(profileImage, imageParams)

        val profileInfo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 0, 0, 0)
        }

        usernameText = TextView(this).apply {
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val profileLabel = TextView(this).apply {
            text = "BlueChat Profile"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }

        profileInfo.addView(usernameText)
        profileInfo.addView(profileLabel)

        profileCard.addView(
            profileInfo,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        val editProfile = Button(this).apply {
            text = "EDIT"

            setOnClickListener {
                startActivity(
                    Intent(
                        this@MainActivity,
                        ProfileActivity::class.java
                    )
                )
            }
        }

        profileCard.addView(editProfile)

        // CONNECTION STATUS
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(cardColor)
        }

        val statusTitle = TextView(this).apply {
            text = "BLUETOOTH STATUS"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.LTGRAY)
        }

        status = TextView(this).apply {
            text = "Memeriksa Bluetooth..."
            textSize = 16f
            setTextColor(Color.GREEN)
            setPadding(0, 10, 0, 0)
        }

        statusCard.addView(statusTitle)
        statusCard.addView(status)

        // SECTION TITLE
        val connectionTitle = TextView(this).apply {
            text = "CONNECT DEVICE"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 28, 0, 12)
        }

        // SERVER BUTTON
        val serverButton = createButton("MENUNGGU KONEKSI") {
            startServer()
        }

        // SCAN BUTTON
        val scanButton = createButton("SCAN BLUETOOTH") {
            startBluetoothScan()
        }

        // PAIRED DEVICES BUTTON
        val pairedButton = createButton("PERANGKAT TERPASANG") {
            showPairedDevices()
        }

        val deviceTitle = TextView(this).apply {
            text = "PERANGKAT DITEMUKAN"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 12)
        }

        deviceList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // ADD COMPONENTS
        content.addView(header)
        content.addView(subtitle)

        content.addView(
            chatsButton,
            createParams(22)
        )

        content.addView(
            profileCard,
            createParams(18)
        )

        content.addView(
            statusCard,
            createParams(18)
        )

        content.addView(connectionTitle)
        content.addView(serverButton)
        content.addView(scanButton)
        content.addView(pairedButton)
        content.addView(deviceTitle)
        content.addView(deviceList)

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        loadProfile()
    }

    // LAYOUT PARAMETERS
    private fun createParams(top: Int): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
        }
    }

    // BUTTON COMPONENT
    private fun createButton(
        label: String,
        action: () -> Unit
    ): Button {

        return Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)

            setOnClickListener {
                action()
            }
        }
    }

    // LOAD PROFILE
    private fun loadProfile() {

        usernameText.text =
            ProfileManager.getUsername(this)

        val photo = ProfileManager.getPhoto(this)

        if (photo != null) {
            try {
                profileImage.setImageURI(photo)
            } catch (_: Exception) {
                profileImage.setImageDrawable(null)
            }
        } else {
            profileImage.setImageDrawable(null)
        }
    }

    // CHECK BLUETOOTH PERMISSION
    private fun checkBluetoothPermission() {

        if (BluetoothPermissionManager.hasPermissions(this)) {
            status.text = "Bluetooth siap digunakan"
        } else {
            BluetoothPermissionManager.requestPermissions(this)
        }
    }

    // START SERVER
    private fun startServer() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            if (!bluetoothManager.isBluetoothEnabled()) {
                status.text = "Aktifkan Bluetooth dahulu"
                return
            }

            status.text = "Menunggu koneksi dari HP lain..."

            connectionManager.startServer(
                onConnected = { socket ->
                    runOnUiThread {
                        ChatSession.setConnection(
                            socket,
                            this@MainActivity
                        )
                        openChat()
                    }
                },
                onError = { error ->
                    runOnUiThread {
                        status.text = "Server error: ${error.message}"
                    }
                }
            )

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth diperlukan"
        }
    }

    // START BLUETOOTH SCAN
    private fun startBluetoothScan() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            if (!bluetoothManager.isBluetoothEnabled()) {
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

    // SHOW PAIRED DEVICES
    private fun showPairedDevices() {

        if (!BluetoothPermissionManager.hasPermissions(this)) {
            BluetoothPermissionManager.requestPermissions(this)
            return
        }

        try {
            deviceList.removeAllViews()

            val devices = bluetoothManager.getPairedDevices()

            if (devices.isEmpty()) {
                status.text = "Belum ada perangkat terpasang"
                return
            }

            status.text = "Perangkat terpasang:"

            devices.forEach { device ->
                addDevice(device)
            }

        } catch (e: SecurityException) {
            status.text = "Izin Bluetooth ditolak"
        }
    }

    // ADD DEVICE
    private fun addDevice(device: BluetoothDevice) {

        val name = try {
            device.name ?: "Unknown Device"
        } catch (e: SecurityException) {
            "Bluetooth Device"
        }

        val item = createButton("📱 $name - HUBUNGKAN") {
            connectToDevice(device)
        }

        deviceList.addView(item)
    }

    // CONNECT TO DEVICE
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

                status.text = "Memulai pairing..."

                pairingManager.startPairing(
                    device,
                    onPaired = {
                        runOnUiThread {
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

            status.text = "Menghubungkan..."

            connectionManager.connect(
                device,
                onConnected = { socket ->
                    runOnUiThread {
                        ChatSession.setConnection(
                            socket,
                            this@MainActivity
                        )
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

    // OPEN CHAT
    private fun openChat() {

        startActivity(
            Intent(this, ChatActivity::class.java)
        )
    }

    override fun onResume() {
        super.onResume()

        if (::usernameText.isInitialized) {
            loadProfile()
        }
    }

    override fun onDestroy() {

        if (::scanner.isInitialized) {
            scanner.stopScan()
        }

        pairingManager.stop()

        super.onDestroy()
    }
}
