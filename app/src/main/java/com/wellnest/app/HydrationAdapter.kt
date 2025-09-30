package com.wellnest.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ItemHydrationBinding
import java.text.SimpleDateFormat
import java.util.*

class HydrationAdapter(
    private val hydrationEntries: MutableList<HydrationEntry>
) : RecyclerView.Adapter<HydrationAdapter.HydrationViewHolder>() {

    class HydrationViewHolder(private val binding: ItemHydrationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(hydrationEntry: HydrationEntry) {
            binding.tvHydrationAmount.text = "${hydrationEntry.amount} ml"
            
            // Format time
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val time = timeFormat.format(Date(hydrationEntry.timestamp))
            binding.tvHydrationTime.text = time
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HydrationViewHolder {
        val binding = ItemHydrationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HydrationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HydrationViewHolder, position: Int) {
        holder.bind(hydrationEntries[position])
    }

    override fun getItemCount(): Int = hydrationEntries.size

    fun updateHydrationEntries(newEntries: List<HydrationEntry>) {
        hydrationEntries.clear()
        hydrationEntries.addAll(newEntries)
        notifyDataSetChanged()
    }

    fun addHydrationEntry(entry: HydrationEntry) {
        hydrationEntries.add(0, entry) // Add to top
        notifyItemInserted(0)
    }
}








