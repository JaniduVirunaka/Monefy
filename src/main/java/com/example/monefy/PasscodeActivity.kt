package com.example.monefy

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PasscodeActivity : AppCompatActivity() {
    private lateinit var etPasscode: EditText
    private lateinit var btnConfirm: Button
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_passcode)

        etPasscode = findViewById(R.id.etPasscode)
        btnConfirm = findViewById(R.id.btnConfirm)
        sharedPreferences = getSharedPreferences("MonefyPrefs", MODE_PRIVATE)

        // Check if this is the first time setting up passcode
        val isFirstTime = !sharedPreferences.contains("Passcode")
        
        if (isFirstTime) {
            // Set initial passcode to 1234
            sharedPreferences.edit().putString("Passcode", "1234").apply()
        }

        btnConfirm.setOnClickListener {
            val enteredPasscode = etPasscode.text.toString()
            val savedPasscode = sharedPreferences.getString("Passcode", "1234")

            if (enteredPasscode == savedPasscode) {
                // Move to MainActivity
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Invalid passcode. Please try again.", Toast.LENGTH_SHORT).show()
                etPasscode.text.clear()
            }
        }
    }
} 