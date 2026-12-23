package com.bluechat

import android.bluetooth.BluetoothSocket

object ChatSession {

    private var socket: BluetoothSocket? = null
    private var messageManager: ChatMessageManager? = null

    var isConnected: Boolean = false
        private set

    // Menyimpan koneksi Bluetooth
    fun setConnection(
        bluetoothSocket: BluetoothSocket
    ) {
        disconnect()

        socket = bluetoothSocket

        messageManager = ChatMessageManager(
            bluetoothSocket,
            onMessageReceived = { message ->
                onIncomingMessage?.invoke(message)
            },
            onError = {
                disconnect()
            }
        )

        isConnected = true
    }

    // Callback pesan masuk
    var onIncomingMessage: ((String) -> Unit)? = null

    // Memulai penerimaan pesan
    fun startListening() {
        messageManager?.startListening()
    }

    // Mengirim pesan
    fun sendMessage(message: String) {
        if (isConnected) {
            messageManager?.sendMessage(message)
        }
    }

    // Memutuskan koneksi
    fun disconnect() {
        messageManager?.stop()

        messageManager = null
        socket = null
        isConnected = false
    }
}
