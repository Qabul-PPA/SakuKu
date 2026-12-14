package com.example.sakuku

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.util.Locale

class ReportActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvSummary: TextView

    private lateinit var progressIncome: ProgressBar
    private lateinit var progressExpense: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        tvBalance = findViewById(R.id.tvReportBalance)
        tvIncome = findViewById(R.id.tvReportIncome)
        tvExpense = findViewById(R.id.tvReportExpense)
        tvSummary = findViewById(R.id.tvReportSummary)

        progressIncome = findViewById(R.id.progressIncome)
        progressExpense = findViewById(R.id.progressExpense)

        setupBottomNavigation()
        loadReport()
    }

    private fun formatRupiah(amount: Long): String {
        val format = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )
        format.maximumFractionDigits = 0
        return format.format(amount)
    }

    private fun loadReport() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        db.collection("users")
            .document(uid)
            .collection("transactions")
            .get()
            .addOnSuccessListener { documents ->

                var income = 0L
                var expense = 0L

                for (document in documents) {
                    val amount = document.getLong("amount") ?: 0L
                    val type = document.getString("type") ?: ""

                    if (type == "Pemasukan") {
                        income += amount
                    } else if (type == "Pengeluaran") {
                        expense += amount
                    }
                }

                val balance = income - expense
                val total = income + expense

                tvBalance.text = formatRupiah(balance)
                tvIncome.text = formatRupiah(income)
                tvExpense.text = formatRupiah(expense)

                if (total > 0L) {
                    val incomePercent =
                        ((income.toDouble() / total) * 100).toInt()

                    val expensePercent =
                        ((expense.toDouble() / total) * 100).toInt()

                    progressIncome.progress = incomePercent
                    progressExpense.progress = expensePercent

                    tvSummary.text =
                        "Pemasukan: $incomePercent%\n" +
                                "Pengeluaran: $expensePercent%\n\n" +
                                "Total transaksi: ${documents.size()}"
                } else {
                    progressIncome.progress = 0
                    progressExpense.progress = 0
                    tvSummary.text = "Belum ada transaksi."
                }
            }
            .addOnFailureListener {
                tvSummary.text = "Gagal memuat laporan keuangan."
            }
    }

    private fun setupBottomNavigation() {
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.selectedItemId = R.id.nav_report

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_report -> true

                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }
    }
}