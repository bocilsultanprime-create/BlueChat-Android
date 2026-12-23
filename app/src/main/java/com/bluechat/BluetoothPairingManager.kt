package com.bluechat

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build

class BluetoothPairingManager(
    private val context: Context
) {

    private var receiver: BroadcastReceiver? = null

    fun startPairing(
        device: BluetoothDevice,
        onPaired: () -> Unit,
        onFailed: (String) -> Unit
    ) {

        if (receiver != null) {
            onFailed("Proses pairing sebelumnya masih berjalan")
            return
        }

        receiver = object : BroadcastReceiver() {

            override fun onReceive(
                context: Context,
                intent: Intent
            ) {

                if (
                    intent.action ==
                    BluetoothDevice.ACTION_BOND_STATE_CHANGED
                ) {

                    val changedDevice =
                        if (Build.VERSION.SDK_INT >= 33) {
                            intent.getParcelableExtra(
                                BluetoothDevice.EXTRA_DEVICE,
                                BluetoothDevice::class.java
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra<BluetoothDevice>(
                                BluetoothDevice.EXTRA_DEVICE
                            )
                        }

                    if (changedDevice?.address == device.address) {

                        when (
                            intent.getIntExtra(
                                BluetoothDevice.EXTRA_BOND_STATE,
                                BluetoothDevice.ERROR
                            )
                        ) {

                            BluetoothDevice.BOND_BONDED -> {
                                stop()
                                onPaired()
                            }

                            BluetoothDevice.BOND_NONE -> {
                                stop()
                                onFailed("Pairing dibatalkan atau gagal")
                            }
                        }
                    }
                }
            }
        }

        val filter = IntentFilter(
            BluetoothDevice.ACTION_BOND_STATE_CHANGED
        )

        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(
                receiver,
                filter,
                Context.RECEIVER_EXPORTED
            )
        } else {
            context.registerReceiver(receiver, filter)
        }

        try {

            if (!device.createBond()) {
                stop()
                onFailed("Tidak dapat memulai pairing")
            }

        } catch (e: SecurityException) {
            stop()
            onFailed("Izin Bluetooth tidak tersedia")
        }
    }

    fun stop() {

        receiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }

        receiver = null
    }
}
