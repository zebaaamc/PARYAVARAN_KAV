package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ReportsActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var spinnerFilter: Spinner

    private lateinit var db: FirebaseFirestore
    private val reportList = mutableListOf<ReportModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        recycler = findViewById(R.id.recyclerReports)
        tvEmpty = findViewById(R.id.tvEmpty)
        spinnerFilter = findViewById(R.id.spinnerFilter)

        recycler.layoutManager = LinearLayoutManager(this)

        db = FirebaseFirestore.getInstance()

        val options = arrayOf("All", "Pending", "Cleaned")
        spinnerFilter.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            options
        )

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                loadReports(options[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        loadReports()
    }

    private fun loadReports(filter: String = "All") {

        db.collection("reports")
            .get()
            .addOnSuccessListener { result ->

                reportList.clear()

                for (document in result) {

                    val type = document.getString("type") ?: ""
                    val status = document.getString("status") ?: ""
                    val time = document.getString("time") ?: ""
                    val image = document.getString("imageBase64") ?: ""

                    val details =
                        "Waste: $type\nStatus: $status\nTime: $time"

                    if (filter == "All" || status.equals(filter, true)) {
                        reportList.add(
                            ReportModel(
                                details = details,
                                imageBase64 = image
                            )
                        )
                    }
                }

                recycler.adapter = ReportsAdapter(reportList)

                tvEmpty.visibility =
                    if (reportList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load data ❌", Toast.LENGTH_SHORT).show()
            }
    }
}