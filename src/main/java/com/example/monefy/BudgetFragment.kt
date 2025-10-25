package com.example.monefy

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.FragmentBudgetBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BudgetFragment : Fragment() {
    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private val PREFS_NAME = "BudgetPrefs"
    private val KEY_TOTAL_BUDGET = "total_budget"
    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dbHelper = DatabaseHelper(requireContext())
        setupBarChart()
        updateBudgetInfo()
        
        binding.btnEditBudget.setOnClickListener {
            showEditBudgetDialog()
        }
    }

    private fun setupBarChart() {
        val barChart = binding.barChart
        
        // Configure chart appearance
        barChart.description.isEnabled = false
        barChart.setTouchEnabled(true)
        barChart.isDragEnabled = true
        barChart.setScaleEnabled(true)
        barChart.setPinchZoom(true)
        barChart.setDrawGridBackground(false)
        
        // Configure X axis
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.labelCount = 2
        
        // Configure Y axis
        val yAxis = barChart.axisLeft
        yAxis.setDrawGridLines(true)
        
        // Hide right Y axis
        barChart.axisRight.isEnabled = false
        
        // Configure legend
        barChart.legend.isEnabled = true
        
        // Update chart data
        updateChartData()
    }

    private fun updateChartData() {
        val transactions = dbHelper.getAllTransactions()
        val expenses = transactions.filter { it.type == "expense" }
        val totalBudget = getTotalBudget()
        val totalExpenses = expenses.sumOf { it.amount }
        val remainingBudget = totalBudget - totalExpenses
        
        // Create entries for total and remaining budget
        val entries = mutableListOf<BarEntry>()
        entries.add(BarEntry(0f, totalBudget.toFloat()))
        entries.add(BarEntry(1f, remainingBudget.toFloat()))
        
        // Create dataset
        val dataSet = BarDataSet(entries, "Budget")
        dataSet.colors = listOf(Color.RED, Color.GREEN)
        dataSet.setDrawValues(true)
        
        // Set data to chart
        val barData = BarData(dataSet)
        barData.barWidth = 0.4f
        
        // Set X axis labels
        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Total Budget", "Remaining"))
        
        binding.barChart.data = barData
        binding.barChart.invalidate()
    }

    private fun showEditBudgetDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_budget, null)
        val inputLayout = dialogView.findViewById<TextInputLayout>(R.id.inputLayoutBudget)
        val editText = dialogView.findViewById<EditText>(R.id.editTextBudget)
        
        // Set current budget value
        val currentBudget = getTotalBudget()
        editText.setText(currentBudget.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Total Budget")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newBudget = editText.text.toString().toDoubleOrNull()
                if (newBudget != null && newBudget > 0) {
                    saveTotalBudget(newBudget)
                    updateBudgetInfo()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getTotalBudget(): Double {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)
        return prefs.getFloat(KEY_TOTAL_BUDGET, 1000f).toDouble()
    }

    private fun saveTotalBudget(budget: Double) {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)
        prefs.edit().putFloat(KEY_TOTAL_BUDGET, budget.toFloat()).apply()
    }

    private fun updateBudgetInfo() {
        val transactions = dbHelper.getAllTransactions()
        val expenses = transactions.filter { it.type == "expense" }
        val totalExpenses = expenses.sumOf { it.amount }
        
        val totalBudget = getTotalBudget()
        val remainingBudget = totalBudget - totalExpenses
        val progress = (totalExpenses / totalBudget * 100).toInt()
        
        binding.tvTotalBudget.text = String.format("Total Budget: $%.2f", totalBudget)
        binding.tvRemainingBudget.text = String.format("Remaining: $%.2f", remainingBudget)
        binding.progressBar.progress = progress
        
        // Update chart data
        updateChartData()
    }

    override fun onResume() {
        super.onResume()
        updateBudgetInfo()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 