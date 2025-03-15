package com.hasnain.studentsmanager.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.hasnain.studentsmanager.MainActivity
import com.hasnain.studentsmanager.databinding.ActivityGetNameBinding

class GetNameActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGetNameBinding
    private lateinit var name: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGetNameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE)

        binding.loginBtn.setOnClickListener {
            name = binding.etName.editText?.text.toString().trim()

            if (name.isNotEmpty()) {
                // Save name in SharedPreferences
                val editor = sharedPreferences.edit()
                editor.putString("username", name)
                editor.apply()

                // Move to another activity (e.g., MainActivity)
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }
}
