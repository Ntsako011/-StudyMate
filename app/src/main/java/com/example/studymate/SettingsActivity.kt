package com.example.studymate

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.switchmaterial.SwitchMaterial
import androidx.core.content.edit

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val darkModeSwitch = findViewById<SwitchMaterial>(R.id.darkModeSwitch)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)

        // load saved setting
        val isDark = prefs.getBoolean("darkMode", false)
        darkModeSwitch.isChecked = isDark

        // apply current mode immediately
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // change mode when toggle is flipped
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit { putBoolean("darkMode", isChecked) }
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }
}