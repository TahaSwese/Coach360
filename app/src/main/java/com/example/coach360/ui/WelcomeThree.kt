package com.example.coach360.ui

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.coach360.R

class WelcomeThree : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_three)

        // View references
        val imageView = findViewById<ImageView>(R.id.imageView3)
        val genderTextView = findViewById<TextView>(R.id.genderTextView)
        val genderRadioGroup = findViewById<RadioGroup>(R.id.genderRadioGroup)
        val nextButton = findViewById<Button>(R.id.nextButton3)
        val backButton = findViewById<Button>(R.id.backButton3)

        // Initially hide all views to prepare for animation
        val viewsToAnimate = listOf(imageView, genderTextView, genderRadioGroup, nextButton, backButton)
        viewsToAnimate.forEach { it.alpha = 0f }

        // Run animations after layout is drawn
        imageView.post {
            // 1. Image fades in first
            val imageFadeIn = ObjectAnimator.ofFloat(imageView, View.ALPHA, 1f).apply {
                duration = 800
                interpolator = AccelerateDecelerateInterpolator()
            }

            // Helper to create a slide-down and fade-in animation
            fun createAnimator(view: View): Animator {
                view.translationY = -75f // Start from above
                val slideDown = ObjectAnimator.ofFloat(view, "translationY", 0f)
                val fadeIn = ObjectAnimator.ofFloat(view, "alpha", 1f)
                return AnimatorSet().apply {
                    playTogether(slideDown, fadeIn)
                    duration = 400
                    interpolator = AccelerateDecelerateInterpolator()
                }
            }

            // 2. Create animators for the rest of the views
            val genderTextAnimator = createAnimator(genderTextView)
            val radioGroupAnimator = createAnimator(genderRadioGroup)
            val buttonGroupAnimator = AnimatorSet().apply {
                playTogether(createAnimator(nextButton), createAnimator(backButton))
            }

            val formAnimators = AnimatorSet().apply {
                playSequentially(
                    genderTextAnimator,
                    radioGroupAnimator,
                    buttonGroupAnimator
                )
            }

            // 3. Play image fade-in, then the rest of the animations
            AnimatorSet().apply {
                play(formAnimators).after(imageFadeIn)
                start()
            }
        }

        backButton.setOnClickListener {
            val intent = Intent(this, WelcomeTwo::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
            finish()
        }

        // TODO: Replace with your next activity
        nextButton.setOnClickListener {
            // val intent = Intent(this, WelcomeFour::class.java)
            // startActivity(intent)
            // overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
        }

        onBackPressedDispatcher.addCallback(this) {
            showLeaveConfirmationDialog()
        }
    }

    private fun showLeaveConfirmationDialog() {
        AlertDialog.Builder(this, R.style.AnimatedDialog)
            .setMessage("Are you sure you want to leave?")
            .setPositiveButton("Yes") { _, _ ->
                finishAffinity()
            }
            .setNegativeButton("No", null)
            .show()
    }
}