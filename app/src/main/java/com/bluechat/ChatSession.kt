package com.bluechat

import android.bluetooth.BluetoothSocket

object ChatSession {

    private var socket: BluetoothSocket? = null
    private var messageManager: ChatMessageManager? = null

    var isConnected: Boolean = false
        private set

    var onIncomingMessage: ((String) -> Unit)? = null

    var onIncomingImage: ((ByteArray) -> Unit)? = null

    var onIncomingAudio: ((ByteArray) -> Unit)? = null

    var onConnectionChanged: ((Boolean) -> Unit)? = null

    fun setConnection(bluetoothSocket: BluetoothSocket) {

        disconnect()

        socket = bluetoothSocket

        messageManager = ChatMessageManager(
            bluetoothSocket,

            onMessageReceived = { message ->
                onIncomingMessage?.invoke(message)
            },

            onImageReceived = { bytes ->
                onIncomingImage?.invoke(bytes)
            },

            onAudioReceived = { bytes ->
                onIncomingAudio?.invoke(bytes)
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

    fun sendImage(bytes: ByteArray) {

        if (isConnected) {
            messageManager?.sendImage(bytes)
        }
    }

    fun sendAudio(bytes: ByteArray) {

        if (isConnected) {
            messageManager?.sendAudio(bytes)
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
