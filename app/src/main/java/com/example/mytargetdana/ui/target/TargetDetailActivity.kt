package com.example.mytargetdana.ui.target

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.mytargetdana.databinding.ActivityTargetDetailBinding
import com.example.mytargetdana.model.Target
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.ui.deposit.AddDepositDialogFragment
import com.example.mytargetdana.ui.deposit.DepositAdapter
import com.example.mytargetdana.utils.CurrencyUtils
import com.example.mytargetdana.utils.DateUtils
import com.google.firebase.firestore.ListenerRegistration

class TargetDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTargetDetailBinding
    private val repository = FirestoreRepository()
    private lateinit var depositAdapter: DepositAdapter

    private var targetId: String = ""
    private var currentTarget: Target? = null
    private var depositsListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTargetDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetId = intent.getStringExtra("TARGET_ID") ?: ""
        if (targetId.isEmpty()) {
            finish()
            return
        }

        setupRecyclerView()
        setupListeners()
        loadTargetDetails()
        loadDeposits()
    }

    private fun setupRecyclerView() {
        depositAdapter = DepositAdapter { deposit ->
            AlertDialog.Builder(this)
                .setTitle("Hapus Setoran")
                .setMessage("Apakah Anda yakin ingin menghapus setoran sebesar ${CurrencyUtils.formatRupiah(deposit.amount)}?")
                .setPositiveButton("Hapus") { _, _ ->
                    repository.deleteDeposit(deposit.id, deposit.targetId, deposit.amount) { success, msg ->
                        if (success) {
                            Toast.makeText(this, "Setoran dihapus", Toast.LENGTH_SHORT).show()
                            loadTargetDetails()
                        } else {
                            Toast.makeText(this, "Gagal: $msg", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.rvDeposits.apply {
            layoutManager = LinearLayoutManager(this@TargetDetailActivity)
            adapter = depositAdapter
        }
    }

    private fun setupListeners() {
        binding.btnBackDetail.setOnClickListener { finish() }

        binding.btnEditDetail.setOnClickListener {
            val intent = Intent(this, AddEditTargetActivity::class.java).apply {
                putExtra("TARGET_ID", targetId)
            }
            startActivity(intent)
        }

        binding.ivDetailTarget.setOnClickListener {
            val intent = Intent(this, AddEditTargetActivity::class.java).apply {
                putExtra("TARGET_ID", targetId)
            }
            startActivity(intent)
        }

        binding.btnDeleteDetail.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Target")
                .setMessage("Apakah Anda yakin ingin menghapus target '${currentTarget?.title}'?")
                .setPositiveButton("Hapus") { _, _ ->
                    repository.deleteTarget(targetId) { success, msg ->
                        if (success) {
                            Toast.makeText(this, "Target berhasil dihapus", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, "Gagal menghapus: $msg", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.btnAddDepositDetail.setOnClickListener {
            val dialog = AddDepositDialogFragment.newInstance(targetId, currentTarget?.title ?: "")
            dialog.onDepositAdded = {
                loadTargetDetails()
            }
            dialog.show(supportFragmentManager, "AddDepositDialog")
        }
    }

    private fun loadTargetDetails() {
        repository.getTargetById(targetId) { target ->
            if (target == null) {
                finish()
                return@getTargetById
            }
            currentTarget = target
            binding.tvDetailTitle.text = target.title
            binding.tvDetailCategoryDeadline.text = "Kategori ${target.category} · Deadline ${DateUtils.formatDateForDisplay(target.deadline)}"

            binding.tvCurrentSavedAmount.text = CurrencyUtils.formatRupiah(target.currentAmount)
            binding.tvTargetGoalAmount.text = "dari ${CurrencyUtils.formatRupiah(target.targetAmount)}"
            binding.progressDetail.progress = target.progressPercentage

            binding.tvPercentageReached.text = "${target.progressPercentage}% tercapai"
            binding.tvRemainingAmount.text = "Sisa ${CurrencyUtils.formatRupiah(target.remainingAmount)}"

            // Prediction
            val remaining = target.remainingAmount
            val planAmount = if (target.savingsPlanAmount > 0) target.savingsPlanAmount else (if (target.targetAmount > 0) target.targetAmount / 10 else 1000000.0)
            val planFreq = target.savingsPlanFrequency.ifEmpty { "Mingguan" }
            val predicted = DateUtils.predictCompletionDate(remaining, planAmount, planFreq)
            binding.tvPredictedMonth.text = predicted
            binding.tvPredictionHint.text = "Jika menyetor ${CurrencyUtils.formatRupiah(planAmount)} per ${planFreq.lowercase()}. Aman sebelum deadline."

            if (target.imageUrl.isNotEmpty()) {
                binding.tvDetailImgText.visibility = View.GONE
                Glide.with(binding.ivDetailTarget.context)
                    .load(target.imageUrl)
                    .centerCrop()
                    .into(binding.ivDetailTarget)
            } else {
                binding.tvDetailImgText.visibility = View.VISIBLE
                binding.ivDetailTarget.setImageDrawable(null)
            }
        }
    }

    private fun loadDeposits() {
        depositsListener?.remove()
        depositsListener = repository.getDepositsByTarget(targetId) { depositList ->
            depositAdapter.submitList(depositList)
            binding.tvDepositCount.text = "${depositList.size} setoran"
        }
    }

    override fun onResume() {
        super.onResume()
        loadTargetDetails()
    }

    override fun onDestroy() {
        super.onDestroy()
        depositsListener?.remove()
    }
}
