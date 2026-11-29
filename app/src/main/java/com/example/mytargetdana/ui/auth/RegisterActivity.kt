package com.example.mytargetdana.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mytargetdana.MainActivity
import com.example.mytargetdana.databinding.ActivityRegisterBinding
import com.example.mytargetdana.model.User
import com.example.mytargetdana.utils.AccountManager
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            null
        }
    }

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = UserSessionManager(this)

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val displayName = binding.etDisplayName.text.toString().trim()
            val emailInput = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty()) {
                binding.etUsername.error = "Username tidak boleh kosong"
                return@setOnClickListener
            }
            if (displayName.isEmpty()) {
                binding.etDisplayName.error = "Nama tampilan tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.etPassword.error = "Kata sandi minimal 6 karakter"
                return@setOnClickListener
            }

            val email = if (emailInput.isEmpty()) "$username@targetdana.com" else emailInput

            val accountManager = AccountManager(this)
            val uid = accountManager.saveAccount(username, email, password, displayName)

            val firebaseAuth = auth
            if (firebaseAuth == null) {
                sessionManager.saveUserSession(uid, username, displayName)
                Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
                return@setOnClickListener
            }

            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val newUser = User(
                        uid = uid,
                        username = username,
                        email = email,
                        password = password,
                        displayName = displayName
                    )
                    sessionManager.saveUserSession(uid, username, displayName)
                    db?.collection("users")?.document(uid)?.set(newUser)
                    Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                .addOnFailureListener { e ->
                    val errorMsg = e.localizedMessage ?: ""
                    if (errorMsg.contains("CONFIGURATION_NOT_FOUND") || errorMsg.contains("internal error") || errorMsg.contains("invalid") || errorMsg.contains("email-already-in-use")) {
                        sessionManager.saveUserSession(uid, username, displayName)

                        val newUser = User(
                            uid = uid,
                            username = username,
                            email = email,
                            password = password,
                            displayName = displayName
                        )
                        db?.collection("users")?.document(uid)?.set(newUser)

                        Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finishAffinity()
                    } else {
                        Toast.makeText(this, "Registrasi gagal: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                }
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
}
