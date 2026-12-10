package com.onelinux.s24

import android.app.Application
import com.onelinux.s24.ui.expressive.ThemeController

class OneLinuxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Light theme by default; dark only if the user flipped the Sun/Moon switch.
        ThemeController.apply(this)
    }
}
