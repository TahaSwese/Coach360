package com.example.coach360.ui.gyms

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

class GymNfcApduService : HostApduService() {
    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray? {
        // Return null or empty response for now. This will be updated in the future.
        return null
    }

    override fun onDeactivated(reason: Int) {
        // Handle deactivation here. This will be updated in the future.
    }
}
