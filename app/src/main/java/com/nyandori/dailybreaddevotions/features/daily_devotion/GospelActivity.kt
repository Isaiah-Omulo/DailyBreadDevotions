package com.nyandori.dailybreaddevotions

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nyandori.dailybreaddevotions.databinding.ActivityGospelBinding

class GospelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGospelBinding

    // Note: This data passing method is risky if the app process is killed.
    // Passing a unique ID in the Intent is a more robust solution.
    companion object {
        var dailyDevotion: DailyBreadDevotion = DailyBreadDevotion()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGospelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set up the modern Toolbar as the screen's official ActionBar.
        // This connects the <Toolbar> from your XML to your activity's code.
        setSupportActionBar(binding.toolbar)

        // 2. Enable and show the back arrow (Up button) on the Toolbar.
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 3. Populate the UI with data in a clean, organized way.
        populateUi()
    }

    // 4. This function is called when the user taps the back arrow in the Toolbar.
    // It's the standard way to handle "Up" navigation.
    override fun onSupportNavigateUp(): Boolean {
        // This acts just like the system's back button, taking the user to the previous screen.
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /**
     * A helper function to keep onCreate() clean.
     * It sets all the text for the views on the screen.
     */
    private fun populateUi() {
        // We get the specific gospel data from our main devotion object.
        val gospelData = dailyDevotion.gospel

        binding.gospelAcclamationChapter.text = gospelData.gospel_acclamation_chapter
        binding.gospelAcclamation.text = gospelData.gospel_acclamation
        binding.bibleGospelChapter.text = gospelData.bible_gospel_chapter
        binding.gospelReadings.text = gospelData.gospel_readings
    }
}