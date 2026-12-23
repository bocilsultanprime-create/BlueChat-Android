package com.bluechat

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context

class BlueBluetoothManager(context: Context) {

    private val manager =
        context.getSystemService(Context.BLUETOOTH_SERVICE)
                as BluetoothManager

    private val adapter: BluetoothAdapter?
        get() = manager.adapter

    // Mengecek apakah Bluetooth tersedia
    fun isBluetoothAvailable(): Boolean {
        return adapter != null
    }

    // Mengecek status Bluetooth
    fun isBluetoothEnabled(): Boolean {
        return adapter?.isEnabled == true
    }

    // Mengambil daftar perangkat yang sudah dipasangkan
    fun getPairedDevices(): Set<BluetoothDevice> {
        return adapter?.bondedDevices ?: emptySet()
    }

    // Mengambil nama perangkat sendiri
    fun getDeviceName(): String {
        return adapter?.name ?: "BlueChat Device"
    }
}
