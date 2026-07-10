package com.example.coach360.ui.chat

import android.app.KeyguardManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.example.coach360.base.BaseActivity
import com.example.coach360.utils.calls.CallManager
import com.example.coach360.language.AppTextLayout


@Suppress("DEPRECATION")
class CallActivity : BaseActivity() {

    companion object {
        var isRingtoneMuted = mutableStateOf(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isRingtoneMuted.value = false

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        setShowWhenLocked(true)
        setTurnScreenOn(true)

        // Try-Catch prevents crash if OS blocks keyguard dismiss
        try {
            val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } catch (e: Exception) { e.printStackTrace() }

        CallManager.listenForCalls()

        val callerName = intent.getStringExtra("CALLER_NAME") ?: "Someone"
        val callerImage = intent.getStringExtra("CALLER_IMAGE") ?: ""
        val roomName = intent.getStringExtra("ROOM_NAME") ?: ""
        val callerId = intent.getStringExtra("CALLER_ID") ?: ""
        val action = intent.getStringExtra("ACTION") ?: "INCOMING"
        val isVideoCall = intent.getBooleanExtra("IS_VIDEO_CALL", true)

        //Log.d("CallDebug", "CallActivity onCreate() Fired! Action: $action | Caller: $callerName | isVideo: $isVideoCall")

        setContent {
            AppTextLayout {
                CallRenderScreen(
                    callerName = callerName,
                    callerImage = callerImage,
                    roomName = roomName,
                    callerId = callerId,
                    initialAction = action,
                    isVideoCall = isVideoCall,
                    onEndCall = { finish() }
                )
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            isRingtoneMuted.value = true
            return false
        }
        return super.onKeyDown(keyCode, event)
    }
}