package com.example.monefy

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.ActivityAddTransactionBinding
import com.example.monefy.models.Transaction
import java.util.Date

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTransactionBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Set up category spinner
        val categories = resources.getStringArray(R.array.transaction_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter

        binding.saveButton.setOnClickListener {
            saveTransaction()
        }
    }

    private fun saveTransaction() {
        val title = binding.titleEditText.editText?.text.toString()
        val amountText = binding.amountEditText.editText?.text.toString()
        val category = binding.categorySpinner.selectedItem.toString()
        val isIncome = binding.incomeRadioButton.isChecked

        if (title.isEmpty() || amountText.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val amount = amountText.toDouble()
            val transaction = Transaction(
                title = title,
                amount = if (isIncome) amount else -amount,
                category = category,
                //description = "", // Assuming description is optional or remove if unused
                date = Date(),
                type = if (isIncome) "income" else "expense"
            )

            val id = dbHelper.addTransaction(transaction)
            if (id != -1L) {
                Toast.makeText(this, "Transaction saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to save transaction", Toast.LENGTH_SHORT).show()
            }
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
        }
    }
}
