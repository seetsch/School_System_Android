package com.hasnain.studentsmanager.adapters

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import com.hasnain.studentsmanager.Models.Student
import com.hasnain.studentsmanager.R
import com.google.android.material.textfield.TextInputEditText

class ExpandableAdapter(
    private val studentList: MutableList<Student> // Changed to MutableList to allow editing
) : RecyclerView.Adapter<ExpandableAdapter.ViewHolder>() {

    private val expandedStates = BooleanArray(studentList.size)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_students, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = studentList[position]
        val isExpanded = expandedStates[position]

        holder.tvStudentName.text = student.name
        holder.tvClass.text = "Class: ${student.className}"
        holder.tvStudentFee.text = "Fee: ${student.fee}"

        holder.btnLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE
        val icon = if (isExpanded) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down
        holder.arrowIcon.setImageDrawable(ContextCompat.getDrawable(holder.itemView.context, icon))

        holder.arrowIcon.setOnClickListener {
            expandedStates[position] = !expandedStates[position]
            notifyItemChanged(position)
        }

        holder.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog(holder.itemView, position , student)
        }

        holder.btnEdit.setOnClickListener {
            showEditStudentDialog(holder.itemView, student, position)
        }
    }

    override fun getItemCount(): Int = studentList.size

    private fun showDeleteConfirmationDialog(view: View, position: Int, student: Student) {
        val dialogView = LayoutInflater.from(view.context).inflate(R.layout.dialog_confirm_delete, null)
        val dialog = AlertDialog.Builder(view.context)
            .setView(dialogView)
            .create()

        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btn_confirm)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnConfirm.setOnClickListener {

            val databaseRef = FirebaseDatabase.getInstance(
                "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Students")
            databaseRef.child(student.id.toString()).removeValue()  // Make sure `student.id` is a valid key in Firebase
                .addOnSuccessListener {
                    studentList.removeAt(position)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, studentList.size)
                    Toast.makeText(view.context, "Student data deleted from Firebase", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(view.context, "Failed to delete student from Firebase", Toast.LENGTH_SHORT).show()
                }
            dialog.dismiss()
        }

        dialog.show()
    }


    @SuppressLint("MissingInflatedId")
    private fun showEditStudentDialog(view: View, student: Student, position: Int) {
        val dialogView = LayoutInflater.from(view.context).inflate(R.layout.dialog_edit_student, null)
        val dialog = AlertDialog.Builder(view.context)
            .setView(dialogView)
            .create()

        val id = student.id
        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_name)
        val etClass = dialogView.findViewById<TextInputEditText>(R.id.et_class)
        val etFee = dialogView.findViewById<TextInputEditText>(R.id.et_fee)
        val etDate = dialogView.findViewById<TextInputEditText>(R.id.date)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btn_save)

        // Pre-fill the current student details

        etName.setText(student.name)
        etClass.setText(student.className)
        etFee.setText(student.fee)
        etDate.setText(student.Date)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            val newClass = etClass.text.toString().trim()
            val newFee = etFee.text.toString().trim()
            val newDate = etDate.text.toString().trim()

            if (newName.isNotEmpty() && newClass.isNotEmpty() && newFee.isNotEmpty()) {
                val updatedStudent = Student(id, newName, newClass, newDate, newFee)

                // Update in Firebase
                val databaseRef = FirebaseDatabase.getInstance(
                    "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("Students")
                databaseRef.child(student.id.toString()).setValue(updatedStudent)
                    .addOnSuccessListener {
                        studentList[position] = updatedStudent
                        notifyItemChanged(position)
                        Toast.makeText(view.context, "Student data updated", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                    .addOnFailureListener {
                        Toast.makeText(view.context, "Failed to update data", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(view.context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStudentName: TextView = itemView.findViewById(R.id.tv_student_name)
        val tvClass: TextView = itemView.findViewById(R.id.tv_class)
        val tvStudentFee: TextView = itemView.findViewById(R.id.tv_student_fee)
        val arrowIcon: ImageView = itemView.findViewById(R.id.arrow)
        val btnLayout: RelativeLayout = itemView.findViewById(R.id.btn_layout)
        val btnEdit: LinearLayout = itemView.findViewById(R.id.btn_edit)
        val btnDelete: LinearLayout = itemView.findViewById(R.id.btn_delete)
    }
}
