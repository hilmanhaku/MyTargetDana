package com.example.mytargetdana.ui.deposit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mytargetdana.databinding.ItemDepositBinding
import com.example.mytargetdana.model.Deposit
import com.example.mytargetdana.utils.CurrencyUtils

class DepositAdapter(
    private val onDeleteClick: (Deposit) -> Unit
) : ListAdapter<Deposit, DepositAdapter.DepositViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DepositViewHolder {
        val binding = ItemDepositBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DepositViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DepositViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DepositViewHolder(private val binding: ItemDepositBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(deposit: Deposit) {
            binding.tvDepositAmount.text = CurrencyUtils.formatRupiah(deposit.amount)
            val noteText = if (deposit.note.isNotEmpty()) " · ${deposit.note}" else ""
            val targetText = if (deposit.targetTitle.isNotEmpty()) "${deposit.targetTitle} · " else ""
            binding.tvDepositDetail.text = "$targetText${deposit.date}$noteText"

            binding.tvEditDeposit.setOnClickListener {
                onDeleteClick(deposit)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Deposit>() {
        override fun areItemsTheSame(oldItem: Deposit, newItem: Deposit): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Deposit, newItem: Deposit): Boolean = oldItem == newItem
    }
}
