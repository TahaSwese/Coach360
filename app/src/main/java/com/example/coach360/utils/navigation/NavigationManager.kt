package com.example.coach360.utils.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri

object NavigationManager {

    /**
     * Opens the exact place in Google Maps (or a browser fallback).
     *
     * Uses the geo: URI with coordinates + label so Maps drops an accurate
     * pin at the OSM location rather than searching by name (which can pick
     * the wrong place when names are common or misspelled).
     */
    fun openExactLocation(context: Context, lat: Double, lng: Double, placeName: String) {
        // geo:lat,lng?q=lat,lng(Label) — drops a pin at exact coordinates with the place name
        val encodedName = Uri.encode(placeName)
        val geoUri      = "geo:$lat,$lng?q=$lat,$lng($encodedName)".toUri()

        val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        when {
            // 1. Google Maps app is installed
            mapsIntent.resolveActivity(context.packageManager) != null -> {
                context.startActivity(mapsIntent)
            }

            // 2. Any other maps/navigation app that handles geo: URIs
            else -> {
                val genericIntent = Intent(Intent.ACTION_VIEW, geoUri)
                if (genericIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(genericIntent)
                } else {
                    // 3. Final fallback: open in browser
                    try {
                        val browserUri = "https://www.google.com/maps/search/?api=1&query=$lat,$lng".toUri()
                        context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
                    } catch (_: Exception) {
                        Toast.makeText(
                            context,
                            "Google Maps is not installed.\nPlease install it to use navigation.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }
}