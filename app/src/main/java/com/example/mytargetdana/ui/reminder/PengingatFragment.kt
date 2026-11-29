package com.example.mytargetdana.ui.reminder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mytargetdana.databinding.FragmentPengingatBinding
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.utils.NotificationUtils
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.firestore.ListenerRegistration

class PengingatFragment : Fragment() {

    private var _binding: FragmentPengingatBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()
    private lateinit var reminderAdapter: ReminderAdapter
    private var targetsListener: ListenerRegistration? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(requireContext(), "Izin notifikasi HP diberikan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPengingatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkNotificationPermission()
        setupRecyclerView()
        loadTargets()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun setupRecyclerView() {
        reminderAdapter = ReminderAdapter { target, newFreq ->
            repository.updateTargetReminder(target.id, newFreq, target.reminderActive) { success, msg ->
                if (success) {
                    Toast.makeText(requireContext(), "Pengingat ${target.title} diubah ke $newFreq", Toast.LENGTH_SHORT).show()
                    // Integrated with phone notification system
                    NotificationUtils.showReminderNotification(requireContext(), target.title, newFreq)
                } else {
                    Toast.makeText(requireContext(), "Gagal: $msg", Toast.LENGTH_SHORT).show()
                }
            }
        }

        _binding?.rvReminders?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reminderAdapter
        }
    }

    private fun loadTargets() {
        val sessionUser = context?.let { UserSessionManager(it).getUserSession() }
        val uid = repository.currentUserId ?: sessionUser?.uid ?: return

        targetsListener?.remove()
        targetsListener = repository.getTargets(uid) { targetList ->
            if (_binding != null) {
                reminderAdapter.submitList(targetList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        targetsListener?.remove()
        _binding = null
    }
}
