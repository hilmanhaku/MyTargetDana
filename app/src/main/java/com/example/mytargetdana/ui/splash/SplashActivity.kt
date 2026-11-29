package com.example.mytargetdana.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.mytargetdana.MainActivity
import com.example.mytargetdana.databinding.ActivitySplashBinding
import com.example.mytargetdana.ui.auth.LoginActivity
import com.example.mytargetdana.utils.UserSessionManager
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            val sessionManager = UserSessionManager(this)
            val isLoggedIn = sessionManager.isLoggedIn() || (try {
                FirebaseAuth.getInstance().currentUser != null
            } catch (_: Throwable) {
                false
            })

            val targetIntent = if (isLoggedIn) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }

            startActivity(targetIntent)
            finish()
        }, 1500)
    }
}
