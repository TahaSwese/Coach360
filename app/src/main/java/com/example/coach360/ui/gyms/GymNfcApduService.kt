package com.example.coach360.ui.gyms

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import com.google.firebase.auth.FirebaseAuth

class GymNfcApduService : HostApduService() {

    private val SELECT_APDU = byteArrayOf(
        0x00.toByte(), 0xA4.toByte(), 0x04.toByte(), 0x00.toByte(), 0x05.toByte(),
        0xF2.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte(), 0x22.toByte()
    )

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu?.contentEquals(SELECT_APDU) == true) {

            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return "NO_MEMBERSHIP".toByteArray(Charsets.UTF_8)

            val prefs = getSharedPreferences("GymPrefs", MODE_PRIVATE)
            val token = prefs.getString("NFC_TOKEN_$uid", null)

            return if (token.isNullOrEmpty()) {
                "NO_MEMBERSHIP".toByteArray(Charsets.UTF_8)
            } else {
                token.toByteArray(Charsets.UTF_8)
            }
        }
        return byteArrayOf(0x6F.toByte(), 0x00.toByte())
    }

    override fun onDeactivated(reason: Int) {}
}