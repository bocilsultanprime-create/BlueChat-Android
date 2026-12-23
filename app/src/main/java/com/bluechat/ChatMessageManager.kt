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
    private val onError: (Exception) -> Unit
) {

    companion object {
        private const val TYPE_TEXT = 1
        private const val TYPE_IMAGE = 2
        private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024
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

                            val imageBytes = ByteArray(size)
                            input.readFully(imageBytes)

                            mainHandler.post {
                                onImageReceived(imageBytes)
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

    fun sendImage(imageBytes: ByteArray) {
        if (imageBytes.isEmpty() || imageBytes.size > MAX_IMAGE_SIZE) {
            mainHandler.post {
                onError(IOException("Foto maksimal 5 MB"))
            }
            return
        }

        Thread {
            try {
                synchronized(writeLock) {
                    output.writeByte(TYPE_IMAGE)
                    output.writeInt(imageBytes.size)
                    output.write(imageBytes)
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
