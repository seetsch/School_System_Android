package com.hasnain.studentsmanager.activities

import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.hasnain.studentsmanager.Models.Student
import com.hasnain.studentsmanager.adapters.ExpandableAdapter
import com.hasnain.studentsmanager.databinding.ActivityViewStudentsListBinding

class ViewStudentsList : AppCompatActivity() {

    private lateinit var binding: ActivityViewStudentsListBinding
    private lateinit var adapter: ExpandableAdapter
    private lateinit var studentList: MutableList<Student>
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inflate the layout using View Binding
        binding = ActivityViewStudentsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener {
            finish()  // Close this activity and go back to the previous one
        }


        binding.recView.layoutManager = LinearLayoutManager(this)

        val classCategory = intent.getStringExtra("class_category") ?: ""

        studentList = mutableListOf()
        database = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).reference.child("Students")

        fetchStudents(classCategory)
    }

    private fun fetchStudents(classCategory: String) {
        // Show loading animation
        binding.loadingAnimation.visibility = LottieAnimationView.VISIBLE
        binding.recView.visibility = RecyclerView.GONE

        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                studentList.clear()
                for (studentSnapshot in snapshot.children) {
                    val student = studentSnapshot.getValue(Student::class.java)
                    if (student != null && isStudentInCategory(student.className, classCategory)) {
                        studentList.add(student)
                    }
                }
                adapter = ExpandableAdapter(studentList)
                binding.recView.adapter = adapter

                // Hide loading animation and show the RecyclerView
                binding.loadingAnimation.visibility = LottieAnimationView.GONE
                binding.recView.visibility = RecyclerView.VISIBLE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ViewStudentsList, "Failed to load students", Toast.LENGTH_SHORT).show()
                binding.loadingAnimation.visibility = LottieAnimationView.GONE
            }
        })
    }

    private fun isStudentInCategory(studentClass: String, category: String): Boolean {
        return when (category) {
            "Play group to 4th" -> studentClass in listOf("Playgroup", "Nursery", "KG", "1", "2", "3", "4")
            "5th to 8th" -> studentClass in listOf("5", "6", "7", "8")
            "9th to 12th" -> studentClass in listOf("9", "10", "11", "12")
            else -> false
        }
    }
}
