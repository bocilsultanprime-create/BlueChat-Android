package com.bluechat

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.bluetooth.BluetoothServerSocket
import android.content.Context
import java.io.IOException
import java.util.UUID

class BluetoothConnection(context: Context) {

    companion object {
        private const val APP_NAME = "BlueChat"

        private val APP_UUID: UUID =
            UUID.fromString(
                "7c9e6679-7425-40de-944b-e07fc1f90ae7"
            )
    }

    private val manager =
        context.getSystemService(Context.BLUETOOTH_SERVICE)
                as BluetoothManager

    private val adapter: BluetoothAdapter? =
        manager.adapter

    private var serverSocket: BluetoothServerSocket? = null
    private var socket: BluetoothSocket? = null

    // Menunggu koneksi dari HP lain
    fun startServer(
        onConnected: (BluetoothSocket) -> Unit,
        onError: (Exception) -> Unit
    ) {
        Thread {
            try {
                serverSocket =
                    adapter?.listenUsingRfcommWithServiceRecord(
                        APP_NAME,
                        APP_UUID
                    )

                val connectedSocket =
                    serverSocket?.accept()
                        ?: throw IOException("Server gagal dibuat")

                socket = connectedSocket
                serverSocket?.close()

                onConnected(connectedSocket)

            } catch (e: Exception) {
                onError(e)
            }
        }.start()
    }

    // Menghubungkan ke HP lain
    fun connect(
        device: android.bluetooth.BluetoothDevice,
        onConnected: (BluetoothSocket) -> Unit,
        onError: (Exception) -> Unit
    ) {
        Thread {
            try {
                adapter?.cancelDiscovery()

                val bluetoothSocket =
                    device.createRfcommSocketToServiceRecord(
                        APP_UUID
                    )

                bluetoothSocket.connect()

                socket = bluetoothSocket

                onConnected(bluetoothSocket)

            } catch (e: Exception) {
                onError(e)
            }
        }.start()
    }

    // Memutuskan koneksi
    fun disconnect() {
        try {
            socket?.close()
            serverSocket?.close()
        } catch (_: IOException) {
        }

        socket = null
        serverSocket = null
    }
}
