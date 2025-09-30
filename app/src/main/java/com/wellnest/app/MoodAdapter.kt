package com.wellnest.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ItemMoodBinding

class MoodAdapter(
    private val moodEntries: MutableList<MoodEntry>
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(private val binding: ItemMoodBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(moodEntry: MoodEntry) {
            binding.tvMoodEmoji.text = moodEntry.emoji
            binding.tvMoodType.text = moodEntry.moodType
            binding.tvMoodNote.text = moodEntry.note.ifEmpty { "No note added" }
            binding.tvMoodDate.text = moodEntry.date
            binding.tvMoodTime.text = moodEntry.time
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val binding = ItemMoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size

    fun updateMoodEntries(newMoodEntries: List<MoodEntry>) {
        moodEntries.clear()
        moodEntries.addAll(newMoodEntries)
        notifyDataSetChanged()
    }

    fun addMoodEntry(moodEntry: MoodEntry) {
        moodEntries.add(0, moodEntry) // Add to top
        notifyItemInserted(0)
    }
}








