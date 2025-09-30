package com.wellnest.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ItemBadgeBinding

class AchievementAdapter(
    private val achievements: List<Achievement>
) : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {
    
    class AchievementViewHolder(val binding: ItemBadgeBinding) : RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val binding = ItemBadgeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AchievementViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        val achievement = achievements[position]
        
        holder.binding.apply {
            ivBadgeIcon.setImageResource(achievement.iconRes)
            tvBadgeTitle.text = achievement.title
            tvBadgeDescription.text = achievement.description
            progressBarBadge.progress = achievement.progress
            
            if (achievement.isUnlocked) {
                ivBadgeIcon.alpha = 1f
                tvBadgeTitle.alpha = 1f
                tvBadgeDescription.alpha = 1f
                progressBarBadge.visibility = android.view.View.GONE
            } else {
                ivBadgeIcon.alpha = 0.5f
                tvBadgeTitle.alpha = 0.7f
                tvBadgeDescription.alpha = 0.7f
                progressBarBadge.visibility = android.view.View.VISIBLE
            }
        }
    }
    
    override fun getItemCount() = achievements.size
}

