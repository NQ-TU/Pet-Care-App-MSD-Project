package com.example.petcareapp

// Import statements for necessary Android and Google Maps libraries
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
        // Code for location permission request
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    // Variables for map, location services, and walk tracking
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback
    private var isTracking = false
    private var route: MutableList<LatLng> = mutableListOf()
    private lateinit var polyline: Polyline
    private var distance = 0.0
    private var startTime: Long = 0

    // Handler for updating walk duration
    private lateinit var handler: Handler
    private lateinit var updateDurationRunnable: Runnable

    // UI elements
    private lateinit var textViewDistance: TextView
    private lateinit var textViewDuration: TextView
    private lateinit var textViewSteps: TextView
    private lateinit var buttonStart: Button
    private lateinit var buttonPause: Button
    private lateinit var buttonFinish: Button
    private var selectedPetId: Int? = null
    private var selectedPetName: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_track_walk)

        selectedPetId = intent.getIntExtra("PET_ID", -1)
        selectedPetName = intent.getStringExtra("PET_NAME")

        if (selectedPetId == -1 || selectedPetName == null) {
            Toast.makeText(this, "No pet selected for this walk.", Toast.LENGTH_SHORT).show()
            finish() // Exit the activity if no pet is selected
            return
        }

        // Initialize UI elements
        textViewDistance = findViewById(R.id.textViewDistance)
        textViewDuration = findViewById(R.id.textViewDuration)
        textViewSteps = findViewById(R.id.textViewSteps)
        buttonStart = findViewById(R.id.buttonStart)
        buttonPause = findViewById(R.id.buttonPause)
        buttonFinish = findViewById(R.id.buttonFinish)

        Toast.makeText(this, "Walking with $selectedPetName", Toast.LENGTH_SHORT).show()

        // Initially hide pause and finish buttons
        buttonPause.isEnabled = false
        buttonFinish.isEnabled = false

        // Set up Google Maps fragment
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapView) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        // Initialize location provider
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)

        // Set up button listeners for starting, pausing, and finishing the walk
        buttonStart.setOnClickListener { startWalk() }
        buttonPause.setOnClickListener { togglePauseResume() }
        buttonFinish.setOnClickListener { finishWalk() }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true

        // Check and request location permissions, zoom into the user's current location if allowed
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 16f)) // Street-level zoom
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

    // Function to start tracking the walk
    private fun startWalk() {
        isTracking = true
        startTime = System.currentTimeMillis()
        route.clear()
        polyline = googleMap.addPolyline(PolylineOptions().clickable(false))

        // Update button states
        buttonStart.isEnabled = false
        buttonPause.isEnabled = true
        buttonFinish.isEnabled = true

        // Start updating walk duration every second
        handler = Handler(Looper.getMainLooper())
        updateDurationRunnable = object : Runnable {
            override fun run() {
                updateStats()
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(updateDurationRunnable)

        // Set up location tracking
        setupLocationTracking()
    }

    // Toggle between pause and resume
    private fun togglePauseResume() {
        if (isTracking) {
            isTracking = false
            buttonPause.text = "Resume"
            handler.removeCallbacks(updateDurationRunnable)
        } else {
            isTracking = true
            buttonPause.text = "Pause"
            handler.post(updateDurationRunnable)
        }
    }

    // Finish and save the walk
    private fun finishWalk() {
        isTracking = false
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        handler.removeCallbacks(updateDurationRunnable)

        val notes = findViewById<EditText>(R.id.editTextNotes).text.toString()

        val duration = ((System.currentTimeMillis() - startTime) / 1000).toInt()

        val walk = Walk(
            distance = distance.toFloat(),
            duration = duration,
            steps = calculateSteps(distance),
            timestamp = System.currentTimeMillis(),
            routeJson = serializeRoute(route),
            notes = if (notes.isBlank()) null else notes,
            petId = selectedPetId!!,
            petName = selectedPetName!!
        )

        // Save walk data to database
        lifecycleScope.launch {
            val walkId = AppDatabase.getDatabase(context = this@TrackWalkActivity)
                .walkDao()
                .insertWalk(walk)

            Toast.makeText(
                this@TrackWalkActivity,
                "Walk saved for $selectedPetName with ID: $walkId",
                Toast.LENGTH_LONG
            ).show()
            finish() // Exit activity after saving
        }
    }

    // Convert route to JSON for storage
    private fun serializeRoute(route: List<LatLng>): String {
        val routeList = route.map { point ->
            mapOf("latitude" to point.latitude, "longitude" to point.longitude)
        }
        return Gson().toJson(routeList)
    }

    // Set up location tracking with location updates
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

    // Update route and stats based on new location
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

    // Update stats (distance, duration, and steps) on the UI
    private fun updateStats() {
        val elapsedTime = (System.currentTimeMillis() - startTime) / 1000
        textViewDistance.text = String.format("Distance: %.2f km", distance / 1000)
        textViewDuration.text = String.format("Duration: %02d:%02d", elapsedTime / 60, elapsedTime % 60)
        textViewSteps.text = "Steps: ${calculateSteps(distance)}"
    }

    // Estimate steps based on distance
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

    // Handle location permission results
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
