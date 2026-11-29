package com.example.mytargetdana

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mytargetdana.databinding.ActivityMainBinding
import com.example.mytargetdana.ui.about.TentangFragment
import com.example.mytargetdana.ui.deposit.SetoranFragment
import com.example.mytargetdana.ui.home.BerandaFragment
import com.example.mytargetdana.ui.profile.ProfilFragment
import com.example.mytargetdana.ui.reminder.PengingatFragment
import com.example.mytargetdana.ui.target.TargetListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(BerandaFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> replaceFragment(BerandaFragment())
                R.id.nav_target -> replaceFragment(TargetListFragment())
                R.id.nav_setoran -> replaceFragment(SetoranFragment())
                R.id.nav_pengingat -> replaceFragment(PengingatFragment())
                R.id.nav_profil -> replaceFragment(ProfilFragment())
            }
            true
        }
    }

    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
