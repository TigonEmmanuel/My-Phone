package com.example.myphone.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * Represents a single contact in the app.
 * @Parcelize allows us to pass Contact objects between screens.
 */
@Parcelize
data class Contact(
    val id: String = UUID.randomUUID().toString(), // Generates a unique ID for each contact
    val name: String,
    val phoneNumber: String,
    val email: String? = null,
    val photoUri: String? = null, // We'll store the path to the photo
    val latitude: Double? = null, // For map location
    val longitude: Double? = null // For map location
) : Parcelable
