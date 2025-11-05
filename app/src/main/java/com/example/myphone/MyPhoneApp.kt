package com.example.myphone

import android.app.Application
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapsSdkInitializedCallback

class MyPhoneApp : Application(), OnMapsSdkInitializedCallback {
    override fun onCreate() {
        super.onCreate()

        // ✅ FIX: MapsInitializer is now UNCOMMENTED.
        // This will initialize the Google Maps SDK when the app starts.
        MapsInitializer.initialize(applicationContext, MapsInitializer.Renderer.LATEST, this)
    }

    override fun onMapsSdkInitialized(renderer: MapsInitializer.Renderer) {
        // This callback is required, but you can leave it empty if you don't
        // need to handle different renderer versions.
    }
}
