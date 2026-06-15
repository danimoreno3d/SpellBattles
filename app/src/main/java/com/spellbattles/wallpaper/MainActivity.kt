package com.spellbattles.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.spellbattles.wallpaper.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialise controls from saved preferences.
        binding.seekIntensity.progress = WallpaperPrefs.intensity(this)
        binding.seekSpeed.progress = WallpaperPrefs.speed(this)
        binding.switchTouch.isChecked = WallpaperPrefs.touchEnabled(this)

        binding.btnArcane.setOnClickListener { selectPalette(SpellPalette.ARCANE) }
        binding.btnFire.setOnClickListener { selectPalette(SpellPalette.FIRE) }
        binding.btnFrost.setOnClickListener { selectPalette(SpellPalette.FROST) }
        binding.btnNature.setOnClickListener { selectPalette(SpellPalette.NATURE) }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) persistAndRefresh()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
        binding.seekIntensity.setOnSeekBarChangeListener(seekListener)
        binding.seekSpeed.setOnSeekBarChangeListener(seekListener)

        binding.switchTouch.setOnCheckedChangeListener { _, _ -> persistAndRefresh() }

        binding.btnVariation.setOnClickListener {
            WallpaperPrefs.setSeed(this, Random.nextLong())
            WallpaperPrefs.setPalette(this, Random.nextInt(SpellPalette.ALL.size))
            persistAndRefresh()
            Toast.makeText(this, R.string.toast_variation, Toast.LENGTH_SHORT).show()
        }

        binding.btnApply.setOnClickListener { applyAsWallpaper() }

        refreshPreview()
    }

    private fun selectPalette(index: Int) {
        WallpaperPrefs.setPalette(this, index)
        persistAndRefresh()
    }

    private fun persistAndRefresh() {
        WallpaperPrefs.setIntensity(this, binding.seekIntensity.progress)
        WallpaperPrefs.setSpeed(this, binding.seekSpeed.progress)
        WallpaperPrefs.setTouchEnabled(this, binding.switchTouch.isChecked)
        refreshPreview()
    }

    private fun refreshPreview() {
        binding.previewView.configure(
            seed = WallpaperPrefs.seed(this),
            paletteIndex = WallpaperPrefs.palette(this),
            intensity = WallpaperPrefs.intensity(this),
            speed = WallpaperPrefs.speed(this),
            touch = WallpaperPrefs.touchEnabled(this)
        )
    }

    private fun applyAsWallpaper() {
        val component = ComponentName(this, SpellWallpaperService::class.java)
        try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            }
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
            } catch (_: Exception) {
                Toast.makeText(this, R.string.toast_no_picker, Toast.LENGTH_LONG).show()
            }
        }
    }
}
