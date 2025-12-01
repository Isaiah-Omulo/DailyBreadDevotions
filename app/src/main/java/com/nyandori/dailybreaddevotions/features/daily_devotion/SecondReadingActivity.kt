package com.nyandori.dailybreaddevotions

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nyandori.dailybreaddevotions.databinding.ActivitySecondReadingBinding
import com.nyandori.dailybreaddevotions.features.daily_devotion.GospelActivity

class SecondReadingActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondReadingBinding

    // Note: This data passing method is risky. A more robust solution is recommended.
    companion object {
        var dailyDevotion: DailyBreadDevotion = DailyBreadDevotion()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondReadingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set up the modern Toolbar as the screen's official ActionBar.
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Show the back arrow

        // 2. Populate the UI with data.
        populateUi()

        // 3. Set up the click listener for our new "Next" button.
        setupClickListeners()
    }

    // 4. Handle the back arrow press in the toolbar.
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /**
     * Sets the text for all the views on the screen.
     */
    private fun populateUi() {
        val secondReadingData = dailyDevotion.second_reading
        binding.secondBibleChapter.text = secondReadingData.second_bible_chapter
        binding.SecondReadings.text = secondReadingData.second_readings
    }

    /**
     * Sets up listeners for interactive components like buttons.
     */
    private fun setupClickListeners() {
        // The old listeners are gone. This is the new one for the FAB.
        binding.viewGospelButton.setOnClickListener {
            val intent = Intent(this, GospelActivity::class.java)
            // Pass the data to the next activity
            GospelActivity.dailyDevotion = dailyDevotion
            startActivity(intent)
        }
    }
}