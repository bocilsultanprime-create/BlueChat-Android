package com.bluechat

import android.bluetooth.BluetoothSocket

object ChatSession {

    private var socket: BluetoothSocket? = null
    private var messageManager: ChatMessageManager? = null

    var isConnected: Boolean = false
        private set

    var onIncomingMessage: ((String) -> Unit)? = null

    var onIncomingImage: ((ByteArray) -> Unit)? = null

    var onConnectionChanged: ((Boolean) -> Unit)? = null

    fun setConnection(bluetoothSocket: BluetoothSocket) {

        disconnect()

        socket = bluetoothSocket

        messageManager = ChatMessageManager(
            bluetoothSocket,

            onMessageReceived = { message ->
                onIncomingMessage?.invoke(message)
            },

            onImageReceived = { imageBytes ->
                onIncomingImage?.invoke(imageBytes)
            },

            onError = {
                disconnect()
            }
        )

        isConnected = true
        onConnectionChanged?.invoke(true)
    }

    fun startListening() {
        messageManager?.startListening()
    }

    fun sendMessage(message: String) {
        if (isConnected) {
            messageManager?.sendMessage(message)
        }
    }

    fun sendImage(imageBytes: ByteArray) {
        if (isConnected) {
            messageManager?.sendImage(imageBytes)
        }
    }

    fun disconnect() {

        val wasConnected = isConnected

        messageManager?.stop()

        messageManager = null
        socket = null
        isConnected = false

        if (wasConnected) {
            onConnectionChanged?.invoke(false)
        }
    }
}
