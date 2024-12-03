package com.example.petcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class FeedingLogAdapter(private var feedingLogs: List<FeedingLog>) :
    RecyclerView.Adapter<FeedingLogAdapter.FeedingLogViewHolder>() {

    class FeedingLogViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewPetName: TextView = view.findViewById(R.id.textViewPetName)
        val textViewTimestamp: TextView = view.findViewById(R.id.textViewTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedingLogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feeding_log, parent, false)
        return FeedingLogViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeedingLogViewHolder, position: Int) {
        val log = feedingLogs[position]

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = Date(log.timestamp)

        holder.textViewPetName.text = "Pet: ${log.petName}"
        holder.textViewTimestamp.text = "Time: ${dateFormat.format(date)}"
    }

    override fun getItemCount() = feedingLogs.size

    fun getFeedingLogAt(position: Int): FeedingLog {
        return feedingLogs[position]
    }

    fun updateFeedingLogs(newFeedingLogs: List<FeedingLog>) {
        feedingLogs = newFeedingLogs
        notifyDataSetChanged()
    }
}
