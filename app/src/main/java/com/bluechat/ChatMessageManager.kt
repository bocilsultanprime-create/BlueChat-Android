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
    private val onError: (Exception) -> Unit
) {

    private val input =
        DataInputStream(socket.inputStream)

    private val output =
        DataOutputStream(socket.outputStream)

    private val mainHandler =
        Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private val writeLock = Any()

    // Memulai penerimaan pesan
    fun startListening() {
        if (running) return

        running = true

        Thread {
            try {
                while (running) {
                    val message = input.readUTF()

                    mainHandler.post {
                        onMessageReceived(message)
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

    // Mengirim pesan
    fun sendMessage(message: String) {
        Thread {
            try {
                synchronized(writeLock) {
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

    // Menghentikan komunikasi
    fun stop() {
        running = false

        try {
            socket.close()
        } catch (_: IOException) {
        }
    }
}
