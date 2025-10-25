package com.example.monefy

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.ActivityEditTransactionBinding
import com.example.monefy.models.Transaction
import java.util.Date

class EditTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditTransactionBinding
    private lateinit var dbHelper: DatabaseHelper
    private var transactionId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        transactionId = intent.getLongExtra("transaction_id", -1)

        if (transactionId == -1L) {
            Toast.makeText(this, "Invalid transaction", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadTransaction()
        setupCategorySpinner()
        setupSaveButton()
    }

    private fun loadTransaction() {
        val transaction = dbHelper.getTransactionById(transactionId)
        if (transaction != null) {
            binding.titleEditText.editText?.setText(transaction.title)
            binding.amountEditText.editText?.setText(Math.abs(transaction.amount).toString())


            // Set transaction type radio button
            if (transaction.type == "income") {
                binding.incomeRadioButton.isChecked = true
            } else {
                binding.expenseRadioButton.isChecked = true
            }

            // Set category spinner position
            val categories = resources.getStringArray(R.array.transaction_categories)
            val position = categories.indexOf(transaction.category)
            if (position != -1) {
                binding.categorySpinner.setSelection(position)
            }
        }
    }

    private fun setupCategorySpinner() {
        val categories = resources.getStringArray(R.array.transaction_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter
    }

    private fun setupSaveButton() {
        binding.saveButton.setOnClickListener {
            saveTransaction()
        }
    }

    private fun saveTransaction() {
        val title = binding.titleEditText.editText?.text.toString()
        val amountText = binding.amountEditText.editText?.text.toString()
        val category = binding.categorySpinner.selectedItem.toString()
        val description = binding.descriptionEditText.editText?.text.toString()
        val isIncome = binding.incomeRadioButton.isChecked

        if (title.isEmpty() || amountText.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val amount = amountText.toDouble()
            val transaction = Transaction(
                id = transactionId,
                title = title,
                amount = if (isIncome) amount else -amount,
                category = category,
                date = Date(),
                type = if (isIncome) "income" else "expense"
            )

            val rowsAffected = dbHelper.updateTransaction(transaction)
            if (rowsAffected > 0) {
                Toast.makeText(this, "Transaction updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to update transaction", Toast.LENGTH_SHORT).show()
            }
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
        }
    }
}
