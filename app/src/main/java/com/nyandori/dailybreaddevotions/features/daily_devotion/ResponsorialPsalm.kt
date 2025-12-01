package com.nyandori.dailybreaddevotions

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nyandori.dailybreaddevotions.databinding.ActivityResponsorialPsalmBinding

class ResponsorialPsalm : AppCompatActivity() {

    private lateinit var binding: ActivityResponsorialPsalmBinding

    // Note: This data passing method is risky. A more robust solution is recommended.
    companion object {
        var dailyDevotion: DailyBreadDevotion = DailyBreadDevotion()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResponsorialPsalmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set up the modern Toolbar as the screen's official ActionBar.
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Show the back arrow

        // 2. Populate the UI and set the correct text on the "Next" button.
        populateUi()

        // 3. Set up the click listener for our new FloatingActionButton.
        setupClickListeners()
    }

    // 4. Handle the back arrow press in the toolbar.
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /**
     * Sets the text for all the views and dynamically sets the text
     * on the FloatingActionButton based on the devotion data.
     */
    private fun populateUi() {
        val psalmData = dailyDevotion.responsorial_psalm
        binding.responsorialPsalmReading.text = psalmData.responsorial_psalm_reading
        binding.bibleChapterResponse.text = psalmData.bible_chapter_response
        binding.response.text = psalmData.response

        // This is the conditional logic for the FAB's text.
        if (dailyDevotion.second_reading.second_bible_chapter == "no") {
            binding.nextStepButton.text = getString(R.string.gospel)
        } else {
            binding.nextStepButton.text = getString(R.string.second_reading)
        }
    }

    /**
     * Sets up listeners for interactive components.
     * This contains the conditional navigation logic.
     */
    private fun setupClickListeners() {
        binding.nextStepButton.setOnClickListener {
            // Check the same condition to decide where to navigate.
            if (dailyDevotion.second_reading.second_bible_chapter == "no") {
                // Navigate to Gospel
                val intent = Intent(this, GospelActivity::class.java)
                GospelActivity.dailyDevotion = dailyDevotion
                startActivity(intent)
            } else {
                // Navigate to Second Reading
                val intent = Intent(this, SecondReadingActivity::class.java)
                SecondReadingActivity.dailyDevotion = dailyDevotion
                startActivity(intent)
            }
        }
    }
}