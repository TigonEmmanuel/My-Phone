package com.example.myphone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

/**
 * A data class to represent a contact that has a location.
 * In a real app, this would be part of your main Contact model.
 */
data class ContactLocation(
    val name: String,
    val location: LatLng
)

@Composable
fun MapScreen() {
    // ... (The top part of your code remains the same)
    val contactLocations = remember {
        listOf(
            ContactLocation("Adjoa Nyarko", LatLng(5.6146, -0.1837)), // Location in Accra
            ContactLocation("Aisha Damian", LatLng(6.6885, -1.6244)), // Location in Kumasi
            ContactLocation("Akua Abban", LatLng(5.5560, -0.2057)),   // Another location in Accra
            ContactLocation("Alancash", LatLng(5.1054, -1.2466))        // Location in Cape Coast
        )
    }
    val deviceLocation = LatLng(5.6037, -0.1870)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(deviceLocation, 9f)
    }
    var mapProperties by remember {
        mutableStateOf(MapProperties(mapType = MapType.NORMAL))
    }
    val uiSettings by remember {
        mutableStateOf(MapUiSettings(zoomControlsEnabled = true))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = uiSettings
        ) {
            // --- FIX #1: REMEMBER THE MARKER STATE FOR THE DEVICE ---
            val deviceMarkerState = rememberMarkerState(position = deviceLocation)
            Marker(
                state = deviceMarkerState,
                title = "My Location",
                snippet = "This is my current location",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
            )

            // --- AIM: Represent each contact with a pin ---
            contactLocations.forEach { contact ->
                // --- FIX #2: REMEMBER THE MARKER STATE FOR EACH CONTACT ---
                val contactMarkerState = rememberMarkerState(position = contact.location)
                Marker(
                    state = contactMarkerState,
                    title = contact.name,
                    snippet = "Location of ${contact.name}"
                )
            }
        }

        // --- AIM: Switch between different map views ---
        // (This part of your code is correct and remains the same)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f), MaterialTheme.shapes.medium)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MapTypeButton(text = "Normal") {
                    mapProperties = mapProperties.copy(mapType = MapType.NORMAL)
                }
                MapTypeButton(text = "Satellite") {
                    mapProperties = mapProperties.copy(mapType = MapType.SATELLITE)
                }
                MapTypeButton(text = "Terrain") {
                    mapProperties = mapProperties.copy(mapType = MapType.TERRAIN)
                }
            }
        }
    }
}

@Composable
private fun MapTypeButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Text(text = text)
    }
}
