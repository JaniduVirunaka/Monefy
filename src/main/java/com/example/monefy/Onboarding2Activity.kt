package com.example.monefy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Onboarding2Activity : AppCompatActivity() {
    private lateinit var btnNext: Button
    private lateinit var btnSkip: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding2)

        btnNext = findViewById(R.id.btnNext)
        btnSkip = findViewById(R.id.btnSkip)

        btnNext.setOnClickListener {
            startActivity(Intent(this, Onboarding3Activity::class.java))
            finish()
        }

        btnSkip.setOnClickListener {
            startActivity(Intent(this, PasscodeActivity::class.java))
            finish()
        }
    }
} 