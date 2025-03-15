package com.hasnain.studentsmanager.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hasnain.studentsmanager.Models.Notification
import com.hasnain.studentsmanager.R

class NotificationAdapter(private var notifications: MutableList<Notification>) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        holder.bind(notification)
    }

    override fun getItemCount(): Int = notifications.size

    // This function allows updating the list in the adapter
    fun updateNotifications(newNotifications: List<Notification>) {
        notifications.clear()
        notifications.addAll(newNotifications)
        notifyDataSetChanged()
    }

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val studentName: TextView = itemView.findViewById(R.id.tv_student_name_notif)
        private val feeStatus: TextView = itemView.findViewById(R.id.tv_not_submitted_fee_notif)
        private val time: TextView = itemView.findViewById(R.id.tv_time_notif)

        fun bind(notification: Notification) {
            studentName.text = notification.studentName
            feeStatus.text = notification.feeStatus
            time.text = notification.time
        }
    }
}
