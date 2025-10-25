package com.example.monefy

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.databinding.FragmentSettingsBinding
import com.example.monefy.models.Transaction
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferences = requireContext().getSharedPreferences("MonefyPrefs", 0)
        databaseHelper = DatabaseHelper(requireContext())

        binding.btnLogout.setOnClickListener {
            val intent = Intent(requireContext(), PasscodeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        binding.btnChangePasscode.setOnClickListener {
            showChangePasscodeDialog()
        }

        binding.btnExportData.setOnClickListener {
            exportData()
        }
    }

    private fun exportData() {
        try {
            // Get all transactions
            val transactions = databaseHelper.getAllTransactions()
            
            // Create filename with timestamp
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Monefy_Export_$timestamp.csv"
            
            // Create file in Downloads directory
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val exportFile = File(downloadsDir, fileName)
            
            // Write data to CSV file
            FileWriter(exportFile).use { writer ->
                // Write CSV header
                writer.write("ID,Title,Amount,Category,Date,Type\n")
                
                // Write transaction data
                transactions.forEach { transaction ->
                    writer.write("${transaction.id}," +
                            "${transaction.title}," +
                            "${transaction.amount}," +
                            "${transaction.category}," +
                            "${transaction.date}," +
                            "${transaction.type}\n")
                }
            }
            
            // Show success message
            Toast.makeText(requireContext(), "Data exported to $fileName", Toast.LENGTH_LONG).show()
            
            // Share the file
            val fileUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                exportFile
            )
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            startActivity(Intent.createChooser(shareIntent, "Share Export File"))
            
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error exporting data: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showChangePasscodeDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_passcode, null)
        val etCurrentPasscode = dialogView.findViewById<EditText>(R.id.etCurrentPasscode)
        val etNewPasscode = dialogView.findViewById<EditText>(R.id.etNewPasscode)
        val etConfirmPasscode = dialogView.findViewById<EditText>(R.id.etConfirmPasscode)

        AlertDialog.Builder(requireContext())
            .setTitle("Change Passcode")
            .setView(dialogView)
            .setPositiveButton("Change") { _, _ ->
                val currentPasscode = etCurrentPasscode.text.toString()
                val newPasscode = etNewPasscode.text.toString()
                val confirmPasscode = etConfirmPasscode.text.toString()
                val savedPasscode = sharedPreferences.getString("Passcode", "1234")

                if (currentPasscode != savedPasscode) {
                    Toast.makeText(requireContext(), "Current passcode is incorrect", Toast.LENGTH_SHORT).show()
                } else if (newPasscode.length != 4) {
                    Toast.makeText(requireContext(), "New passcode must be 4 digits", Toast.LENGTH_SHORT).show()
                } else if (newPasscode != confirmPasscode) {
                    Toast.makeText(requireContext(), "New passcodes do not match", Toast.LENGTH_SHORT).show()
                } else {
                    // Save new passcode
                    sharedPreferences.edit().putString("Passcode", newPasscode).apply()
                    Toast.makeText(requireContext(), "Passcode changed successfully", Toast.LENGTH_SHORT).show()
                    
                    // Logout and redirect to PasscodeActivity
                    val intent = Intent(requireContext(), PasscodeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 