package com.example.mytargetdana.ui.target

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mytargetdana.databinding.ItemTargetHomeBinding
import com.example.mytargetdana.model.Target
import com.example.mytargetdana.utils.CurrencyUtils

class TargetAdapter(
    private val onItemClick: (Target) -> Unit
) : ListAdapter<Target, TargetAdapter.TargetViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TargetViewHolder {
        val binding = ItemTargetHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TargetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TargetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TargetViewHolder(private val binding: ItemTargetHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(target: Target) {
            binding.tvTargetTitle.text = target.title
            binding.tvPercentage.text = "${target.progressPercentage}%"
            binding.tvAmounts.text = "${CurrencyUtils.formatRupiah(target.currentAmount)} / ${CurrencyUtils.formatRupiah(target.targetAmount)}"
            binding.progressBar.progress = target.progressPercentage

            if (target.colorHex.isNotEmpty()) {
                try {
                    val color = Color.parseColor(target.colorHex)
                    binding.progressBar.setIndicatorColor(color)
                } catch (e: Exception) {
                    // default color
                }
            }

            if (target.imageUrl.isNotEmpty()) {
                binding.tvImagePlaceholder.visibility = View.GONE
                Glide.with(binding.root.context)
                    .load(target.imageUrl)
                    .into(binding.ivTarget)
            } else {
                binding.tvImagePlaceholder.visibility = View.VISIBLE
            }

            binding.root.setOnClickListener {
                onItemClick(target)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Target>() {
        override fun areItemsTheSame(oldItem: Target, newItem: Target): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Target, newItem: Target): Boolean = oldItem == newItem
    }
}
