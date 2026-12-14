package com.example.sakuku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistoryActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var adapter: TransactionAdapter
    private lateinit var searchView: SearchView
    private lateinit var filterSpinner: Spinner
    private lateinit var emptyView: TextView

    private val transactions =
        mutableListOf<TransactionItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val uid = auth.currentUser?.uid

        if (uid == null) {
            openLogin()
            return
        }

        val recycler = findViewById<RecyclerView>(R.id.rvHistory)
        searchView = findViewById(R.id.searchHistory)
        filterSpinner = findViewById(R.id.spHistoryFilter)
        emptyView = findViewById(R.id.tvHistoryEmpty)

        adapter = TransactionAdapter(
            emptyList(),
            onClick = { item ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("transactionId", item.id)
                startActivity(intent)
            },
            onLongClick = { item ->
                Toast.makeText(
                    this,
                    "Untuk menghapus, gunakan menu Dashboard.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        setupSearch()
        loadHistory(uid)
        setupNavigation()
    }

    private fun loadHistory(uid: String) {

        db.collection("users")
            .document(uid)
            .collection("transactions")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) {
                    Toast.makeText(
                        this,
                        "Gagal memuat riwayat",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addSnapshotListener
                }

                transactions.clear()

                for (document in snapshot.documents) {
                    transactions.add(
                        TransactionItem(
                            id = document.id,
                            title = document.getString("title")
                                ?: "Transaksi",
                            amount = document.getLong("amount") ?: 0L,
                            type = document.getString("type")
                                ?: "Pemasukan",
                            date = document.getLong("date") ?: 0L
                        )
                    )
                }

                applyFilter()
            }
    }

    private fun setupSearch() {

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    applyFilter()
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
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

        val keyword = searchView.query.toString().trim()

        val selected = filterSpinner.selectedItem?.toString()
            ?: "Semua Transaksi"

        val result = transactions.filter { item ->

            val nameMatch = item.title.contains(
                keyword,
                ignoreCase = true
            )

            val typeMatch =
                selected == "Semua Transaksi" ||
                        item.type == selected

            nameMatch && typeMatch
        }.sortedByDescending { it.date }

        adapter.updateData(result)

        emptyView.visibility =
            if (result.isEmpty()) View.VISIBLE else View.GONE

        emptyView.text =
            if (transactions.isEmpty()) {
                "Belum ada transaksi"
            } else {
                "Transaksi tidak ditemukan"
            }
    }


    private fun setupNavigation() {

        val navigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        navigation.selectedItemId = R.id.nav_history

        navigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    startActivity(
                        Intent(this, DashboardActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_history -> true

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


    private fun openLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
