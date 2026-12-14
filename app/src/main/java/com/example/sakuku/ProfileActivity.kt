package com.example.sakuku

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val user = auth.currentUser

        if (user == null) {
            openLogin()
            return
        }

        val nameView =
            findViewById<TextView>(R.id.tvProfileName)

        val emailView =
            findViewById<TextView>(R.id.tvProfileEmail)

        emailView.text = user.email ?: "-"

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                nameView.text =
                    document.getString("name") ?: "Pengguna SakuKu"
            }

        findViewById<Button>(R.id.btnProfileLogout)
            .setOnClickListener {

                auth.signOut()
                openLogin()
            }

        setupNavigation()
    }


    private fun setupNavigation() {

        val navigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        navigation.selectedItemId = R.id.nav_profile

        navigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    startActivity(
                        Intent(this, DashboardActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_history -> {
                    startActivity(
                        Intent(this, HistoryActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_report -> {
                    startActivity(
                        Intent(this, ReportActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_profile -> true

                else -> false
            }
        }
    }


    private fun openLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
