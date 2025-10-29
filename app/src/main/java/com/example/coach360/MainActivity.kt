package com.example.coach360

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.EditText // You will need this import later

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This line connects the Kotlin file to your XML layout file
        setContentView(R.layout.activity_main)

        // For now, you don't need any more code here.
        // In the future, when you want to get the text from the box,
        // you will add code like this:
        //
        // val myTextBox = findViewById<EditText>(R.id.my_edit_text)
        // val userInput = myTextBox.text.toString()
    }
}