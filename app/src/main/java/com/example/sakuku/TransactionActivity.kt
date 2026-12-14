package com.example.sakuku

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TransactionActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var transactionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val user = auth.currentUser

        if (user == null) {
            finish()
            return
        }

        val title = findViewById<EditText>(R.id.etTitle)
        val amount = findViewById<EditText>(R.id.etAmount)
        val type = findViewById<Spinner>(R.id.spType)
        val save = findViewById<Button>(R.id.btnSave)

        transactionId = intent.getStringExtra("transactionId")

        if (transactionId != null) {
            save.text = "PERBARUI TRANSAKSI"
            loadTransaction(user.uid, title, amount, type)
        }

        save.setOnClickListener {

            val titleText = title.text.toString().trim()
            val amountText = amount.text.toString().trim()
            val amountValue = amountText.toLongOrNull()

            if (titleText.isEmpty()) {
                title.error = "Nama transaksi wajib diisi"
                return@setOnClickListener
            }

            if (amountValue == null || amountValue <= 0L) {
                amount.error = "Masukkan nominal yang valid"
                return@setOnClickListener
            }

            val transactionType = type.selectedItem.toString()

            val data = hashMapOf(
                "title" to titleText,
                "amount" to amountValue,
                "type" to transactionType,
                "date" to System.currentTimeMillis()
            )

            save.isEnabled = false

            val collection = db.collection("users")
                .document(user.uid)
                .collection("transactions")

            val task = if (transactionId == null) {
                collection.add(data)
            } else {
                collection.document(transactionId!!)
                    .update(data as Map<String, Any>)
            }

            task.addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Transaksi berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            }.addOnFailureListener { error ->
                save.isEnabled = true

                Toast.makeText(
                    this,
                    "Gagal menyimpan: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun loadTransaction(
        uid: String,
        title: EditText,
        amount: EditText,
        type: Spinner
    ) {
        db.collection("users")
            .document(uid)
            .collection("transactions")
            .document(transactionId!!)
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

                title.setText(document.getString("title"))

                val value = document.getLong("amount") ?: 0L
                amount.setText(value.toString())

                val transactionType =
                    document.getString("type") ?: "Pemasukan"

                val position = if (transactionType == "Pengeluaran") 1 else 0
                type.setSelection(position)
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Gagal mengambil transaksi",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
