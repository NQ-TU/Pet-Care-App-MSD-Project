package com.example.petcareapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.gson.Gson
import kotlinx.coroutines.launch

class TrackWalkActivity : AppCompatActivity(), OnMapReadyCallback {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    private var isTracking = false
    private var route: MutableList<LatLng> = mutableListOf()
    private lateinit var polyline: Polyline
    private var distance = 0.0
    private var startTime: Long = 0

    private lateinit var handler: Handler
    private lateinit var updateDurationRunnable: Runnable

    private lateinit var textViewDistance: TextView
    private lateinit var textViewDuration: TextView
    private lateinit var textViewSteps: TextView
    private lateinit var buttonStart: Button
    private lateinit var buttonPause: Button
    private lateinit var buttonFinish: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_track_walk)

        // Initialize views
        textViewDistance = findViewById(R.id.textViewDistance)
        textViewDuration = findViewById(R.id.textViewDuration)
        textViewSteps = findViewById(R.id.textViewSteps)
        buttonStart = findViewById(R.id.buttonStart)
        buttonPause = findViewById(R.id.buttonPause)
        buttonFinish = findViewById(R.id.buttonFinish)

        // Initially hide pause and finish buttons
        buttonPause.isEnabled = false
        buttonFinish.isEnabled = false

        // Setup Google Map
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapView) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        // Initialize location provider
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)

        // Button listeners
        buttonStart.setOnClickListener { startWalk() }
        buttonPause.setOnClickListener { togglePauseResume() }
        buttonFinish.setOnClickListener { finishWalk() }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true

        // Request location permissions and zoom into the user's current location
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 16f)) // Street level zoom
                } else {
                    Toast.makeText(this, "Unable to fetch location", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun startWalk() {
        // Enable tracking
        isTracking = true
        startTime = System.currentTimeMillis()
        route.clear()
        polyline = googleMap.addPolyline(PolylineOptions().clickable(false))

        // Enable pause and finish buttons, disable start button
        buttonStart.isEnabled = false
        buttonPause.isEnabled = true
        buttonFinish.isEnabled = true

        handler = Handler(Looper.getMainLooper())
        updateDurationRunnable = object : Runnable {
            override fun run() {
                updateStats() // Update duration and other stats
                handler.postDelayed(this, 1000) // Repeat every second
            }
        }
        handler.post(updateDurationRunnable)

        // Setup location tracking
        setupLocationTracking()
    }

    private fun togglePauseResume() {
        if (isTracking) {
            // Pause tracking
            isTracking = false
            buttonPause.text = "Resume"

            handler.removeCallbacks(updateDurationRunnable)
        } else {
            // Resume tracking
            isTracking = true
            buttonPause.text = "Pause"

            handler.post(updateDurationRunnable)
        }
    }

    private fun finishWalk() {
        isTracking = false
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        handler.removeCallbacks(updateDurationRunnable)
//        Toast.makeText(this, "Walk finished! Distance: ${String.format("%.2f", distance / 1000)} km", Toast.LENGTH_LONG).show()

        val notes = findViewById<EditText>(R.id.editTextNotes).text.toString()

        val duration = ((System.currentTimeMillis() - startTime) / 1000).toInt()
        val walk = Walk(
            distance = distance.toFloat(),
            duration = duration,
            steps = calculateSteps(distance),
            timestamp = System.currentTimeMillis(),
            routeJson = serializeRoute(route),
            notes = if (notes.isBlank()) null else notes
        )

        lifecycleScope.launch {
            val walkId = AppDatabase.getDatabase(context = this@TrackWalkActivity)
                .walkDao()
                .insertWalk(walk)

            Toast.makeText(
                this@TrackWalkActivity,
                "Walk saved with ID: $walkId",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
        }

    private fun serializeRoute(route: List<LatLng>): String {
        val routeList = route.map { point ->
            mapOf("latitude" to point.latitude, "longitude" to point.longitude)
        }
        return Gson().toJson(routeList)
    }

    private fun setupLocationTracking() {
        locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateDistanceMeters(10f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                if (isTracking) {
                    for (location in locationResult.locations) {
                        val newLatLng = LatLng(location.latitude, location.longitude)
                        updateRoute(newLatLng)
                    }
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        fusedLocationProviderClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun updateRoute(newLatLng: LatLng) {
        if (route.isNotEmpty()) {
            val lastLatLng = route.last()
            val distanceBetween = FloatArray(1)
            android.location.Location.distanceBetween(
                lastLatLng.latitude,
                lastLatLng.longitude,
                newLatLng.latitude,
                newLatLng.longitude,
                distanceBetween
            )
            distance += distanceBetween[0]
        }
        route.add(newLatLng)
        polyline.points = route
        updateStats()
    }

    private fun updateStats() {
        val elapsedTime = (System.currentTimeMillis() - startTime) / 1000
        textViewDistance.text = String.format("Distance: %.2f km", distance / 1000)
        textViewDuration.text = String.format("Duration: %02d:%02d", elapsedTime / 60, elapsedTime % 60)
        textViewSteps.text = "Steps: ${calculateSteps(distance)}"
    }

    private fun calculateSteps(distance: Double): Int {
        return (distance / 0.78).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        if (::handler.isInitialized) {
            handler.removeCallbacks(updateDurationRunnable)
        }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            onMapReady(googleMap)
        } else {
            Toast.makeText(this, "Location permission required for map", Toast.LENGTH_SHORT).show()
        }
    }
}
