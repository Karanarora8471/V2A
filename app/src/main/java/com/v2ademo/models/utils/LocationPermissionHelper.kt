package com.v2ademo.models.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

object LocationPermissionHelper {
    private val BASIC_PERMISSION = arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION)
    const val BASIC_PERMISSION_REQUESTCODE = 0

    fun hasAccessFinePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestFineLocationPermission(fragment: Fragment) {
        fragment.requestPermissions(BASIC_PERMISSION, BASIC_PERMISSION_REQUESTCODE)
    }
}
