package com.bluechat

import android.bluetooth.BluetoothSocket

object ChatSession {

    var socket: BluetoothSocket? = null

    var isConnected: Boolean
        get() = socket?.isConnected == true
        private set(value) {}

    fun setConnection(
        bluetoothSocket: BluetoothSocket
    ) {
        socket = bluetoothSocket
    }

    fun disconnect() {
        try {
            socket?.close()
        } catch (_: Exception) {
        }

        socket = null
    }
}
