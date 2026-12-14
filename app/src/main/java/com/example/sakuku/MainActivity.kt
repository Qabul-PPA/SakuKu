package com.example.sakuku

import android.os.Bundle
import android.content.Intent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val login = findViewById<Button>(R.id.btnLogin)
        val register = findViewById<TextView>(R.id.tvRegister)

        if (auth.currentUser != null) {
            Toast.makeText(this, "Kamu sudah login",
                Toast.LENGTH_SHORT).show()
        }

        register.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }

        login.setOnClickListener {
            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString()

            if (emailText.isEmpty() || passwordText.isEmpty()) {
                Toast.makeText(this,
                    "Email dan password wajib diisi",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(emailText).matches()) {
                email.error = "Email tidak valid"
                return@setOnClickListener
            }

            login.isEnabled = false

            auth.signInWithEmailAndPassword(
                emailText, passwordText
            ).addOnCompleteListener { task ->

                login.isEnabled = true

                if (task.isSuccessful) {
                    val intent = Intent(this, DashboardActivity::class.java)

                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()

                } else {
                    Toast.makeText(this,
                        task.exception?.localizedMessage ?: "Login gagal",
                        Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
