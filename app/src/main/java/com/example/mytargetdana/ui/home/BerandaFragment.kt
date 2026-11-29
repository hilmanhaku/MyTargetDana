package com.example.mytargetdana.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.mytargetdana.MainActivity
import com.example.mytargetdana.R
import com.example.mytargetdana.databinding.FragmentBerandaBinding
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.ui.auth.LoginActivity
import com.example.mytargetdana.ui.auth.RegisterActivity
import com.example.mytargetdana.ui.target.AddEditTargetActivity
import com.example.mytargetdana.ui.target.TargetAdapter
import com.example.mytargetdana.ui.target.TargetDetailActivity
import com.example.mytargetdana.utils.CurrencyUtils
import com.example.mytargetdana.utils.DateUtils
import com.example.mytargetdana.utils.UserSessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.ListenerRegistration

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()
    private lateinit var targetAdapter: TargetAdapter
    private var targetsListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupGuestAuthCard()
        loadUserProfile()
        loadTargets()

        _binding?.ivAvatar?.setOnClickListener {
            (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_profil
        }

        _binding?.btnNewTargetHome?.setOnClickListener {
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
        _binding?.rvTargetsHome?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = targetAdapter
        }
    }

    private fun setupGuestAuthCard() {
        val sessionManager = UserSessionManager(requireContext())
        val isLoggedIn = sessionManager.isLoggedIn() || repository.isUserLoggedIn

        if (isLoggedIn) {
            _binding?.cardGuestAuth?.visibility = View.GONE
        } else {
            _binding?.cardGuestAuth?.visibility = View.VISIBLE
            _binding?.btnLoginHome?.setOnClickListener {
                startActivity(Intent(requireContext(), LoginActivity::class.java))
            }
            _binding?.btnRegisterHome?.setOnClickListener {
                startActivity(Intent(requireContext(), RegisterActivity::class.java))
            }
        }
    }

    private fun loadUserProfile() {
        val b = _binding ?: return
        val sessionManager = context?.let { UserSessionManager(it) }
        val sessionUser = sessionManager?.getUserSession()
        val uid = repository.currentUserId ?: sessionUser?.uid

        if (sessionUser != null) {
            b.tvGreeting.text = "Halo, ${sessionUser.displayName.ifEmpty { sessionUser.username }}"
            if (sessionUser.photoUrl.isNotEmpty()) {
                b.tvAvatarText.visibility = View.GONE
                Glide.with(b.ivAvatar.context).load(sessionUser.photoUrl).circleCrop().into(b.ivAvatar)
            }
        } else {
            b.tvGreeting.text = "Selamat Datang!"
        }

        if (uid != null) {
            repository.getUserProfile(uid) { user ->
                val currBinding = _binding
                if (currBinding != null && user != null) {
                    currBinding.tvGreeting.text = "Halo, ${user.displayName.ifEmpty { user.username }}"
                    if (user.photoUrl.isNotEmpty()) {
                        currBinding.tvAvatarText.visibility = View.GONE
                        Glide.with(currBinding.ivAvatar.context).load(user.photoUrl).circleCrop().into(currBinding.ivAvatar)
                    }
                }
            }
        }
    }

    private fun loadTargets() {
        val sessionUser = context?.let { UserSessionManager(it).getUserSession() }
        val uid = repository.currentUserId ?: sessionUser?.uid ?: "guest_user"

        targetsListener?.remove()
        targetsListener = repository.getTargets(uid) { targetList ->
            val b = _binding ?: return@getTargets
            targetAdapter.submitList(targetList)

            val totalCollected = targetList.sumOf { it.currentAmount }
            val activeCount = targetList.size
            val avgProgress = if (activeCount > 0) {
                targetList.map { it.progressPercentage }.average().toInt()
            } else 0

            b.tvTotalAmount.text = CurrencyUtils.formatRupiah(totalCollected)
            b.tvTotalActiveCount.text = "dari $activeCount target aktif"
            b.tvStatActiveCount.text = activeCount.toString()
            b.tvStatAvgProgress.text = "$avgProgress%"

            val nearestTarget = targetList
                .filter { DateUtils.getDaysRemaining(it.deadline) >= 0 }
                .minByOrNull { DateUtils.getDaysRemaining(it.deadline) }

            if (nearestTarget != null) {
                b.cardNearestDeadline.visibility = View.VISIBLE
                val daysLeft = DateUtils.getDaysRemaining(nearestTarget.deadline)
                b.tvNearestTitle.text = nearestTarget.title
                b.tvNearestDays.text = "$daysLeft hari lagi"
                b.progressNearest.progress = nearestTarget.progressPercentage

                if (nearestTarget.imageUrl.isNotEmpty()) {
                    b.tvNearestImgText.visibility = View.GONE
                    Glide.with(b.ivNearestImg.context)
                        .load(nearestTarget.imageUrl)
                        .into(b.ivNearestImg)
                } else {
                    b.tvNearestImgText.visibility = View.VISIBLE
                    b.ivNearestImg.setImageDrawable(null)
                }

                b.cardNearestDeadline.setOnClickListener {
                    val intent = Intent(requireContext(), TargetDetailActivity::class.java).apply {
                        putExtra("TARGET_ID", nearestTarget.id)
                    }
                    startActivity(intent)
                }
            } else {
                b.cardNearestDeadline.visibility = View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setupGuestAuthCard()
        loadUserProfile()
        loadTargets()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        targetsListener?.remove()
        _binding = null
    }
}
