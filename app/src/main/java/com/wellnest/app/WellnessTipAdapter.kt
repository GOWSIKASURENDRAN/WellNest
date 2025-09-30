package com.wellnest.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ItemWellnessTipBinding

class WellnessTipAdapter(
    private val tips: List<WellnessTip>,
    private val onTipClick: (WellnessTip) -> Unit
) : RecyclerView.Adapter<WellnessTipAdapter.WellnessTipViewHolder>() {
    
    class WellnessTipViewHolder(val binding: ItemWellnessTipBinding) : RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WellnessTipViewHolder {
        val binding = ItemWellnessTipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WellnessTipViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: WellnessTipViewHolder, position: Int) {
        val tip = tips[position]
        
        holder.binding.apply {
            tvTipTitle.text = tip.title
            tvTipDescription.text = tip.description
            tvTipCategory.text = tip.category
            
            if (tip.isFavorite) {
                ivFavorite.setImageResource(R.drawable.ic_favorite_filled)
            } else {
                ivFavorite.setImageResource(R.drawable.ic_favorite_border)
            }
            
            root.setOnClickListener {
                onTipClick(tip)
            }
        }
    }
    
    override fun getItemCount() = tips.size
}

