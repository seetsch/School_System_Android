package com.hasnain.studentsmanager.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import com.hasnain.studentsmanager.Models.Student
import com.hasnain.studentsmanager.R

class StudentAdapter(private val context: Context, private val studentList: MutableList<Student>)
    : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_pending_fee, parent, false)
        return StudentViewHolder(view)
    }
    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]

        holder.tvStudentName.text = student.name
        holder.tvFee.text = student.fee

        val feeStatusRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("students_fee_status").child(student.id.toString())

        feeStatusRef.get().addOnSuccessListener { snapshot ->
            val feeStatus = snapshot.child("status").value.toString()
            if (feeStatus == "not submitted") {
                holder.tvTime.text = "1 day late"
                holder.btnMarkSubmitted.visibility = View.VISIBLE
                holder.btnMarkSubmitted.setOnClickListener {
                    showConfirmDialog(student.id.toString())
                }
            } else {
                holder.tvTime.text = "Submitted"
                holder.btnMarkSubmitted.visibility = View.GONE
            }
        }
    }


    override fun getItemCount(): Int {
        return studentList.size
    }

    private fun markFeeAsSubmitted(studentId: String) {
        val feeStatusRef = FirebaseDatabase.getInstance(
            "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
        ).getReference("students_fee_status").child(studentId)
        feeStatusRef.setValue(mapOf("status" to "submitted")).addOnSuccessListener {
            Toast.makeText(context, "Fee status marked as submitted", Toast.LENGTH_SHORT).show()
            // Update the UI or data accordingly
        }
    }
    private fun showConfirmDialog(studentId: String) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)
        val alertDialog = android.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btn_confirm)

        btnCancel.setOnClickListener {
            alertDialog.dismiss()
        }

        btnConfirm.setOnClickListener {
            markFeeAsSubmitted(studentId)
            alertDialog.dismiss()
        }

        alertDialog.show()
    }


    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStudentName: TextView = itemView.findViewById(R.id.tv_student_name)
        val tvFee: TextView = itemView.findViewById(R.id.tv_fee)
        val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        val btnMarkSubmitted: Button = itemView.findViewById(R.id.btn_mark_submitted)
    }
}
