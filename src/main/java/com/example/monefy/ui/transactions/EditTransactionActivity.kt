package com.example.monefy.ui.transactions

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monefy.R
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.ActivityEditTransactionBinding
import com.example.monefy.models.Transaction
import java.util.Date

class EditTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditTransactionBinding
    private lateinit var databaseHelper: DatabaseHelper
    private var transactionId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)
        transactionId = intent.getLongExtra("transaction_id", 0)

        if (transactionId == 0L) {
            Toast.makeText(this, "Invalid transaction", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupCategorySpinner()
        loadTransaction()
        setupViews()
    }

    private fun setupCategorySpinner() {
        val categories = resources.getStringArray(R.array.transaction_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter
    }

    private fun loadTransaction() {
        val transaction = databaseHelper.getTransactionById(transactionId)
        if (transaction != null) {
            binding.titleEditText.editText?.setText(transaction.title)
            binding.amountEditText.editText?.setText(transaction.amount.toString())
            binding.categorySpinner.setSelection(getCategoryPosition(transaction.category))
            if (transaction.type == "income") {
                binding.incomeRadioButton.isChecked = true
            } else {
                binding.expenseRadioButton.isChecked = true
            }
        } else {
            Toast.makeText(this, "Transaction not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun getCategoryPosition(category: String): Int {
        val categories = resources.getStringArray(R.array.transaction_categories)
        return categories.indexOf(category).takeIf { it != -1 } ?: 0
    }

    private fun setupViews() {
        binding.saveButton.setOnClickListener {
            saveTransaction()
        }
    }

    private fun saveTransaction() {
        try {
            val title = binding.titleEditText.editText?.text?.toString() ?: ""
            val amount = binding.amountEditText.editText?.text?.toString()?.toDoubleOrNull() ?: 0.0
            val category = binding.categorySpinner.selectedItem?.toString() ?: ""
            val type = if (binding.incomeRadioButton.isChecked) "income" else "expense"

            if (title.isBlank() || amount <= 0 || category.isBlank()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return
            }

            val transaction = Transaction(
                id = transactionId,
                title = title,
                amount = amount,
                category = category,
                date = Date(),
                type = type
            )

            val result = databaseHelper.updateTransaction(transaction)
            if (result > 0) {
                Toast.makeText(this, "Transaction updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to update transaction", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
} 