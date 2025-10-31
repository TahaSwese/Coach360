package com.example.coach360

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class Welcome : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This line connects the Kotlin file to your XML layout file
        setContentView(R.layout.welcome)

        // For now, you don't need any more code here.
        // In the future, when you want to get the text from the box,
        // you will add code like this:
        //
        // val myTextBox = findViewById<EditText>(R.id.my_edit_text)
        // val userInput = myTextBox.text.toString()
    }
}