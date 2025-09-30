package com.wellnest.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProgressTrackingAdapter(
    private val progressItems: MutableList<ProgressItem>
) : RecyclerView.Adapter<ProgressTrackingAdapter.ProgressViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_progress_tracking, parent, false)
        return ProgressViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
        val progressItem = progressItems[position]
        holder.bind(progressItem)
    }

    override fun getItemCount(): Int = progressItems.size

    fun updateProgress(newProgress: List<ProgressItem>) {
        progressItems.clear()
        progressItems.addAll(newProgress)
        notifyDataSetChanged()
    }

    class ProgressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val valueTextView: TextView = itemView.findViewById(R.id.tvValue)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)

        fun bind(progressItem: ProgressItem) {
            dateTextView.text = progressItem.date
            valueTextView.text = "${progressItem.value}${progressItem.unit}"
            
            // Set progress bar (assuming max value of 3000ml for daily hydration)
            val maxValue = 3000
            val progress = ((progressItem.value.toFloat() / maxValue) * 100).toInt().coerceAtMost(100)
            progressBar.progress = progress
        }
    }
}





