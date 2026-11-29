package com.example.mytargetdana.ui.about

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mytargetdana.databinding.ItemDeveloperBinding

data class DeveloperItem(
    val name: String,
    val role: String,
    val photoResId: Int
)

class DeveloperAdapter(
    private val devList: List<DeveloperItem>
) : RecyclerView.Adapter<DeveloperAdapter.DevViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DevViewHolder {
        val binding = ItemDeveloperBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DevViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DevViewHolder, position: Int) {
        holder.bind(devList[position])
    }

    override fun getItemCount(): Int = devList.size

    inner class DevViewHolder(private val binding: ItemDeveloperBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(dev: DeveloperItem) {
            binding.tvDevName.text = dev.name
            binding.tvDevRole.text = dev.role

            if (dev.photoResId != 0) {
                binding.ivDevPhoto.setImageResource(dev.photoResId)
            }
        }
    }
}
