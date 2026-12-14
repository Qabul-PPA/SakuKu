package com.example.sakuku

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val name = findViewById<EditText>(R.id.etName)
        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val register = findViewById<Button>(R.id.btnRegister)

        register.setOnClickListener {
            val nama = name.text.toString().trim()
            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString()

            if (nama.isEmpty() || emailText.isEmpty() ||
                passwordText.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(emailText).matches()) {
                email.error = "Email tidak valid"
                return@setOnClickListener
            }

            if (passwordText.length < 6) {
                password.error = "Minimal 6 karakter"
                return@setOnClickListener
            }

            register.isEnabled = false

            auth.createUserWithEmailAndPassword(
                emailText, passwordText
            ).addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    if (user == null) {
                        register.isEnabled = true
                        return@addOnCompleteListener
                    }

                    val profile = hashMapOf(
                        "name" to nama,
                        "email" to emailText,
                        "createdAt" to System.currentTimeMillis()
                    )

                    db.collection("users")
                        .document(user.uid)
                        .set(profile)
                        .addOnSuccessListener {
                            Toast.makeText(this,
                                "Registrasi berhasil!",
                                Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { error ->
                            register.isEnabled = true
                            Toast.makeText(this,
                                "Profil gagal disimpan: ${error.message}",
                                Toast.LENGTH_LONG).show()
                        }

                } else {
                    register.isEnabled = true
                    Toast.makeText(this,
                        task.exception?.localizedMessage
                            ?: "Registrasi gagal",
                        Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
