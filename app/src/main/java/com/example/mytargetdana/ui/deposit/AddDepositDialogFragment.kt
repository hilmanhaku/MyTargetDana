package com.example.mytargetdana.ui.deposit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.mytargetdana.databinding.DialogAddDepositBinding
import com.example.mytargetdana.model.Deposit
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.utils.CurrencyUtils
import com.example.mytargetdana.utils.DateUtils
import com.example.mytargetdana.utils.UserSessionManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddDepositDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogAddDepositBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()

    var onDepositAdded: (() -> Unit)? = null

    private var targetId: String = ""
    private var targetTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetId = arguments?.getString(ARG_TARGET_ID) ?: ""
        targetTitle = arguments?.getString(ARG_TARGET_TITLE) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddDepositBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTargetNameDialog.text = "Target: $targetTitle"

        binding.btnSubmitDeposit.setOnClickListener {
            val amountText = binding.etDepositAmount.text.toString().trim()
            val note = binding.etDepositNote.text.toString().trim()

            val amount = CurrencyUtils.parseRupiahToDouble(amountText)
            if (amount <= 0) {
                binding.etDepositAmount.error = "Masukkan nominal setoran yang valid"
                return@setOnClickListener
            }

            val sessionUser = context?.let { UserSessionManager(it).getUserSession() }
            val uid = repository.currentUserId ?: sessionUser?.uid ?: return@setOnClickListener

            val deposit = Deposit(
                targetId = targetId,
                targetTitle = targetTitle,
                userId = uid,
                amount = amount,
                date = DateUtils.getCurrentDateFormatted(),
                note = note
            )

            repository.addDeposit(deposit) { success, msg ->
                if (success) {
                    Toast.makeText(requireContext(), "Setoran berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    onDepositAdded?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Gagal: $msg", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TARGET_ID = "ARG_TARGET_ID"
        private const val ARG_TARGET_TITLE = "ARG_TARGET_TITLE"

        fun newInstance(targetId: String, targetTitle: String): AddDepositDialogFragment {
            val fragment = AddDepositDialogFragment()
            val args = Bundle().apply {
                putString(ARG_TARGET_ID, targetId)
                putString(ARG_TARGET_TITLE, targetTitle)
            }
            fragment.arguments = args
            return fragment
        }
    }
}
