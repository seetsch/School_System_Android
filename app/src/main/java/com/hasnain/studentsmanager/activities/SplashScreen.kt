package com.hasnain.studentsmanager.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.hasnain.studentsmanager.MainActivity
import com.hasnain.studentsmanager.R

class SplashScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash_screen)

        // Check session and navigate accordingly after a delay
        Handler().postDelayed({
            // Access SharedPreferences to check for user session
            val sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            val userName = sharedPreferences.getString("username", null)

            // If username exists, navigate to MainActivity, otherwise navigate to GetNameActivity
            if (userName != null) {
                // Session exists
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            } else {
                // No session found
                val intent = Intent(this, GetNameActivity::class.java)
                startActivity(intent)
            }

            // Finish SplashScreen so that it's not part of the back stack
            finish()
        }, 3000) // Delay for 3 seconds (3000 ms)
    }
}
