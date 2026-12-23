package com.bluechat

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build

object BluetoothPermissionManager {

    const val REQUEST_CODE = 100

    // Daftar izin yang diperlukan
    fun getRequiredPermissions(): Array<String> {

        return if (Build.VERSION.SDK_INT >= 31) {

            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )

        } else {

            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    // Memeriksa izin
    fun hasPermissions(activity: Activity): Boolean {

        return getRequiredPermissions().all { permission ->

            activity.checkSelfPermission(permission) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    // Meminta izin kepada pengguna
    fun requestPermissions(activity: Activity) {

        if (!hasPermissions(activity)) {

            activity.requestPermissions(
                getRequiredPermissions(),
                REQUEST_CODE
            )
        }
    }
}
