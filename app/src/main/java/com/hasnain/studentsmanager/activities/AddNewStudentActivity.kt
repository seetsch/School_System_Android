package com.hasnain.studentsmanager.activities
import android.R
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.hasnain.studentsmanager.databinding.ActivityAddNewStudentBinding

class AddNewStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNewStudentBinding
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddNewStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).reference.child("Students")

        setupClassSpinner() // Initialize the spinner

        binding.loginBtn.setOnClickListener {
            addNewStudent()
        }
    }
    private fun setupClassSpinner() {
        val classOptions = listOf("Select Class","Playgroup", "Nursery", "KG", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12")
        val adapter = ArrayAdapter(this, R.layout.simple_spinner_dropdown_item, classOptions)
        binding.classSpinner.adapter = adapter
    }


    private fun addNewStudent() {
        val studentName = binding.signinEmailAddress.editText?.text.toString().trim()
        val studentClass = binding.classSpinner.selectedItem.toString() // Get selected class
        val studentFee = binding.fee.editText?.text.toString().trim()
        val currentDate = binding.date.editText?.text.toString().trim()

        if (studentName.isEmpty() || studentClass == "Select Class" || studentFee.isEmpty() || currentDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.loginBtn.isEnabled = false
        binding.loginBtn.setBackgroundColor(Color.GRAY)

        val studentId = database.push().key ?: return

        val studentData = hashMapOf(
            "id" to studentId,
            "name" to studentName,
            "className" to studentClass,
            "fee" to studentFee,
            "Date" to currentDate
        )

        database.child(studentId).setValue(studentData)
            .addOnSuccessListener {
                Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show()
                clearInputFields()
                updateFeeStatus(studentId)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to add student: ${e.message}", Toast.LENGTH_SHORT).show()
                enableAddButton()
            }
    }


    private fun updateFeeStatus(studentId: String) {
        val statusRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("students_fee_status").child(studentId)

        val statusMap = mapOf("status" to "not submitted")

        statusRef.setValue(statusMap)
            .addOnSuccessListener {
                Log.d("FeeStatusWorker", "Fee status updated for student: $studentId")
                enableAddButton() // Re-enable the button after success
            }
            .addOnFailureListener { exception ->
                Log.e("FeeStatusWorker", "Failed to update fee status for student: $studentId", exception)
                enableAddButton() // Re-enable even if the fee status update fails
            }
    }

    private fun clearInputFields() {
        binding.signinEmailAddress.editText?.text?.clear()
        binding.fee.editText?.text?.clear()
        binding.date.editText?.text?.clear()
        binding.classSpinner.setSelection(0) // Reset spinner to "Select Class"
    }



    private fun enableAddButton() {
        binding.loginBtn.isEnabled = true
        binding.loginBtn.setBackgroundColor(Color.parseColor("#2355C4")) // Restore original color (adjust the hex code to your button's original color)
    }
}
