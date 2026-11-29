package com.omnipad.data.connection

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object LocalNetworkPermission {

    fun isGranted(context: Context): Boolean {

        // Android versions below API 37 don't require this permission.
        if (Build.VERSION.SDK_INT < 37) {
            return true
        }

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_LOCAL_NETWORK
        ) == PackageManager.PERMISSION_GRANTED
    }
}