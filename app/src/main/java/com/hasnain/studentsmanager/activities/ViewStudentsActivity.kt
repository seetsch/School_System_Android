package com.hasnain.studentsmanager.activities

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.hasnain.studentsmanager.R
import com.hasnain.studentsmanager.databinding.ActivitySubmittedFeeBinding
import com.hasnain.studentsmanager.databinding.ActivityViewStudentsBinding

class ViewStudentsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityViewStudentsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityViewStudentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

       binding.backButton.setOnClickListener {
            finish()  // Close this activity and go back to the previous one
        }
//        val playgroupToFourth: LinearLayout = findViewById(R.id.playgroup_to_fourth)
//        val fiveToEight: LinearLayout = findViewById(R.id.five_to_eight)
//        val nineToTwelve: LinearLayout = findViewById(R.id.nine_to_tweleve)

        binding.playgroupToFourth.setOnClickListener { openStudentList("Play group to 4th") }
        binding.fiveToEight.setOnClickListener { openStudentList("5th to 8th") }
        binding.nineToTweleve.setOnClickListener { openStudentList("9th to 12th") }
    }

    private fun openStudentList(classCategory: String) {
        val intent = Intent(this, ViewStudentsList::class.java)
        intent.putExtra("class_category", classCategory)
        startActivity(intent)
    }
}
