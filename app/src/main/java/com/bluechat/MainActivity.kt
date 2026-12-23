package com.bluechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()

        checkBluetoothPermission()
    }

    private fun createInterface() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        val title = TextView(this).apply {
            text = "BlueChat"
            textSize = 36f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Offline Bluetooth Messenger"
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Memeriksa Bluetooth..."
            textSize = 16f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 35)
        }

        val permissionButton = Button(this).apply {
            text = "Aktifkan Izin Bluetooth"

            setOnClickListener {
                checkBluetoothPermission()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(permissionButton)

        setContentView(layout)
    }

    private fun checkBluetoothPermission() {

        if (BluetoothPermissionManager.hasPermissions(this)) {

            status.text = "Izin Bluetooth tersedia"
            status.setTextColor(Color.GREEN)

        } else {

            status.text = "Memerlukan izin Bluetooth"
            status.setTextColor(Color.YELLOW)

            BluetoothPermissionManager.requestPermissions(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == BluetoothPermissionManager.REQUEST_CODE) {

            if (BluetoothPermissionManager.hasPermissions(this)) {

                status.text = "Izin Bluetooth berhasil diberikan"
                status.setTextColor(Color.GREEN)

                Toast.makeText(
                    this,
                    "BlueChat siap!",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                status.text = "Izin Bluetooth belum diberikan"
                status.setTextColor(Color.RED)
            }
        }
    }
}
