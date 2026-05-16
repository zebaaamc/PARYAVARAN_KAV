package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private var lastLocation: LatLng? = null

    private var lastWasteMarker: Marker? = null
    private var points = 0
    private var reportCount = 0

    private lateinit var spinner: Spinner
    private lateinit var tvPoints: TextView
    private lateinit var tvReportCount: TextView
    private lateinit var tvLevel: TextView

    private lateinit var prefs: android.content.SharedPreferences
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = FirebaseFirestore.getInstance()
        prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        points = prefs.getInt("points", 0)
        reportCount = prefs.getInt("reports", 0)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.CAMERA), 2)
        }

        spinner = findViewById(R.id.spinnerWasteType)
        val wasteTypes = arrayOf("Plastic", "Food", "Other", "Clean Area")
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            wasteTypes
        )

        tvPoints = findViewById(R.id.tvPoints)
        tvReportCount = findViewById(R.id.tvReportCount)
        tvLevel = findViewById(R.id.tvLevel)

        tvPoints.text = "Points: $points"
        tvReportCount.text = "Reports: $reportCount"
        updateLevel()

        val btnReport = findViewById<Button>(R.id.btnReport)
        val btnMyLocation = findViewById<Button>(R.id.btnMyLocation)

        btnReport.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (intent.resolveActivity(packageManager) != null) {
                startActivityForResult(intent, 100)
            }
        }

        btnMyLocation.setOnClickListener {
            val location = lastLocation ?: LatLng(12.9716, 77.5946)
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    // ✅ FIX: refresh data when returning
    override fun onResume() {
        super.onResume()

        points = prefs.getInt("points", 0)
        reportCount = prefs.getInt("reports", 0)

        tvPoints.text = "Points: $points"
        tvReportCount.text = "Reports: $reportCount"
        updateLevel()
    }

    private fun updateLevel() {
        val level = when {
            points < 20 -> "Beginner 🌱"
            points < 50 -> "Eco Warrior 🌿"
            else -> "Green Hero 🌳"
        }
        tvLevel.text = "Level: $level"
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        val defaultLatLng = LatLng(12.9716, 77.5946)

        mMap.addMarker(MarkerOptions().position(defaultLatLng).title("Your Location"))
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 15f))

        val fusedLocationClient =
            com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    lastLocation = userLatLng

                    mMap.clear()
                    mMap.addMarker(
                        MarkerOptions().position(userLatLng).title("Your Location")
                    )
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                }
            }
        }

        mMap.setOnMarkerClickListener { marker ->
            val intent = Intent(this, ReportsActivity::class.java)
            intent.putExtra("filter", marker.snippet ?: "")
            startActivity(intent)
            true
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val bitmap = data?.extras?.get("data") as Bitmap

            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
            val byteArray = stream.toByteArray()

            val base64Image = Base64.encodeToString(byteArray, Base64.DEFAULT)

            val locationToUse = lastLocation ?: mMap.cameraPosition.target
            val selectedType = spinner.selectedItem.toString()

            val isClean = selectedType == "Clean Area"
            val markerColor = if (isClean)
                BitmapDescriptorFactory.HUE_GREEN
            else
                BitmapDescriptorFactory.HUE_RED

            val status = if (isClean) "Cleaned" else "Pending"

            lastWasteMarker = mMap.addMarker(
                MarkerOptions()
                    .position(locationToUse)
                    .title(if (isClean) "Cleaned Area" else "Waste Report")
                    .snippet("Status: $status")
                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
            )

            lastWasteMarker?.showInfoWindow()

            points += 10
            reportCount++

            val currentTime = java.text.SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                java.util.Locale.getDefault()
            ).format(java.util.Date())

            val newEntry =
                "Waste: $selectedType\nStatus: $status\nTime: $currentTime##IMG##$base64Image"

            val oldData = prefs.getString("report_list", "") ?: ""
            val updatedData = oldData + newEntry + "||"

            prefs.edit()
                .putString("report_list", updatedData)
                .putInt("points", points)
                .putInt("reports", reportCount)
                .apply()

            val reportData = hashMapOf(
                "type" to selectedType,
                "status" to status,
                "time" to currentTime,
                "imageBase64" to base64Image,
                "lat" to locationToUse.latitude,
                "lng" to locationToUse.longitude
            )

            db.collection("reports")
                .add(reportData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Saved to Firebase ✅", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Firebase failed ❌", Toast.LENGTH_SHORT).show()
                }
        }
    }
}