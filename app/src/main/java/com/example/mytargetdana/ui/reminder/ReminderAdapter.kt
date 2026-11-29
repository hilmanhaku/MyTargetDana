package com.example.mytargetdana.ui.reminder

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mytargetdana.R
import com.example.mytargetdana.databinding.ItemReminderBinding
import com.example.mytargetdana.model.Target

class ReminderAdapter(
    private val onFrequencyChanged: (Target, String) -> Unit
) : ListAdapter<Target, ReminderAdapter.ReminderViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReminderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReminderViewHolder(private val binding: ItemReminderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(target: Target) {
            binding.tvReminderTargetTitle.text = target.title
            
            val selectedFreq = target.reminderFrequency
            updateButtonStyles(selectedFreq)

            when (selectedFreq) {
                "Harian" -> binding.tvScheduleDescription.text = "Setiap hari, pukul 08.00"
                "Mingguan" -> binding.tvScheduleDescription.text = "Setiap Senin, pukul 19.00"
                "Bulanan" -> binding.tvScheduleDescription.text = "Setiap tanggal 1, pukul 08.00"
                else -> binding.tvScheduleDescription.text = "Pengingat dinonaktifkan"
            }

            binding.btnHarian.setOnClickListener { onFrequencyChanged(target, "Harian") }
            binding.btnMingguan.setOnClickListener { onFrequencyChanged(target, "Mingguan") }
            binding.btnBulanan.setOnClickListener { onFrequencyChanged(target, "Bulanan") }
        }

        private fun updateButtonStyles(selectedFreq: String) {
            val tealColor = ContextCompat.getColor(binding.root.context, R.color.primary_teal)
            val whiteColor = ContextCompat.getColor(binding.root.context, R.color.white)
            val textPrimary = ContextCompat.getColor(binding.root.context, R.color.text_primary)

            // Harian
            if (selectedFreq == "Harian") {
                binding.btnHarian.backgroundTintList = ColorStateList.valueOf(tealColor)
                binding.btnHarian.setTextColor(whiteColor)
            } else {
                binding.btnHarian.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                binding.btnHarian.setTextColor(textPrimary)
            }

            // Mingguan
            if (selectedFreq == "Mingguan") {
                binding.btnMingguan.backgroundTintList = ColorStateList.valueOf(tealColor)
                binding.btnMingguan.setTextColor(whiteColor)
            } else {
                binding.btnMingguan.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                binding.btnMingguan.setTextColor(textPrimary)
            }

            // Bulanan
            if (selectedFreq == "Bulanan") {
                binding.btnBulanan.backgroundTintList = ColorStateList.valueOf(tealColor)
                binding.btnBulanan.setTextColor(whiteColor)
            } else {
                binding.btnBulanan.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                binding.btnBulanan.setTextColor(textPrimary)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Target>() {
        override fun areItemsTheSame(oldItem: Target, newItem: Target): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Target, newItem: Target): Boolean = oldItem == newItem
    }
}
