package com.example.mytargetdana.ui.target

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.mytargetdana.R
import com.example.mytargetdana.databinding.ActivityAddEditTargetBinding
import com.example.mytargetdana.model.Target
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.utils.CurrencyUtils
import com.example.mytargetdana.utils.UserSessionManager
import java.util.Calendar

class AddEditTargetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTargetBinding
    private val repository = FirestoreRepository()

    private var targetId: String? = null
    private var selectedCategory: String = "Lainnya"
    private var selectedColorHex: String = "#007A78"
    private var selectedDeadline: String = ""
    private var selectedImageUrl: String = ""
    private var selectedSavingsPlanFrequency: String = "Mingguan"

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUrl = it.toString()
            binding.tvImgPlaceholder.visibility = View.GONE
            Glide.with(this).load(selectedImageUrl).into(binding.ivFormTarget)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTargetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetId = intent.getStringExtra("TARGET_ID")

        setupViews()
        if (targetId != null) {
            binding.tvFormTitle.text = "Edit Target"
            loadExistingTarget(targetId!!)
        }
    }

    private fun setupViews() {
        binding.btnCancel.setOnClickListener { finish() }

        binding.btnGallery.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.btnCamera.setOnClickListener {
            showImageUrlDialog()
        }

        binding.ivFormTarget.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.etTargetDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedDeadline = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                    binding.etTargetDeadline.setText(selectedDeadline)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        binding.cgCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chipId = checkedIds[0]
                selectedCategory = when (chipId) {
                    R.id.chipPendidikan -> "Pendidikan"
                    R.id.chipLiburan -> "Liburan"
                    R.id.chipGadget -> "Gadget"
                    R.id.chipRumah -> "Rumah"
                    R.id.chipKendaraan -> "Kendaraan"
                    R.id.chipDarurat -> "Darurat"
                    R.id.chipPernikahan -> "Pernikahan"
                    R.id.chipHaji -> "Haji"
                    else -> "Lainnya"
                }
            }
        }

        binding.cgPlanFrequency.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chipId = checkedIds[0]
                selectedSavingsPlanFrequency = when (chipId) {
                    R.id.chipPlanHarian -> "Harian"
                    R.id.chipPlanMingguan -> "Mingguan"
                    R.id.chipPlanBulanan -> "Bulanan"
                    else -> "Mingguan"
                }
            }
        }

        binding.colorTeal.setOnClickListener { selectedColorHex = "#007A78"; highlightColor(it) }
        binding.colorBlue.setOnClickListener { selectedColorHex = "#2563EB"; highlightColor(it) }
        binding.colorPurple.setOnClickListener { selectedColorHex = "#7C3AED"; highlightColor(it) }
        binding.colorOrange.setOnClickListener { selectedColorHex = "#C2410C"; highlightColor(it) }
        binding.colorPink.setOnClickListener { selectedColorHex = "#BE123C"; highlightColor(it) }

        binding.btnSaveTarget.setOnClickListener {
            saveTarget()
        }
    }

    private fun showImageUrlDialog() {
        val input = EditText(this).apply {
            hint = "https://example.com/gambar.jpg"
            setText(selectedImageUrl)
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("Masukkan URL Gambar Barang")
            .setView(input)
            .setPositiveButton("Gunakan") { _, _ ->
                val url = input.text.toString().trim()
                if (url.isNotEmpty()) {
                    selectedImageUrl = url
                    binding.tvImgPlaceholder.visibility = View.GONE
                    Glide.with(this).load(selectedImageUrl).into(binding.ivFormTarget)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun highlightColor(selectedView: View) {
        val views = listOf(binding.colorTeal, binding.colorBlue, binding.colorPurple, binding.colorOrange, binding.colorPink)
        views.forEach { v ->
            v.alpha = if (v == selectedView) 1.0f else 0.4f
        }
    }

    private fun loadExistingTarget(id: String) {
        repository.getTargetById(id) { target ->
            if (target != null) {
                binding.etTargetTitle.setText(target.title)
                binding.etTargetAmount.setText(target.targetAmount.toLong().toString())
                binding.etTargetDeadline.setText(target.deadline)
                selectedDeadline = target.deadline
                selectedCategory = target.category
                selectedColorHex = target.colorHex
                selectedImageUrl = target.imageUrl
                selectedSavingsPlanFrequency = target.savingsPlanFrequency

                when (target.savingsPlanFrequency) {
                    "Harian" -> binding.chipPlanHarian.isChecked = true
                    "Mingguan" -> binding.chipPlanMingguan.isChecked = true
                    "Bulanan" -> binding.chipPlanBulanan.isChecked = true
                }

                if (target.savingsPlanAmount > 0) {
                    binding.etSavingsPlanAmount.setText(target.savingsPlanAmount.toLong().toString())
                }

                if (target.imageUrl.isNotEmpty()) {
                    binding.tvImgPlaceholder.visibility = View.GONE
                    Glide.with(this).load(target.imageUrl).into(binding.ivFormTarget)
                }
                binding.switchReminder.isChecked = target.reminderActive
            }
        }
    }

    private fun saveTarget() {
        val title = binding.etTargetTitle.text.toString().trim()
        val amountText = binding.etTargetAmount.text.toString().trim()
        val deadline = binding.etTargetDeadline.text.toString().trim()
        val savingsPlanAmountText = binding.etSavingsPlanAmount.text.toString().trim()

        if (title.isEmpty()) {
            binding.etTargetTitle.error = "Nama target tidak boleh kosong"
            return
        }

        val targetAmount = CurrencyUtils.parseRupiahToDouble(amountText)
        if (targetAmount <= 0) {
            binding.etTargetAmount.error = "Nominal target harus lebih dari 0"
            return
        }

        if (deadline.isEmpty()) {
            binding.etTargetDeadline.error = "Deadline harus dipilih"
            return
        }

        val savingsPlanAmount = CurrencyUtils.parseRupiahToDouble(savingsPlanAmountText)

        val sessionUser = UserSessionManager(this).getUserSession()
        val uid = repository.currentUserId ?: sessionUser?.uid ?: return

        val target = Target(
            id = targetId ?: "",
            userId = uid,
            title = title,
            targetAmount = targetAmount,
            currentAmount = 0.0,
            deadline = deadline,
            category = selectedCategory,
            colorHex = selectedColorHex,
            imageUrl = selectedImageUrl,
            savingsPlanFrequency = selectedSavingsPlanFrequency,
            savingsPlanAmount = savingsPlanAmount,
            reminderFrequency = selectedSavingsPlanFrequency,
            reminderActive = binding.switchReminder.isChecked
        )

        if (targetId == null) {
            repository.addTarget(target) { success, msg ->
                if (success) {
                    Toast.makeText(this, "Target berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Gagal: $msg", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            repository.updateTarget(target) { success, msg ->
                if (success) {
                    Toast.makeText(this, "Target berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Gagal: $msg", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
