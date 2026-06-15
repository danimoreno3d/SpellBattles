package com.spellbattles.wallpaper

import android.content.Context
import android.content.SharedPreferences

/** Thin wrapper around the shared preferences used by the wallpaper and its settings UI. */
object WallpaperPrefs {
    const val PREFS_NAME = "spell_prefs"

    const val KEY_SEED = "seed"
    const val KEY_PALETTE = "palette"
    const val KEY_INTENSITY = "intensity"
    const val KEY_SPEED = "speed"
    const val KEY_TOUCH = "touch_enabled"

    private const val DEFAULT_INTENSITY = 55
    private const val DEFAULT_SPEED = 50

    fun get(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun seed(c: Context): Long = get(c).getLong(KEY_SEED, 20260615L)
    fun palette(c: Context): Int = get(c).getInt(KEY_PALETTE, SpellPalette.ARCANE)
    fun intensity(c: Context): Int = get(c).getInt(KEY_INTENSITY, DEFAULT_INTENSITY)
    fun speed(c: Context): Int = get(c).getInt(KEY_SPEED, DEFAULT_SPEED)
    fun touchEnabled(c: Context): Boolean = get(c).getBoolean(KEY_TOUCH, true)

    fun setSeed(c: Context, value: Long) = get(c).edit().putLong(KEY_SEED, value).apply()
    fun setPalette(c: Context, value: Int) = get(c).edit().putInt(KEY_PALETTE, value).apply()
    fun setIntensity(c: Context, value: Int) = get(c).edit().putInt(KEY_INTENSITY, value).apply()
    fun setSpeed(c: Context, value: Int) = get(c).edit().putInt(KEY_SPEED, value).apply()
    fun setTouchEnabled(c: Context, value: Boolean) = get(c).edit().putBoolean(KEY_TOUCH, value).apply()
}
