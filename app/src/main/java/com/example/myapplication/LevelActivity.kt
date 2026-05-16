package com.example.myapplication

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LevelActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level)

        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val points = prefs.getInt("points", 0)

        val tvLevel = findViewById<TextView>(R.id.tvLevelName)
        val tvPoints = findViewById<TextView>(R.id.tvPoints)
        val progressBar = findViewById<ProgressBar>(R.id.progressLevel)
        val tvProgress = findViewById<TextView>(R.id.tvProgressText)

        tvPoints.text = "Points: $points"

        val levelName: String
        val maxPoints: Int

        when {
            points < 20 -> {
                levelName = "Beginner 🌱"
                maxPoints = 20
            }
            points < 50 -> {
                levelName = "Eco Warrior 🌿"
                maxPoints = 50
            }
            else -> {
                levelName = "Green Hero 🌳"
                maxPoints = 100
            }
        }

        tvLevel.text = "Level: $levelName"

        val progress = points % maxPoints

        progressBar.max = maxPoints
        progressBar.progress = progress

        tvProgress.text = "$progress / $maxPoints points to next level"
    }
}