package com.example.core

import android.content.Context
import android.os.PowerManager

object PowerSaveHelper {
    fun isBatterySaverEnabled(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        } catch (_: Exception) {
            false
        }
    }
}
