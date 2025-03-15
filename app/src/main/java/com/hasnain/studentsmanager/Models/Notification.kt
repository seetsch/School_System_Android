package com.hasnain.studentsmanager.Models
data class Notification(
    val studentName: String,
    val feeStatus: String,
    val time: String // You could use a more specific type like Date if needed
)

