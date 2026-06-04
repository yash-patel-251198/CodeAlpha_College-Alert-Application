package com.example.myapplication


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class AddEventActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etCategory: EditText
    private lateinit var etDate: EditText
    private lateinit var btnSave : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_event)

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etCategory = findViewById(R.id.etCategory)
        etDate = findViewById(R.id.etDate)
        btnSave = findViewById(R.id.btnSave)

        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val category = etCategory.text.toString().trim()
            val date = etDate.text.toString().trim()

            if (title.isEmpty() ||
                description.isEmpty() ||
                category.isEmpty() ||
                date.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val event = Event(
                title,
                description,
                category,
                date
            )

            val database = FirebaseDatabase.getInstance()
                .getReference("events")

            val eventId = database.push().key

            if (eventId == null) {
                Toast.makeText(
                    this,
                    "Unable to create event ID",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            database.child(eventId)
                .setValue(event)
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Event Added Successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
                .addOnFailureListener { e ->

                    Toast.makeText(
                        this,
                        "Firebase Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}