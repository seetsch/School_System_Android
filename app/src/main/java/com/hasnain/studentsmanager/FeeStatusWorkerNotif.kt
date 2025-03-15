import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.database.*
import com.hasnain.studentsmanager.utils.NotificationHelper
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class FeeStatusWorkerNotif(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    private val database: DatabaseReference = FirebaseDatabase.getInstance(
        "https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/"
    ).reference

    override fun doWork(): Result {
        val latch = CountDownLatch(1)  // Helps to wait for Firebase completion

        fetchNotSubmittedStudents(latch)

        // Wait for a maximum of 10 seconds for the operation to complete
        return if (latch.await(10, TimeUnit.SECONDS)) {
            Log.d("FeeStatusWorkerNotif", "Work completed successfully.")
            Result.success()
        } else {
            Log.e("FeeStatusWorkerNotif", "Work timed out.")
            Result.retry()
        }
    }

    private fun fetchNotSubmittedStudents(latch: CountDownLatch) {
        val statusRef = database.child("students_fee_status")

        statusRef.orderByChild("status").equalTo("not submitted")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val studentIds = mutableListOf<String>()
                    for (data in snapshot.children) {
                        data.key?.let { studentIds.add(it) }
                    }
                    if (studentIds.isNotEmpty()) {
                        fetchStudentDetails(studentIds)
                    }
                    latch.countDown()  // Signal that the operation is done
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FeeStatusWorkerNotif", "Database error: ${error.message}")
                    latch.countDown()  // Signal that the operation is done
                }
            })
    }

    private fun fetchStudentDetails(studentIds: List<String>) {
        val studentsRef = database.child("Students")
        for (studentId in studentIds) {
            studentsRef.child(studentId).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("name").getValue(String::class.java) ?: "Unknown"
                    val fee = snapshot.child("fee").getValue(String::class.java) ?: "N/A"
                    sendNotification(name, fee)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FeeStatusWorkerNotif", "Error fetching student details: ${error.message}")
                }
            })
        }
    }

    private fun sendNotification(studentName: String, feeAmount: String) {
        val message = "Fee Amount: $feeAmount"

        // Save notification in Firebase
        val notificationsRef = database.child("Notifications")
        val notificationId = notificationsRef.push().key ?: return
        val notification = mapOf(
            "studentName" to studentName,
            "message" to message,
            "timestamp" to System.currentTimeMillis()
        )
        notificationsRef.child(notificationId).setValue(notification)

        // Send push notification
        NotificationHelper.sendNotification(applicationContext, "⏳ Pending Fee: $studentName", message)
    }

}
