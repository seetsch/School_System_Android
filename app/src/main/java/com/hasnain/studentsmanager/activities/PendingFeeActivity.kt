package com.hasnain.studentsmanager.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.FirebaseDatabase
import com.hasnain.studentsmanager.Models.Student
import com.hasnain.studentsmanager.adapters.StudentAdapter
import com.hasnain.studentsmanager.databinding.ActivityPendingFeeBinding

class PendingFeeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPendingFeeBinding
    private lateinit var studentList: MutableList<Student>
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inflate binding
        binding = ActivityPendingFeeBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.backButton.setOnClickListener {
            finish()  // Close this activity and go back to the previous one
        }


        studentList = mutableListOf()
        adapter = StudentAdapter(this, studentList)

        binding.recView.layoutManager = LinearLayoutManager(this)
        binding.recView.adapter = adapter

        fetchStudentsWithFeeStatus()
    }

    private fun fetchStudentsWithFeeStatus() {
        showLoading(true)

        val feeStatusRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("students_fee_status")

        feeStatusRef.get().addOnSuccessListener { snapshot ->
            for (statusSnapshot in snapshot.children) {
                val status = statusSnapshot.child("status").value.toString()
                val studentId = statusSnapshot.key ?: continue

                // Only add students with "not submitted" status
                if (status == "not submitted") {
                    val studentRef = FirebaseDatabase.getInstance(
                        "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
                    ).getReference("Students").child(studentId)

                    studentRef.get().addOnSuccessListener { studentSnapshot ->
                        val student = studentSnapshot.getValue(Student::class.java)
                        student?.let {
                            studentList.add(it)
                            adapter.notifyDataSetChanged()
                        }
                    }
                }
            }
            showLoading(false)
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load students", Toast.LENGTH_SHORT).show()
            showLoading(false)
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.loadingAnimation.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.recView.visibility = if (isLoading) View.GONE else View.VISIBLE
    }
}
