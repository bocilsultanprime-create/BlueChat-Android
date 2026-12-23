package com.bluechat

import android.bluetooth.BluetoothSocket
import android.os.Handler
import android.os.Looper
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

class ChatMessageManager(
    private val socket: BluetoothSocket,
    private val onMessageReceived: (String) -> Unit,
    private val onImageReceived: (ByteArray) -> Unit,
    private val onAudioReceived: (ByteArray) -> Unit,
    private val onError: (Exception) -> Unit
) {

    companion object {
        private const val TYPE_TEXT = 1
        private const val TYPE_IMAGE = 2
        private const val TYPE_AUDIO = 3

        private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024
        private const val MAX_AUDIO_SIZE = 3 * 1024 * 1024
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

    fun sendMessage(message: String) {

        Thread {
            try {
                synchronized(writeLock) {
                    output.writeByte(TYPE_TEXT)
                    output.writeUTF(message)
                    output.flush()
                }
            } catch (e: Exception) {
                mainHandler.post {
                    onError(e)
                }
            }
        }.start()
    }

    fun sendImage(bytes: ByteArray) {

        sendBinary(TYPE_IMAGE, bytes, MAX_IMAGE_SIZE, "Foto")
    }

    fun sendAudio(bytes: ByteArray) {

        sendBinary(TYPE_AUDIO, bytes, MAX_AUDIO_SIZE, "Audio")
    }

    private fun sendBinary(
        type: Int,
        bytes: ByteArray,
        maxSize: Int,
        label: String
    ) {

        if (bytes.isEmpty() || bytes.size > maxSize) {
            mainHandler.post {
                onError(IOException("$label terlalu besar atau kosong"))
            }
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
                mainHandler.post {
                    onError(e)
                }
            }
        }.start()
    }

    fun stop() {

        running = false

        try {
            socket.close()
        } catch (_: IOException) {
        }
    }
}
