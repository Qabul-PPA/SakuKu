package com.example.sakuku

import android.os.Bundle
import android.content.Intent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var titleView: TextView
    private lateinit var amountView: TextView
    private lateinit var typeView: TextView
    private lateinit var dateView: TextView
    private lateinit var idView: TextView

    private var transactionId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        titleView = findViewById(R.id.tvDetailTitle)
        amountView = findViewById(R.id.tvDetailAmount)
        typeView = findViewById(R.id.tvDetailType)
        dateView = findViewById(R.id.tvDetailDate)
        idView = findViewById(R.id.tvDetailId)

        transactionId =
            intent.getStringExtra("transactionId") ?: ""

        val uid = auth.currentUser?.uid

        if (uid == null || transactionId.isEmpty()) {
            Toast.makeText(
                this,
                "Data transaksi tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnEditDetail)
            .setOnClickListener {

                val intent = Intent(
                    this,
                    TransactionActivity::class.java
                )

                intent.putExtra("transactionId", transactionId)
                startActivity(intent)
            }

        loadDetail(uid)
    }

    private fun loadDetail(uid: String) {

        db.collection("users")
            .document(uid)
            .collection("transactions")
            .document(transactionId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    Toast.makeText(
                        this,
                        "Transaksi tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@addOnSuccessListener
                }

                val title =
                    document.getString("title") ?: "Transaksi"

                val amount =
                    document.getLong("amount") ?: 0L

                val type =
                    document.getString("type") ?: "Pemasukan"

                val date =
                    document.getLong("date") ?: 0L

                titleView.text = title

                amountView.text =
                    NumberFormat.getCurrencyInstance(
                        Locale("id", "ID")
                    ).format(amount)

                typeView.text = type

                val color = if (type == "Pemasukan") {
                    "#16845B"
                } else {
                    "#C04C43"
                }

                amountView.setTextColor(
                    android.graphics.Color.parseColor(color)
                )

                typeView.setTextColor(
                    android.graphics.Color.parseColor(color)
                )

                dateView.text = SimpleDateFormat(
                    "dd MMMM yyyy, HH:mm",
                    Locale("id", "ID")
                ).format(Date(date))

                idView.text = document.id
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    this,
                    "Gagal memuat detail: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
