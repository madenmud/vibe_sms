package com.smsforwarder.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smsforwarder.app.R
import com.smsforwarder.app.data.SmsLog
import java.text.SimpleDateFormat
import java.util.*

class LogAdapter : ListAdapter<SmsLog, LogAdapter.ViewHolder>(LogDiffCallback()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textSender: TextView = view.findViewById(R.id.text_sender)
        val textBody: TextView = view.findViewById(R.id.text_body)
        val textTarget: TextView = view.findViewById(R.id.text_target)
        val textTime: TextView = view.findViewById(R.id.text_time)
        val imageStatus: ImageView = view.findViewById(R.id.image_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = getItem(position)
        val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
        
        holder.textSender.text = "From: ${log.sender}"
        holder.textBody.text = log.body
        holder.textTarget.text = "To: ${log.targetNumber}"
        holder.textTime.text = dateFormat.format(Date(log.timestamp))
        
        if (log.success) {
            holder.imageStatus.setImageResource(android.R.drawable.presence_online)
        } else {
            holder.imageStatus.setImageResource(android.R.drawable.presence_busy)
        }
    }

    class LogDiffCallback : DiffUtil.ItemCallback<SmsLog>() {
        override fun areItemsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
            return oldItem == newItem
        }
    }
}