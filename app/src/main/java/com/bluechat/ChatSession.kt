package com.bluechat

import android.bluetooth.BluetoothSocket
import android.content.Context

object ChatSession {

private var socket: BluetoothSocket? = null
private var messageManager: ChatMessageManager? = null

var isConnected: Boolean = false
    private set

var onIncomingMessage: ((String) -> Unit)? = null
var onIncomingImage: ((ByteArray) -> Unit)? = null
var onIncomingAudio: ((ByteArray) -> Unit)? = null
var onIncomingProfile: ((RemoteProfile) -> Unit)? = null
var onConnectionChanged: ((Boolean) -> Unit)? = null

fun setConnection(
    bluetoothSocket: BluetoothSocket,
    context: Context
) {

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
        },

        onProfileReceived = { profile ->
            onIncomingProfile?.invoke(profile)
        }
    )

    isConnected = true
    onConnectionChanged?.invoke(true)

    // Kirim profil lokal ke perangkat yang terhubung
    val username = ProfileManager.getUsername(context)
    val photoBytes = ProfileManager.getPhotoBytes(context)

    messageManager?.sendProfile(username, photoBytes)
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

fun sendProfile(username: String, photoBytes: ByteArray?) {
    if (isConnected) {
        messageManager?.sendProfile(username, photoBytes)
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
