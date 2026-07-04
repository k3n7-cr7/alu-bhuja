package com.example.qbuv4p.ui

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.ListPreference
import androidx.preference.PreferenceFragmentCompat
import com.example.qbuv4p.R

class SettingsFragment : PreferenceFragmentCompat() {
    
    private val TAG = "SettingsFragment"

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        try {
            setPreferencesFromResource(R.xml.preferences, rootKey)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading preferences XML", e)
        }

        findPreference<ListPreference>("pref_theme")?.setOnPreferenceChangeListener { _, newValue ->
            Log.d(TAG, "Theme changed to: $newValue")
            val themeMode = when (newValue as String) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(themeMode)
            true
        }
    }
}
