package com.example.mytargetdana.ui.deposit

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mytargetdana.databinding.FragmentSetoranBinding
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.utils.CurrencyUtils
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.firestore.ListenerRegistration

class SetoranFragment : Fragment() {

    private var _binding: FragmentSetoranBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()
    private lateinit var depositAdapter: DepositAdapter
    private var depositsListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSetoranBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadDeposits()
    }

    private fun setupRecyclerView() {
        depositAdapter = DepositAdapter { deposit ->
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus Setoran")
                .setMessage("Apakah Anda yakin ingin menghapus setoran sebesar ${CurrencyUtils.formatRupiah(deposit.amount)}?")
                .setPositiveButton("Hapus") { _, _ ->
                    repository.deleteDeposit(deposit.id, deposit.targetId, deposit.amount) { success, msg ->
                        if (success) {
                            Toast.makeText(requireContext(), "Setoran dihapus", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Gagal: $msg", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        _binding?.rvAllDeposits?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = depositAdapter
        }
    }

    private fun loadDeposits() {
        val sessionUser = context?.let { UserSessionManager(it).getUserSession() }
        val uid = repository.currentUserId ?: sessionUser?.uid ?: return

        depositsListener?.remove()
        depositsListener = repository.getAllDeposits(uid) { depositList ->
            if (_binding != null) {
                depositAdapter.submitList(depositList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        depositsListener?.remove()
        _binding = null
    }
}
