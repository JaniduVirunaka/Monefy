package com.example.monefy

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Onboarding3Activity : AppCompatActivity() {
    private lateinit var btnGetStarted: Button
    private lateinit var btnSkip: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding3)

        btnGetStarted = findViewById(R.id.btnGetStarted)
        btnSkip = findViewById(R.id.btnSkip)

        btnGetStarted.setOnClickListener {
            // Save onboarding completion state
            val sharedPrefs = getSharedPreferences("MonefyPrefs", MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("OnboardingCompleted", true).apply()

            startActivity(Intent(this, PasscodeActivity::class.java))
            finish()
        }

        btnSkip.setOnClickListener {
            // Save onboarding completion state
            val sharedPrefs = getSharedPreferences("MonefyPrefs", MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("OnboardingCompleted", true).apply()

            startActivity(Intent(this, PasscodeActivity::class.java))
            finish()
        }
    }
} 