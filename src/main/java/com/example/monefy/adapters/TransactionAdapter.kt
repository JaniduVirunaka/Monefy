package com.example.monefy.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.monefy.ui.transactions.EditTransactionActivity
import com.example.monefy.R
import com.example.monefy.database.DatabaseHelper
import com.example.monefy.models.Transaction
import java.text.SimpleDateFormat
import java.util.Locale

class TransactionAdapter(
    private val context: Context,
    private var transactions: List<Transaction>,
    private val onTransactionDeleted: () -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleTextView: TextView = view.findViewById(R.id.tvTitle)
        val amountTextView: TextView = view.findViewById(R.id.tvAmount)
        val categoryTextView: TextView = view.findViewById(R.id.tvCategory)
        val dateTextView: TextView = view.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        holder.titleTextView.text = transaction.title
        holder.amountTextView.text = String.format("$%.2f", transaction.amount)
        holder.categoryTextView.text = transaction.category
        holder.dateTextView.text = dateFormat.format(transaction.date)

        // Handle editing if an edit button is added in the layout
        holder.itemView.setOnClickListener {
            val intent = Intent(context, EditTransactionActivity::class.java).apply {
                putExtra("transaction_id", transaction.id)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = transactions.size

    fun updateTransactions(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}
