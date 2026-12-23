package com.bluechat

import android.bluetooth.BluetoothSocket
import android.os.Handler
import android.os.Looper
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

data class RemoteProfile(
    val username: String,
    val photoBytes: ByteArray?
)

class ChatMessageManager(
    private val socket: BluetoothSocket,
    private val onMessageReceived: (String) -> Unit,
    private val onImageReceived: (ByteArray) -> Unit,
    private val onAudioReceived: (ByteArray) -> Unit,
    private val onError: (Exception) -> Unit,
    private val onProfileReceived: (RemoteProfile) -> Unit = {}
) {

    companion object {
        private const val TYPE_TEXT = 1
        private const val TYPE_IMAGE = 2
        private const val TYPE_AUDIO = 3
        private const val TYPE_PROFILE = 4

        private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024
        private const val MAX_AUDIO_SIZE = 3 * 1024 * 1024
        private const val MAX_PROFILE_PHOTO_SIZE = 512 * 1024
        private const val MAX_USERNAME_LENGTH = 64
    }

    private val input = DataInputStream(socket.inputStream)
    private val output = DataOutputStream(socket.outputStream)

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private val writeLock = Any()

    fun startListening() {

        if (running) return

        running = true

        Thread {
            try {
                while (running) {

                    when (val type = input.readUnsignedByte()) {

                        TYPE_TEXT -> {
                            val message = input.readUTF()

                            mainHandler.post {
                                onMessageReceived(message)
                            }
                        }

                        TYPE_IMAGE -> {
                            val size = input.readInt()

                            if (size <= 0 || size > MAX_IMAGE_SIZE) {
                                throw IOException("Ukuran foto tidak valid")
                            }

                            val bytes = ByteArray(size)
                            input.readFully(bytes)

                            mainHandler.post {
                                onImageReceived(bytes)
                            }
                        }

                        TYPE_AUDIO -> {
                            val size = input.readInt()

                            if (size <= 0 || size > MAX_AUDIO_SIZE) {
                                throw IOException("Ukuran audio tidak valid")
                            }

                            val bytes = ByteArray(size)
                            input.readFully(bytes)

                            mainHandler.post {
                                onAudioReceived(bytes)
                            }
                        }

                        TYPE_PROFILE -> {

                            val username = input.readUTF()

                            if (username.isBlank() ||
                                username.length > MAX_USERNAME_LENGTH
                            ) {
                                throw IOException("Username tidak valid")
                            }

                            val photoSize = input.readInt()

                            if (photoSize < -1 ||
                                photoSize > MAX_PROFILE_PHOTO_SIZE
                            ) {
                                throw IOException("Ukuran foto profil tidak valid")
                            }

                            val photoBytes = if (photoSize > 0) {
                                ByteArray(photoSize).also {
                                    input.readFully(it)
                                }
                            } else {
                                null
                            }

                            val profile = RemoteProfile(
                                username = username,
                                photoBytes = photoBytes
                            )

                            mainHandler.post {
                                onProfileReceived(profile)
                            }
                        }

                        else -> {
                            throw IOException(
                                "Jenis pesan tidak dikenal: $type"
                            )
                        }
                    }
                }

            } catch (e: Exception) {

                if (running) {
                    mainHandler.post {
                        onError(e)
                    }
                }

            } finally {
                running = false
            }
        }.start()
    }

    // SEND TEXT MESSAGE
    fun sendMessage(message: String) {

        Thread {
            try {
                synchronized(writeLock) {
                    output.writeByte(TYPE_TEXT)
                    output.writeUTF(message)
                    output.flush()
                }
            } catch (e: Exception) {
                reportError(e)
            }
        }.start()
    }

    // SEND IMAGE
    fun sendImage(bytes: ByteArray) {

        sendBinary(TYPE_IMAGE, bytes, MAX_IMAGE_SIZE, "Foto")
    }

    // SEND AUDIO
    fun sendAudio(bytes: ByteArray) {

        sendBinary(TYPE_AUDIO, bytes, MAX_AUDIO_SIZE, "Audio")
    }

    // SEND PROFILE
    fun sendProfile(
        username: String,
        photoBytes: ByteArray?
    ) {

        val cleanUsername = username.trim()

        if (cleanUsername.isBlank() ||
            cleanUsername.length > MAX_USERNAME_LENGTH
        ) {
            reportError(IOException("Username tidak valid"))
            return
        }

        if (photoBytes != null &&
            photoBytes.size > MAX_PROFILE_PHOTO_SIZE
        ) {
            reportError(IOException("Foto profil terlalu besar"))
            return
        }

        Thread {
            try {
                synchronized(writeLock) {

                    output.writeByte(TYPE_PROFILE)

                    output.writeUTF(cleanUsername)

                    if (photoBytes == null || photoBytes.isEmpty()) {
                        output.writeInt(-1)
                    } else {
                        output.writeInt(photoBytes.size)
                        output.write(photoBytes)
                    }

                    output.flush()
                }

            } catch (e: Exception) {
                reportError(e)
            }
        }.start()
    }

    // SEND BINARY DATA
    private fun sendBinary(
        type: Int,
        bytes: ByteArray,
        maxSize: Int,
        label: String
    ) {

        if (bytes.isEmpty() || bytes.size > maxSize) {
            reportError(
                IOException("$label terlalu besar atau kosong")
            )
            return
        }

        Thread {
            try {
                synchronized(writeLock) {

                    output.writeByte(type)
                    output.writeInt(bytes.size)
                    output.write(bytes)
                    output.flush()
                }

            } catch (e: Exception) {
                reportError(e)
            }
        }.start()
    }

    private fun reportError(e: Exception) {
        mainHandler.post {
            onError(e)
        }
    }

    fun stop() {

        running = false

        try {
            socket.close()
        } catch (_: IOException) {
        }
    }
}
