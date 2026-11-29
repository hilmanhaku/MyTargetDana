package com.example.mytargetdana.ui.profile

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.mytargetdana.MainActivity
import com.example.mytargetdana.databinding.FragmentProfilBinding
import com.example.mytargetdana.repository.FirestoreRepository
import com.example.mytargetdana.ui.about.TentangFragment
import com.example.mytargetdana.ui.auth.LoginActivity
import com.example.mytargetdana.utils.UserSessionManager
import java.io.ByteArrayOutputStream

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val repository = FirestoreRepository()
    private var selectedPhotoUrl: String = ""

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val base64Str = uriToBase64(requireContext(), it)
            if (base64Str != null) {
                selectedPhotoUrl = base64Str
                val b = _binding ?: return@let
                b.tvProfilAvatarText.visibility = View.GONE
                Glide.with(this).load(selectedPhotoUrl).circleCrop().into(b.ivProfilAvatar)
            }
        }
    }

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap?.let {
            val base64Str = bitmapToBase64(it)
            if (base64Str != null) {
                selectedPhotoUrl = base64Str
                val b = _binding ?: return@let
                b.tvProfilAvatarText.visibility = View.GONE
                Glide.with(this).load(selectedPhotoUrl).circleCrop().into(b.ivProfilAvatar)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfile()

        binding.btnProfilGallery.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.ivProfilAvatar.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.btnProfilCamera.setOnClickListener {
            takePicture.launch(null)
        }

        binding.btnSaveProfil.setOnClickListener {
            val sessionManager = UserSessionManager(requireContext())
            val sessionUser = sessionManager.getUserSession()
            val uid = repository.currentUserId ?: sessionUser?.uid ?: "user_1"
            val displayName = binding.etProfilDisplayName.text.toString().trim()

            if (displayName.isEmpty()) {
                binding.etProfilDisplayName.error = "Nama tampilan tidak boleh kosong"
                return@setOnClickListener
            }

            sessionManager.saveUserSession(uid, binding.etProfilUsername.text.toString(), displayName, selectedPhotoUrl)

            repository.updateUserProfile(uid, displayName, selectedPhotoUrl) { _, _ ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "Profil berhasil disimpan!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnAboutApp.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(TentangFragment())
        }

        val sessionManager = UserSessionManager(requireContext())
        if (!sessionManager.isLoggedIn() && !repository.isUserLoggedIn) {
            binding.btnLogout.text = "Masuk / Daftar"
            binding.btnLogout.setOnClickListener {
                startActivity(Intent(requireContext(), LoginActivity::class.java))
            }
        } else {
            binding.btnLogout.text = "Keluar"
            binding.btnLogout.setOnClickListener {
                sessionManager.logout()
                repository.logout()
                Toast.makeText(requireContext(), "Anda telah keluar", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
        }
    }

    private fun loadProfile() {
        val sessionManager = UserSessionManager(requireContext())
        val sessionUser = sessionManager.getUserSession()
        if (sessionUser != null) {
            binding.etProfilUsername.setText(sessionUser.username)
            binding.etProfilDisplayName.setText(sessionUser.displayName)
            if (sessionUser.photoUrl.isNotEmpty()) {
                selectedPhotoUrl = sessionUser.photoUrl
                binding.tvProfilAvatarText.visibility = View.GONE
                Glide.with(this).load(selectedPhotoUrl).circleCrop().into(binding.ivProfilAvatar)
            }
        }

        val uid = repository.currentUserId ?: sessionUser?.uid ?: return
        repository.getUserProfile(uid) { user ->
            if (isAdded && user != null) {
                binding.etProfilUsername.setText(user.username)
                binding.etProfilDisplayName.setText(user.displayName)

                if (user.photoUrl.isNotEmpty()) {
                    selectedPhotoUrl = user.photoUrl
                    binding.tvProfilAvatarText.visibility = View.GONE
                    Glide.with(this).load(user.photoUrl).circleCrop().into(binding.ivProfilAvatar)
                }
            }
        }
    }

    private fun uriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            if (bitmap != null) bitmapToBase64(bitmap) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String? {
        return try {
            val scaledBitmap = scaleBitmap(bitmap, 300, 300)
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val bytes = outputStream.toByteArray()
            val base64 = Base64.encodeToString(bytes, Base64.DEFAULT)
            "data:image/jpeg;base64,$base64"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        var width = bitmap.width
        var height = bitmap.height
        if (width <= maxWidth && height <= maxHeight) return bitmap
        val bitmapRatio = width.toFloat() / height.toFloat()
        if (bitmapRatio > 1) {
            width = maxWidth
            height = (width / bitmapRatio).toInt()
        } else {
            height = maxHeight
            width = (height * bitmapRatio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
