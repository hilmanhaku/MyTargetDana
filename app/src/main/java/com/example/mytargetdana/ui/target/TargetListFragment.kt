package com.example.mytargetdana.ui.target

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mytargetdana.databinding.FragmentTargetListBinding
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.firestore.ListenerRegistration

class TargetListFragment : Fragment() {

    private var _binding: FragmentTargetListBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()
    private lateinit var targetAdapter: TargetAdapter
    private var targetsListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTargetListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadTargets()

        _binding?.btnNewTargetList?.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditTargetActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        targetAdapter = TargetAdapter { target ->
            val intent = Intent(requireContext(), TargetDetailActivity::class.java).apply {
                putExtra("TARGET_ID", target.id)
            }
            startActivity(intent)
        }
        _binding?.rvAllTargets?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = targetAdapter
        }
    }

    private fun loadTargets() {
        val sessionUser = context?.let { UserSessionManager(it).getUserSession() }
        val uid = repository.currentUserId ?: sessionUser?.uid ?: return

        targetsListener?.remove()
        targetsListener = repository.getTargets(uid) { targetList ->
            if (_binding != null) {
                targetAdapter.submitList(targetList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        targetsListener?.remove()
        _binding = null
    }
}
