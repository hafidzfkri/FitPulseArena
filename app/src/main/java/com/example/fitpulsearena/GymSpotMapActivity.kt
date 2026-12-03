package com.example.fitpulsearena

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fitpulsearena.databinding.ActivityGymSpotMapBinding
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * Layar Nearby Gym & Workout Spot Finder menggunakan SupportMapFragment, runtime permission,
 * dan 1x pembacaan FusedLocationProviderClient.getCurrentLocation() (Praktek_11).
 */
class GymSpotMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityGymSpotMapBinding
    private var googleMap: GoogleMap? = null
    private var currentLocation: Location? = null
    private var shouldShowFallbackSpots = false

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) {
            fetchSingleCurrentLocation()
        } else {
            shouldShowFallbackSpots = true
            binding.tvMapStatus.text = getString(R.string.map_status_permission_denied)
            renderMarkersForCoordinates(
                lat = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LAT,
                lon = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LON,
                updateStatusAsFound = false
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsManager.applyAppThemeAndLocale(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGymSpotMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.mapRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.btnBackMap.setOnClickListener {
            finish()
        }

        binding.btnRefreshGps.setOnClickListener {
            requestOrFetchLocation()
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        requestOrFetchLocation()
    }

    @SuppressLint("MissingPermission")
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        if (hasLocationPermission()) {
            map.isMyLocationEnabled = true
        }
        val loc = currentLocation
        if (loc != null) {
            renderMarkersForCoordinates(loc.latitude, loc.longitude, updateStatusAsFound = true)
        } else if (shouldShowFallbackSpots) {
            renderMarkersForCoordinates(
                lat = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LAT,
                lon = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LON,
                updateStatusAsFound = false
            )
        }
    }

    private fun requestOrFetchLocation() {
        if (hasLocationPermission()) {
            fetchSingleCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchSingleCurrentLocation() {
        binding.tvMapStatus.text = getString(R.string.map_status_waiting)
        googleMap?.isMyLocationEnabled = true
        val fusedClient = LocationServices.getFusedLocationProviderClient(this)
        fusedClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                applyFoundLocation(location)
            } else {
                // Fallback ke lastLocation bila pembacaan baru di dalam ruangan masih null
                fusedClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                    if (lastLoc != null) {
                        applyFoundLocation(lastLoc)
                    } else {
                        showUnavailableFallback()
                    }
                }.addOnFailureListener {
                    showUnavailableFallback()
                }
            }
        }.addOnFailureListener {
            showUnavailableFallback()
        }
    }

    private fun applyFoundLocation(location: Location) {
        currentLocation = location
        shouldShowFallbackSpots = false
        renderMarkersForCoordinates(
            lat = location.latitude,
            lon = location.longitude,
            updateStatusAsFound = true
        )
    }

    private fun showUnavailableFallback() {
        shouldShowFallbackSpots = true
        binding.tvMapStatus.text = getString(R.string.map_status_gps_unavailable)
        renderMarkersForCoordinates(
            lat = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LAT,
            lon = TipsAndGymSpotHelper.DEFAULT_FALLBACK_LON,
            updateStatusAsFound = false
        )
    }

    private fun renderMarkersForCoordinates(
        lat: Double,
        lon: Double,
        updateStatusAsFound: Boolean
    ) {
        val map = googleMap ?: return
        val spots = TipsAndGymSpotHelper.buildNearbyGymSpots(lat, lon)

        map.clear()
        spots.forEach { spot ->
            val pos = LatLng(spot.latitude, spot.longitude)
            val hue = if (spot.isUserLocation) {
                BitmapDescriptorFactory.HUE_AZURE
            } else {
                BitmapDescriptorFactory.HUE_GREEN
            }
            map.addMarker(
                MarkerOptions()
                    .position(pos)
                    .title(spot.title)
                    .snippet(spot.snippet)
                    .icon(BitmapDescriptorFactory.defaultMarker(hue))
            )
        }

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), 15f))

        if (updateStatusAsFound) {
            binding.tvMapStatus.text = getString(R.string.map_status_found_format, lat, lon)
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }
}
