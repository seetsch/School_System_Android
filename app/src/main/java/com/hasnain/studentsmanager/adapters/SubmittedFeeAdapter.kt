package com.hasnain.studentsmanager.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hasnain.studentsmanager.Models.Student
import com.hasnain.studentsmanager.R

class SubmittedFeeAdapter(private var studentList: MutableList<Student>) :
    RecyclerView.Adapter<SubmittedFeeAdapter.StudentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_submitted, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]

        holder.tvStudentName.text = student.name ?: "Unknown"
        holder.tvFee.text = "Fee: ${student.fee ?: "N/A"}"
        holder.tvTime.text = "${student.Date ?: "N/A"} days ago"
    }

    override fun getItemCount(): Int = studentList.size

    fun updateList(newList: List<Student>) {
        studentList.clear()
        studentList.addAll(newList)
        notifyDataSetChanged()
    }

    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStudentName: TextView = itemView.findViewById(R.id.tv_student_name)
        val tvFee: TextView = itemView.findViewById(R.id.tv_student_fee)
        val tvTime: TextView = itemView.findViewById(R.id.tv_time)
    }
}
