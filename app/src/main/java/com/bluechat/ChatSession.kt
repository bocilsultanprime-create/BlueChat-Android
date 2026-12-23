package com.bluechat

import android.bluetooth.BluetoothSocket
import android.content.Context
import java.util.UUID

object ChatSession {

    private var socket: BluetoothSocket? = null
    private var messageManager: ChatMessageManager? = null

    var isConnected: Boolean = false
        private set

    var onIncomingMessage: ((String) -> Unit)? = null
    var onIncomingChatMessage: ((String, String) -> Unit)? = null

    var onIncomingImage: ((ByteArray) -> Unit)? = null
    var onIncomingAudio: ((ByteArray) -> Unit)? = null
    var onIncomingProfile: ((RemoteProfile) -> Unit)? = null

    var onMessageSent: ((String) -> Unit)? = null
    var onMessageDelivered: ((String) -> Unit)? = null
    var onMessageRead: ((String) -> Unit)? = null

    var onTypingChanged: ((Boolean) -> Unit)? = null
    var onConnectionChanged: ((Boolean) -> Unit)? = null

    fun setConnection(
        bluetoothSocket: BluetoothSocket,
        context: Context
    ) {

        disconnect()

        socket = bluetoothSocket

        messageManager = ChatMessageManager(
            socket = bluetoothSocket,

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
            },

            onChatMessageReceived = { messageId, message ->
                onIncomingChatMessage?.invoke(messageId, message)
            },

            onMessageSent = { messageId ->
                onMessageSent?.invoke(messageId)
            },

            onMessageDelivered = { messageId ->
                onMessageDelivered?.invoke(messageId)
            },

            onMessageRead = { messageId ->
                onMessageRead?.invoke(messageId)
            },

            onTypingChanged = { typing ->
                onTypingChanged?.invoke(typing)
            }
        )

        isConnected = true
        onConnectionChanged?.invoke(true)

        val username = ProfileManager.getUsername(context)
        val photoBytes = ProfileManager.getPhotoBytes(context)

        messageManager?.sendProfile(username, photoBytes)
    }

    fun startListening() {
        messageManager?.startListening()
    }

    // PESAN LAMA
    fun sendMessage(message: String) {
        if (isConnected) {
            messageManager?.sendMessage(message)
        }
    }

    // PESAN DENGAN ID UNIK
    fun sendChatMessage(
        messageId: String,
        message: String
    ) {
        if (isConnected) {
            messageManager?.sendChatMessage(messageId, message)
        }
    }

    // STATUS PESAN DITERIMA
    fun sendDeliveredReceipt(messageId: String) {
        if (isConnected) {
            messageManager?.sendDeliveredReceipt(messageId)
        }
    }

    // STATUS PESAN DIBACA
    fun sendReadReceipt(messageId: String) {
        if (isConnected) {
            messageManager?.sendReadReceipt(messageId)
        }
    }

    // STATUS MENGETIK
    fun sendTyping(isTyping: Boolean) {
        if (isConnected) {
            messageManager?.sendTyping(isTyping)
        }
    }

    // FOTO
    fun sendImage(bytes: ByteArray) {
        if (isConnected) {
            messageManager?.sendImage(bytes)
        }
    }

    // AUDIO
    fun sendAudio(bytes: ByteArray) {
        if (isConnected) {
            messageManager?.sendAudio(bytes)
        }
    }

    // PROFIL
    fun sendProfile(
        username: String,
        photoBytes: ByteArray?
    ) {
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
