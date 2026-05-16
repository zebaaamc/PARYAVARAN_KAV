package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        val points = prefs.getInt("points", 0)
        val reports = prefs.getInt("reports", 0)

        val tvPoints = findViewById<TextView>(R.id.tvPoints)
        val tvReports = findViewById<TextView>(R.id.tvReports)
        val tvLevel = findViewById<TextView>(R.id.tvLevel)

        tvPoints.text = "Points: $points"
        tvReports.text = "Reports: $reports"

        val level = when {
            points < 20 -> "Beginner 🌱"
            points < 50 -> "Eco Warrior 🌿"
            else -> "Green Hero 🌳"
        }

        tvLevel.text = "Level: $level"

        val btnMap = findViewById<Button>(R.id.btnGoToMap)
        val btnReports = findViewById<Button>(R.id.btnViewReports)
        val btnLevel = findViewById<Button>(R.id.btnLevel)   // ✅ NEW

        // Navigate to Map Screen
        btnMap.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Navigate to Reports Screen
        btnReports.setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }

        // ✅ NEW: Navigate to Level Screen
        btnLevel.setOnClickListener {
            startActivity(Intent(this, LevelActivity::class.java))
        }
    }
}