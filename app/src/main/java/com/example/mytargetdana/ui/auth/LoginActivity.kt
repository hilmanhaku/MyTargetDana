package com.example.mytargetdana.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mytargetdana.MainActivity
import com.example.mytargetdana.databinding.ActivityLoginBinding
import com.example.mytargetdana.model.User
import com.example.mytargetdana.utils.AccountManager
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = UserSessionManager(this)

        binding.btnLogin.setOnClickListener {
            val emailOrUsername = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (emailOrUsername.isEmpty()) {
                binding.etEmail.error = "Email/Username tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.etPassword.error = "Kata sandi tidak boleh kosong"
                return@setOnClickListener
            }

            val email = if (!emailOrUsername.contains("@")) {
                "$emailOrUsername@targetdana.com"
            } else {
                emailOrUsername
            }

            val accountManager = AccountManager(this)
            val firebaseAuth = auth

            fun loginSuccess(uid: String, username: String, displayName: String) {
                sessionManager.saveUserSession(uid, username, displayName)
                Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }

            fun checkLocalLogin() {
                val account = accountManager.validateLogin(emailOrUsername, password)
                if (account != null) {
                    loginSuccess(account.uid, account.username, account.displayName)
                    return
                }

                // If not found locally, query Cloud Firestore ("users" collection)
                val database = try {
                    FirebaseFirestore.getInstance()
                } catch (e: Throwable) {
                    null
                }

                if (database == null) {
                    Toast.makeText(this, "Login gagal: Akun belum terdaftar atau kata sandi salah!", Toast.LENGTH_LONG).show()
                    return
                }

                val deterministicUid = accountManager.getDeterministicUid(emailOrUsername)
                database.collection("users").document(deterministicUid).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val user = doc.toObject(User::class.java)
                            if (user != null && user.password.isNotEmpty() && user.password == password) {
                                accountManager.saveAccount(user.username, user.email.ifEmpty { "$emailOrUsername@targetdana.com" }, password, user.displayName.ifEmpty { user.username })
                                loginSuccess(user.uid, user.username, user.displayName.ifEmpty { user.username })
                            } else {
                                Toast.makeText(this, "Login gagal: Kata sandi salah!", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            database.collection("users")
                                .whereEqualTo("username", emailOrUsername)
                                .get()
                                .addOnSuccessListener { querySnapshot ->
                                    val userDoc = querySnapshot.documents.firstOrNull()
                                    if (userDoc != null) {
                                        val user = userDoc.toObject(User::class.java)
                                        if (user != null && user.password.isNotEmpty() && user.password == password) {
                                            accountManager.saveAccount(user.username, user.email.ifEmpty { "$emailOrUsername@targetdana.com" }, password, user.displayName.ifEmpty { user.username })
                                            loginSuccess(user.uid, user.username, user.displayName.ifEmpty { user.username })
                                        } else {
                                            Toast.makeText(this, "Login gagal: Kata sandi salah!", Toast.LENGTH_LONG).show()
                                        }
                                    } else {
                                        Toast.makeText(this, "Login gagal: Akun belum terdaftar!", Toast.LENGTH_LONG).show()
                                    }
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Login gagal: Akun belum terdaftar atau kata sandi salah!", Toast.LENGTH_LONG).show()
                                }
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Login gagal: Akun belum terdaftar atau kata sandi salah!", Toast.LENGTH_LONG).show()
                    }
            }

            if (firebaseAuth == null) {
                checkLocalLogin()
                return@setOnClickListener
            }

            try {
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        val deterministicUid = accountManager.saveAccount(emailOrUsername, email, password, emailOrUsername)
                        loginSuccess(deterministicUid, emailOrUsername, emailOrUsername)
                    }
                    .addOnFailureListener { e ->
                        val msg = e.localizedMessage?.lowercase() ?: ""
                        if (msg.contains("password") || msg.contains("credential") || msg.contains("user-not-found") || msg.contains("no user record") || msg.contains("invalid")) {
                            Toast.makeText(this, "Login gagal: Kata sandi salah atau akun tidak terdaftar!", Toast.LENGTH_LONG).show()
                        } else {
                            checkLocalLogin()
                        }
                    }
            } catch (e: Throwable) {
                checkLocalLogin()
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnGuest.setOnClickListener {
            sessionManager.saveUserSession("guest_user_uid", "Guest", "Tamu")
            Toast.makeText(this, "Masuk sebagai Standar", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
