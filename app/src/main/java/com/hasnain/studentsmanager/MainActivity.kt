package com.hasnain.studentsmanager


import FeeStatusWorkerNotif
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.*
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.hasnain.studentsmanager.databinding.ActivityMainBinding
import com.hasnain.studentsmanager.fragments.DashboardFragment
import com.hasnain.studentsmanager.fragments.NotificationsFragment
import com.hasnain.studentsmanager.fragments.ProfileFragment
import com.hasnain.studentsmanager.fragments.StudentsFeeFragment
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        scheduleDailyFeeCheck(this)
        scheduleDailyFeeCheckNotif()

        val sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val userName = sharedPreferences.getString("username", "Guest") // Default: "Guest"



        // Set up bottom navigation view using binding
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(DashboardFragment())
                    setIcons(R.id.nav_home)
                    true
                }

                R.id.nav_notification -> {
                    loadFragment(NotificationsFragment())
                    setIcons(R.id.nav_notification)
                    true
                }

                else -> false
            }
        }

        // Load default fragment
        loadFragment(DashboardFragment())
        setIcons(R.id.nav_home)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment) // Ensure fragment_container exists in the layout
            .commit()
    }

    private fun setIcons(selectedItemId: Int) {
        // Reset icons for all menu items and highlight the selected one
        binding.bottomNavigation.menu.findItem(R.id.nav_home).icon = ContextCompat.getDrawable(this, if (selectedItemId == R.id.nav_home) R.drawable.ic_home_selected else R.drawable.ic_home)
//        binding.bottomNavigation.menu.findItem(R.id.nav_reports).icon = ContextCompat.getDrawable(this, if (selectedItemId == R.id.nav_reports) R.drawable.ic_reports_selected else R.drawable.ic_reports)
        binding.bottomNavigation.menu.findItem(R.id.nav_notification).icon = ContextCompat.getDrawable(this, if (selectedItemId == R.id.nav_notification) R.drawable.ic_notif_selected else R.drawable.ic_notifications)
//        binding.bottomNavigation.menu.findItem(R.id.nav_profile).icon = ContextCompat.getDrawable(this, if (selectedItemId == R.id.nav_profile) R.drawable.ic_profile_selected else R.drawable.ic_user)
    }
    private fun scheduleDailyFeeCheck(context: Context) {
        val workRequest = PeriodicWorkRequest.Builder(
            FeeStatusWorker::class.java,
            1, TimeUnit.DAYS // Run every day
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED) // Only run when network is available
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "FeeStatusWorker",
            ExistingPeriodicWorkPolicy.REPLACE,  // Replace the existing worker if already scheduled
            workRequest
        )  }

//    // Calculate delay until midnight
//    private fun calculateInitialDelay(): Long {
//        val now = Calendar.getInstance()
//        val nextRun = Calendar.getInstance().apply {
//            set(Calendar.HOUR_OF_DAY, 0)
//            set(Calendar.MINUTE, 0)
//            set(Calendar.SECOND, 0)
//            set(Calendar.MILLISECOND, 0)
//            add(Calendar.DAY_OF_MONTH, 1)
//        }
//        return nextRun.timeInMillis - now.timeInMillis
//    }



    private fun scheduleDailyFeeCheckNotif() {
        val workRequest = PeriodicWorkRequestBuilder<FeeStatusWorkerNotif>(1, TimeUnit.DAYS)
            .setInitialDelay(1, TimeUnit.HOURS) // Runs after 1-hour delay
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED) // Only run when network is available
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "fee_status_check_notif",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }


}