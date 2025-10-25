package com.example.monefy.ui.transactions

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monefy.R
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.ActivityAddTransactionBinding
import com.example.monefy.models.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTransactionBinding
    private lateinit var databaseHelper: DatabaseHelper
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)
        setupViews()
    }

    private fun setupViews() {
        setupCategorySpinner()
        setupDatePicker()
        // Set default selection for radio group
        binding.incomeRadioButton.isChecked = true

        binding.saveButton.setOnClickListener {
            saveTransaction()
        }
    }

    private fun setupDatePicker() {
        binding.dateInput.setText(dateFormat.format(calendar.time))
        
        binding.dateInput.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    binding.dateInput.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }
    }

    private fun setupCategorySpinner() {
        val categories = resources.getStringArray(R.array.transaction_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter
    }

    private fun saveTransaction() {
        try {
            val title = binding.titleEditText.editText?.text?.toString() ?: ""
            val amount = binding.amountEditText.editText?.text?.toString()?.toDoubleOrNull() ?: 0.0
            val category = binding.categorySpinner.selectedItem?.toString() ?: ""
            val type = if (binding.incomeRadioButton.isChecked) "income" else "expense"
            val date = calendar.time

            if (title.isBlank() || amount <= 0 || category.isBlank()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return
            }

            val transaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                date = date,
                type = type
            )

            val result = databaseHelper.addTransaction(transaction)
            if (result > 0) {
                Toast.makeText(this, "Transaction added successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to add transaction", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
} 