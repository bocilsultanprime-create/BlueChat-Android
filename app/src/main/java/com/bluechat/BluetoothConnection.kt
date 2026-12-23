package com.bluechat

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothDevice
import android.content.Context
import java.io.IOException
import java.util.UUID

class BluetoothConnection(context: Context) {

    companion object {
        private const val APP_NAME = "BlueChat"

        private val APP_UUID: UUID =
            UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7")
    }

    private val manager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager

    private val adapter: BluetoothAdapter? = manager.adapter

    @Volatile
    private var serverSocket: BluetoothServerSocket? = null

    @Volatile
    private var socket: BluetoothSocket? = null

    @Volatile
    private var running = false

    @Synchronized
    fun startServer(
        onConnected: (BluetoothSocket) -> Unit,
        onError: (Exception) -> Unit
    ) {

        if (running) {
            onError(IOException("Server sudah berjalan"))
            return
        }

        running = true

        Thread {
            try {
                val newServerSocket =
                    adapter?.listenUsingRfcommWithServiceRecord(
                        APP_NAME,
                        APP_UUID
                    ) ?: throw IOException("Bluetooth tidak tersedia")

                serverSocket = newServerSocket

                val connectedSocket = newServerSocket.accept()

                if (!running) {
                    connectedSocket.close()
                    return@Thread
                }

                socket = connectedSocket

                newServerSocket.close()
                serverSocket = null

                onConnected(connectedSocket)

            } catch (e: Exception) {

                if (running) {
                    onError(e)
                }

            } finally {
                running = false
            }
        }.start()
    }

    @Synchronized
    fun connect(
        device: BluetoothDevice,
        onConnected: (BluetoothSocket) -> Unit,
        onError: (Exception) -> Unit
    ) {

        if (running) {
            onError(IOException("Koneksi sedang berjalan"))
            return
        }

        running = true

        Thread {
            var newSocket: BluetoothSocket? = null

            try {

                adapter?.cancelDiscovery()

                newSocket =
                    device.createRfcommSocketToServiceRecord(APP_UUID)

                newSocket.connect()

                if (!running) {
                    newSocket.close()
                    return@Thread
                }

                socket = newSocket

                onConnected(newSocket)

            } catch (e: Exception) {

                try {
                    newSocket?.close()
                } catch (_: IOException) {
                }

                if (running) {
                    onError(e)
                }

            } finally {
                running = false
            }
        }.start()
    }

    @Synchronized
    fun disconnect() {

        running = false

        try {
            socket?.close()
            serverSocket?.close()
        } catch (_: IOException) {
        }

        socket = null
        serverSocket = null
    }
}
