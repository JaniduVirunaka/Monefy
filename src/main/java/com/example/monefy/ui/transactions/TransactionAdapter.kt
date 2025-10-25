package com.example.monefy.ui.transactions

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monefy.databinding.ItemTransactionBinding
import com.example.monefy.models.Transaction
import java.text.SimpleDateFormat
import java.util.Locale

class TransactionAdapter(
    private val context: Context,
    private var transactions: List<Transaction> = emptyList(),
    private val onDelete: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    fun updateTransactions(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(transactions[position])
    }

    override fun getItemCount() = transactions.size

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.apply {
                tvTitle.text = transaction.title
                tvAmount.text = String.format("$%.2f", transaction.amount)
                tvCategory.text = transaction.category
                
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                tvDate.text = dateFormat.format(transaction.date)

                // Set color based on transaction type
                val colorRes = if (transaction.type == "income") {
                    android.R.color.holo_green_dark
                } else {
                    android.R.color.holo_red_dark
                }
                tvAmount.setTextColor(context.getColor(colorRes))

                // Set up click listeners
                editButton.setOnClickListener {
                    val intent = Intent(context, EditTransactionActivity::class.java).apply {
                        putExtra("transaction_id", transaction.id)
                    }
                    context.startActivity(intent)
                }

                deleteButton.setOnClickListener {
                    onDelete(transaction)
                }
            }
        }
    }
} 