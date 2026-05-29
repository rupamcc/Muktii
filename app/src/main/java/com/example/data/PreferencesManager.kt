package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("muktii_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_QUIT_TIMESTAMP = "quit_timestamp"
        private const val KEY_DAILY_CIGARETTES = "daily_cigarettes"
        private const val KEY_PRICE_PER_CIGARETTE = "price_per_cigarette"
        private const val KEY_CURRENCY = "currency_symbol"
        private const val KEY_USER_NAME = "user_name"
    }

    var quitTimestamp: Long
        get() = prefs.getLong(KEY_QUIT_TIMESTAMP, System.currentTimeMillis() - 4 * 3600 * 1000) // Default: 4 hours ago for visual start
        set(value) = prefs.edit().putLong(KEY_QUIT_TIMESTAMP, value).apply()

    var dailyCigarettes: Int
        get() = prefs.getInt(KEY_DAILY_CIGARETTES, 10)
        set(value) = prefs.edit().putInt(KEY_DAILY_CIGARETTES, value).apply()

    var pricePerCigarette: Float
        get() = prefs.getFloat(KEY_PRICE_PER_CIGARETTE, 15.0f) // Default BDT/INR typical value
        set(value) = prefs.edit().putFloat(KEY_PRICE_PER_CIGARETTE, value).apply()

    var currencySymbol: String
        get() = prefs.getString(KEY_CURRENCY, "৳") ?: "৳"
        set(value) = prefs.edit().putString(KEY_CURRENCY, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "Rupam") ?: "Rupam"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    fun resetPreferences() {
        prefs.edit().clear().apply()
    }
}
