package com.example.monefy

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.models.Transaction
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

class CategoryAnalysisActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var pieChart: PieChart
    private lateinit var totalExpensesTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_analysis)

        dbHelper = DatabaseHelper(this)
        pieChart = findViewById(R.id.pieChart)
        totalExpensesTextView = findViewById(R.id.tvTotalExpenses)

        setupPieChart()
    }

    private fun setupPieChart() {
        val transactions = dbHelper.getAllTransactions()
        val expenses = transactions.filter { it.type == "expense" }
        val totalExpenses = expenses.sumOf { it.amount }
        
        totalExpensesTextView.text = String.format("Total Expenses: $%.2f", totalExpenses)

        val categoryMap = expenses.groupBy { it.category }
            .mapValues { it.value.sumOf { transaction -> transaction.amount } }

        val entries = categoryMap.map { PieEntry(it.value.toFloat(), it.key) }
        
        val dataSet = PieDataSet(entries, "Expenses by Category").apply {
            colors = ColorTemplate.MATERIAL_COLORS.toList()
            valueTextSize = 12f
        }

        val data = PieData(dataSet)
        pieChart.apply {
            this.data = data
            description.isEnabled = false
            setEntryLabelTextSize(12f)
            animateY(1000)
            invalidate()
        }
    }
} 