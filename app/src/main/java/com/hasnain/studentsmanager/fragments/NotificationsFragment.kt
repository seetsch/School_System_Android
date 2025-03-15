package com.hasnain.studentsmanager.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import com.hasnain.studentsmanager.Models.Notification
import com.hasnain.studentsmanager.R
import com.hasnain.studentsmanager.adapters.NotificationAdapter

class NotificationsFragment : Fragment() {

    private lateinit var notificationRecyclerView: RecyclerView
    private lateinit var notificationAdapter: NotificationAdapter
    private lateinit var database: DatabaseReference
    private val notificationsList = mutableListOf<Notification>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_notifications, container, false)

        notificationRecyclerView = rootView.findViewById(R.id.rec_view_notification)
        notificationRecyclerView.layoutManager = LinearLayoutManager(context)

        notificationAdapter = NotificationAdapter(notificationsList)
        notificationRecyclerView.adapter = notificationAdapter

        fetchNotifications()

        return rootView
    }
    private fun fetchNotifications() {
        database = FirebaseDatabase.getInstance("https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference

        val notificationsRef = database.child("Notifications")

        notificationsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                notificationsList.clear()

                for (notification in snapshot.children) {
                    val studentName = notification.child("studentName").getValue(String::class.java) ?: "Unknown"
                    val message = notification.child("message").getValue(String::class.java) ?: "No details"
                    val timestamp = notification.child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis()

                    notificationsList.add(Notification(studentName, message, "Just now"))  // Format timestamp properly if needed
                }

                notificationAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to read notifications: ${error.message}")
            }
        })
    }

}
