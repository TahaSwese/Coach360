package com.example.coach360.ui.gyms

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.util.Log

class GymNfcApduService : HostApduService() {

    // The command the ESP32 sends to wake us up
    private val SELECT_APDU = byteArrayOf(
        0x00.toByte(), 0xA4.toByte(), 0x04.toByte(), 0x00.toByte(), 0x05.toByte(),
        0xF2.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte()
    )

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) return byteArrayOf(0x6F.toByte(), 0x00.toByte())

        // If the ESP32 shouts our specific ID
        if (commandApdu.contentEquals(SELECT_APDU)) {
            Log.d("NFC_TEST", "THE PHONE HEARD THE ESP32")

            val prefs = getSharedPreferences("GymPrefs", MODE_PRIVATE)
            val signedToken = prefs.getString("NFC_TOKEN", "")

            if (signedToken.isNullOrEmpty()) {
                Log.d("NFC_TEST", "No token found in memory")
                return "NO_MEMBERSHIP".toByteArray(Charsets.UTF_8)
            }

            Log.d("NFC_TEST", "Sending Token to ESP32: $signedToken")
            return signedToken.toByteArray(Charsets.UTF_8)
        }

        return byteArrayOf(0x6F.toByte(), 0x00.toByte())
    }

    override fun onDeactivated(reason: Int) {
        Log.d("NFC_TEST", "NFC Link Deactivated. Reason: $reason")
    }
}