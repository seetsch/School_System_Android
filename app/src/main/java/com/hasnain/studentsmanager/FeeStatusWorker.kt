package com.hasnain.studentsmanager

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class FeeStatusWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        Log.d("FeeStatusWorker", "Worker started")
        Toast.makeText(this.applicationContext, "Worker started", Toast.LENGTH_SHORT).show()
        checkAndMarkFeeStatus()
        return Result.success()
    }

    private fun checkAndMarkFeeStatus() {
        val currentDay = getCurrentDay()
        Log.d("FeeStatusWorker", "Current day: $currentDay")

        val databaseRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("Students")

        databaseRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                for (studentSnapshot in snapshot.children) {
                    val studentId = studentSnapshot.key ?: continue
                    val feeDueDate = studentSnapshot.child("date").value.toString()
                    Log.d("FeeStatusWorker", "Student $studentId due date: $feeDueDate")

                    if (currentDay == feeDueDate) {
                        Log.d("FeeStatusWorker", "Due date matches for student $studentId")
                        updateFeeStatus(studentId)
                    }
                }
            } else {
                Log.d("FeeStatusWorker", "No students found.")
            }
        }.addOnFailureListener { exception ->
            Log.e("FeeStatusWorker", "Failed to fetch students data", exception)
        }
    }

    private fun getCurrentDay(): String {
        val sdf = SimpleDateFormat("d", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun updateFeeStatus(studentId: String) {
        val statusRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("students_fee_status").child(studentId)

        val statusMap = mapOf("status" to "not submitted")

        statusRef.setValue(statusMap)
            .addOnSuccessListener {
                Log.d("FeeStatusWorker", "Fee status updated for student: $studentId")
            }
            .addOnFailureListener { exception ->
                Log.e("FeeStatusWorker", "Failed to update fee status for student: $studentId", exception)
            }
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}