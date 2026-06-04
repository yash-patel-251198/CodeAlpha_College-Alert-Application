package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.content.Intent
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging
import android.view.View

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    private val eventList = ArrayList<Event>()
    private lateinit var btnAddEvent: Button
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val user = FirebaseAuth.getInstance().currentUser

        if (user != null) {

            val email = user.email

            Log.d("AUTH", "Logged in user: $email")

            isAdmin = email == "admin@college.com"

            Log.d("AUTH", "Admin Status: $isAdmin")

        } else {

            Log.d("AUTH", "No user logged in")

            isAdmin = false
        }

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        FirebaseMessaging.getInstance()
            .subscribeToTopic("students")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM", "Subscribed Successfully")
                } else {
                    Log.d("FCM", "Subscription Failed")
                }
            }

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {
                    return@addOnCompleteListener
                }

                val token = task.result

                Log.d("FCM_TOKEN", token)
            }

        FirebaseMessaging.getInstance()
            .subscribeToTopic("students")

        btnAddEvent =
            findViewById(R.id.btnAddEvent)

        if (!isAdmin) {
            btnAddEvent.visibility = View.GONE
        }

        btnAddEvent.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    AddEventActivity::class.java
                )
            )
        }

        recyclerView =
            findViewById(R.id.recyclerView)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        loadEvents()
    }

    private fun loadEvents() {

        val database =
            FirebaseDatabase.getInstance()
                .getReference("events")

        database.addValueEventListener(
            object : ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    eventList.clear()

                    for (eventSnapshot in snapshot.children) {

                        val event =
                            eventSnapshot.getValue(Event::class.java)

                        if (event != null) {
                            eventList.add(event)
                        }
                    }

                    recyclerView.adapter =
                        EventAdapter(eventList)
                }

                override fun onCancelled(error: DatabaseError) {}
            }
        )
    }
}