package com.example.coach360.utils.app

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

object NavigationManager {

    fun searchNearby(context: Context, query: String) {
        // geo:0,0?q= tells android to search around current location
        val uri = "geo:0,0?q=$query".toUri()
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        mapIntent.setPackage("com.google.android.apps.maps")

        try {
            context.startActivity(mapIntent)
        } catch (e: Exception) {
            // Fallback: If App not installed, open in Browser
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW,
                    "https://www.google.com/maps/search/?api=1&query=$query".toUri())
                context.startActivity(browserIntent)
            } catch (e: Exception) {
                Toast.makeText(context, "Google Maps app not found\nPlease install it first.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}