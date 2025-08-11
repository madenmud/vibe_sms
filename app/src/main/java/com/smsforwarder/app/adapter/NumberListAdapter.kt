package com.smsforwarder.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smsforwarder.app.R

class NumberListAdapter(
    private var numbers: MutableList<String>,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<NumberListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textNumber: TextView = view.findViewById(R.id.text_number)
        val buttonDelete: ImageButton = view.findViewById(R.id.button_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_number, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val number = numbers[position]
        holder.textNumber.text = number
        holder.buttonDelete.setOnClickListener {
            onDelete(number)
        }
    }

    override fun getItemCount() = numbers.size

    fun updateNumbers(newNumbers: List<String>) {
        numbers.clear()
        numbers.addAll(newNumbers)
        notifyDataSetChanged()
    }
}