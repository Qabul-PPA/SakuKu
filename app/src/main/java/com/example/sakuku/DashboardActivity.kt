package com.example.sakuku

import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var nameView: TextView
    private lateinit var balanceView: TextView
    private lateinit var incomeView: TextView
    private lateinit var expenseView: TextView
    private lateinit var emptyView: TextView

    private lateinit var adapter: TransactionAdapter
    private lateinit var recyclerView: RecyclerView

    private lateinit var searchView: SearchView
    private lateinit var filterSpinner: Spinner

    private val allTransactions =
        mutableListOf<TransactionItem>()

    private val formatter =
        java.text.NumberFormat.getCurrencyInstance(
            java.util.Locale("id", "ID")
        )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val user = auth.currentUser

        if (user == null) {
            backToLogin()
            return
        }

        nameView = findViewById(R.id.tvUserName)
        balanceView = findViewById(R.id.tvBalance)
        incomeView = findViewById(R.id.tvIncome)
        expenseView = findViewById(R.id.tvExpense)
        emptyView = findViewById(R.id.tvEmpty)

        recyclerView = findViewById(R.id.rvTransactions)
        searchView = findViewById(R.id.searchTransaction)
        filterSpinner = findViewById(R.id.spFilter)

        adapter = TransactionAdapter(
            emptyList(),

            onClick = { item ->
                val intent = Intent(
                    this,
                    DetailActivity::class.java
                )

                intent.putExtra("transactionId", item.id)
                startActivity(intent)
            },

            onLongClick = { item ->
                showDeleteDialog(user.uid, item)
            }
        )

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        loadProfile(user.uid)
        loadTransactions(user.uid)
        setupSearchAndFilter()
        setupBottomNavigation()

        findViewById<Button>(R.id.btnAddTransaction)
            .setOnClickListener {

                startActivity(
                    Intent(
                        this,
                        TransactionActivity::class.java
                    )
                )
            }

        findViewById<Button>(R.id.btnLogout)
            .setOnClickListener {

                auth.signOut()
                backToLogin()
            }
    }

    // MEMUAT PROFIL PENGGUNA
    private fun loadProfile(uid: String) {

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                nameView.text =
                    document.getString("name")
                        ?: "Pengguna SakuKu"
            }
    }

    // MEMUAT TRANSAKSI DARI FIRESTORE
    private fun loadTransactions(uid: String) {

        db.collection("users")
            .document(uid)
            .collection("transactions")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) {

                    Toast.makeText(
                        this,
                        "Gagal memuat transaksi",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addSnapshotListener
                }

                allTransactions.clear()

                var income = 0L
                var expense = 0L

                for (document in snapshot.documents) {

                    val amount =
                        document.getLong("amount") ?: 0L

                    val type =
                        document.getString("type")
                            ?: "Pemasukan"

                    val item = TransactionItem(
                        id = document.id,
                        title = document.getString("title")
                            ?: "Transaksi",
                        amount = amount,
                        type = type,
                        date = document.getLong("date") ?: 0L
                    )

                    allTransactions.add(item)

                    if (type == "Pemasukan") {
                        income += amount
                    } else if (type == "Pengeluaran") {
                        expense += amount
                    }
                }

                val balance = income - expense

                incomeView.text = formatter.format(income)
                expenseView.text = formatter.format(expense)
                balanceView.text = formatter.format(balance)

                applyFilter()
            }
    }

    // PENCARIAN DAN FILTER
    private fun setupSearchAndFilter() {

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(
                    query: String?
                ): Boolean {
                    applyFilter()
                    return true
                }

                override fun onQueryTextChange(
                    newText: String?
                ): Boolean {
                    applyFilter()
                    return true
                }
            }
        )

        filterSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    applyFilter()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }

    private fun applyFilter() {

        val keyword =
            searchView.query.toString().trim()

        val selectedType =
            filterSpinner.selectedItem?.toString()
                ?: "Semua Transaksi"

        val filtered = allTransactions
            .filter { item ->

                val matchesName = item.title.contains(
                    keyword,
                    ignoreCase = true
                )

                val matchesType =
                    selectedType == "Semua Transaksi" ||
                            item.type == selectedType

                matchesName && matchesType
            }
            .sortedByDescending { it.date }

        adapter.updateData(filtered)

        if (filtered.isEmpty()) {

            emptyView.visibility = View.VISIBLE

            emptyView.text =
                if (allTransactions.isEmpty()) {
                    "Belum ada transaksi. Mulai menabung sekarang!"
                } else {
                    "Transaksi tidak ditemukan."
                }

        } else {
            emptyView.visibility = View.GONE
        }
    }

    // NAVIGASI BAWAH

    private fun setupBottomNavigation() {

        val navigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        navigation.selectedItemId = R.id.nav_home

        navigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> true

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

                R.id.nav_profile -> {
                    startActivity(
                        Intent(this, ProfileActivity::class.java)
                    )
                    finish()
                    true
                }

                else -> false
            }
        }
    }


    // HAPUS TRANSAKSI
    private fun showDeleteDialog(
        uid: String,
        item: TransactionItem
    ) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage(
                "Apakah kamu yakin ingin menghapus ${item.title}?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                db.collection("users")
                    .document(uid)
                    .collection("transactions")
                    .document(item.id)
                    .delete()
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Transaksi berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { error ->

                        Toast.makeText(
                            this,
                            "Gagal menghapus: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .show()
    }

    // KEMBALI KE LOGIN
    private fun backToLogin() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
