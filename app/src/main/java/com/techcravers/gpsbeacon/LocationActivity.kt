package com.techcravers.gpsbeacon

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class LocationActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val history = mutableStateListOf<LocationItem>()
    private val selectedLocations = mutableStateListOf<LocationItem>()
    private val wifiDetails = mutableStateListOf<WifiNetworkItem>()
    private val currentLocation = mutableStateOf(LocationItem(-1, "Fetching location...", 0.0, 0.0, 0.0))
    private val showEditNameDialog = mutableStateOf(false)

    // Android 12 and newer ignore a request for precise location on its own
    private val requestLocationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}

    private fun askForLocation() {
        requestLocationPermission.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val allowed = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed && savedInstanceState == null) askForLocation()

        setContent {
            LocationScreen()
        }
    }

    @Composable
    fun LocationScreen() {
        val context = LocalContext.current

        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        LocationButton(fusedLocationClient, onPermissionNeeded = ::askForLocation, onLocationSaved = { location, latitude, longitude, altitude ->
                            history.add(LocationItem(history.size, location, latitude, longitude, altitude))
                        })
                        ExportButton(context = LocalContext.current, locationHistory = history, wifiNetworks = wifiDetails)
                        ImportButton(context = applicationContext) { importedHistory ->
                            history.clear()
                            selectedLocations.clear()
                            history.addAll(importedHistory)
                        }
                        LocationDisplay(fusedLocationClient = fusedLocationClient, context = applicationContext, locationState = currentLocation)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    ShowDifference(selectedLocations = selectedLocations)
                    Spacer(modifier = Modifier.height(16.dp))
                    HistoryList(history = history, selectedLocations = selectedLocations)
                    Spacer(modifier = Modifier.height(16.dp))
                    RefreshWifiNetworkList(context = applicationContext, wifiDetails = wifiDetails, currentLocation = currentLocation)
                }
                BottomNavigationBar(context = context, selectedTab = 1)
            }
        }
    }
}
