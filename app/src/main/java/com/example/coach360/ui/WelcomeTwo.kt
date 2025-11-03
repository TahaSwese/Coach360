package com.example.coach360.ui

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.NumberPicker
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.coach360.R
import com.google.android.material.textfield.TextInputLayout


class WelcomeTwo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_two)


        // View references
        val imageView = findViewById<ImageView>(R.id.imageView2)
        val welcomeTextView = findViewById<TextView>(R.id.welcome)
        val usernameInputLayout = findViewById<TextInputLayout>(R.id.usernameInputLayout)
        val ageSelectorTextView = findViewById<TextView>(R.id.ageSelectorTextView)
        val weightSelectorTextView = findViewById<TextView>(R.id.weightSelectorTextView)
        val weightUnitSpinner = findViewById<Spinner>(R.id.weightUnitSpinner)
        val heightSelectorTextView = findViewById<TextView>(R.id.heightSelectorTextView)
        val heightUnitSpinner = findViewById<Spinner>(R.id.heightUnitSpinner)
        val nextButton = findViewById<Button>(R.id.nextButton1)
        val backButton = findViewById<Button>(R.id.BackButton)

        // Initially hide all views to prepare for animation
        val viewsToAnimate = listOf(imageView, welcomeTextView, usernameInputLayout, ageSelectorTextView,
            weightSelectorTextView, weightUnitSpinner, heightSelectorTextView, heightUnitSpinner, nextButton, backButton)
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
            val welcomeAnimator = createAnimator(welcomeTextView)
            val usernameAnimator = createAnimator(usernameInputLayout)
            val ageAnimator = createAnimator(ageSelectorTextView)

            val weightGroupAnimator = AnimatorSet().apply {
                playTogether(createAnimator(weightSelectorTextView), createAnimator(weightUnitSpinner))
            }

            val heightGroupAnimator = AnimatorSet().apply {
                playTogether(createAnimator(heightSelectorTextView), createAnimator(heightUnitSpinner))
            }

            val buttonGroupAnimator = AnimatorSet().apply {
                playTogether(createAnimator(nextButton), createAnimator(backButton))
            }

            val formAnimators = AnimatorSet().apply {
                playSequentially(
                    welcomeAnimator,
                    usernameAnimator,
                    ageAnimator,
                    weightGroupAnimator,
                    heightGroupAnimator,
                    buttonGroupAnimator
                )
            }

            // 3. Play image fade-in, then the rest of the animations
            AnimatorSet().apply {
                play(formAnimators).after(imageFadeIn)
                start()
            }
        }

        nextButton.setOnClickListener {
            val intent = Intent(this, WelcomeThree::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
        }

        backButton.setOnClickListener {
            val intent = Intent(this, WelcomeOne::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
            finish()
        }

        findViewById<TextView>(R.id.ageSelectorTextView).setOnClickListener {
            showNumberPickerDialog("Select Age", 1, 100, 25) { selectedValue ->
                findViewById<TextView>(R.id.ageSelectorTextView).text = selectedValue.toString()
            }
        }

        findViewById<TextView>(R.id.weightSelectorTextView).setOnClickListener {
            showNumberPickerDialog("Select Weight", 30, 200, 70) { selectedValue ->
                findViewById<TextView>(R.id.weightSelectorTextView).text = selectedValue.toString()
            }
        }

        findViewById<TextView>(R.id.heightSelectorTextView).setOnClickListener {
            val selectedUnit = heightUnitSpinner.selectedItem.toString()
            if (selectedUnit == "cm") {
                showNumberPickerDialog("Select Height", 100, 250, 170) { selectedValue ->
                    findViewById<TextView>(R.id.heightSelectorTextView).text = "$selectedValue cm"
                }
            } else { // "ft"
                showHeightPickerDialog { feet, inches ->
                    findViewById<TextView>(R.id.heightSelectorTextView).text = "$feet ft $inches in"
                }
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            showLeaveConfirmationDialog()
        }
    }

    private fun showNumberPickerDialog(title: String, min: Int, max: Int, defaultValue: Int, onValueSelected: (Int) -> Unit) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_picker)

        val window = dialog.window
        window?.let {
            it.setGravity(Gravity.CENTER)
            it.setWindowAnimations(R.style.DialogAnimation)
            it.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            it.setBackgroundDrawableResource(android.R.color.transparent)
        }

        dialog.findViewById<TextView>(R.id.dialogTitle).text = title

        val numberPicker = dialog.findViewById<NumberPicker>(R.id.agePicker)
        numberPicker.minValue = min
        numberPicker.maxValue = max
        numberPicker.value = defaultValue

        val confirmButton = dialog.findViewById<Button>(R.id.confirmButton)
        confirmButton.setOnClickListener {
            onValueSelected(numberPicker.value)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showHeightPickerDialog(onValueSelected: (Int, Int) -> Unit) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_height_picker)

        val window = dialog.window
        window?.let {
            it.setGravity(Gravity.CENTER)
            it.setWindowAnimations(R.style.DialogAnimation)
            it.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            it.setBackgroundDrawableResource(android.R.color.transparent)
        }

        val feetPicker = dialog.findViewById<NumberPicker>(R.id.feetPicker)
        feetPicker.minValue = 3
        feetPicker.maxValue = 8
        feetPicker.value = 5

        val inchesPicker = dialog.findViewById<NumberPicker>(R.id.inchesPicker)
        inchesPicker.minValue = 0
        inchesPicker.maxValue = 11
        inchesPicker.value = 7

        val confirmButton = dialog.findViewById<Button>(R.id.confirmButton)
        confirmButton.setOnClickListener {
            onValueSelected(feetPicker.value, inchesPicker.value)
            dialog.dismiss()
        }

        dialog.show()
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