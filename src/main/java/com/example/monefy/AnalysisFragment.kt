package com.example.monefy

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.FragmentAnalysisBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

class AnalysisFragment : Fragment() {
    private var _binding: FragmentAnalysisBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dbHelper = DatabaseHelper(requireContext())
        setupPieChart()
        
        binding.btnViewDetails.setOnClickListener {
            startActivity(Intent(requireContext(), CategoryAnalysisActivity::class.java))
        }
    }

    private fun setupPieChart() {
        val transactions = dbHelper.getAllTransactions()
        val expenses = transactions.filter { it.type == "expense" }
        val income = transactions.filter { it.type == "income" }
        
        val totalExpenses = expenses.sumOf { it.amount }
        val totalIncome = income.sumOf { it.amount }
        val balance = totalIncome - totalExpenses
        
        binding.tvBalance.text = String.format("Balance: $%.2f", balance)
        binding.tvTotalIncome.text = String.format("Total Income: $%.2f", totalIncome)
        binding.tvTotalExpenses.text = String.format("Total Expenses: $%.2f", totalExpenses)

        val categoryMap = expenses.groupBy { it.category }
            .mapValues { it.value.sumOf { transaction -> transaction.amount } }

        val entries = categoryMap.map { PieEntry(it.value.toFloat(), it.key) }
        
        val dataSet = PieDataSet(entries, "Expenses by Category").apply {
            colors = ColorTemplate.MATERIAL_COLORS.toList()
            valueTextSize = 15f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.isEnabled = true
            setEntryLabelTextSize(15f)
            animateY(1000)
            invalidate()
        }
    }

    override fun onResume() {
        super.onResume()
        setupPieChart()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 