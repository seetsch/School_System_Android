package com.hasnain.studentsmanager.fragments


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.firebase.database.*
import com.hasnain.studentsmanager.activities.*
import com.hasnain.studentsmanager.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        database = FirebaseDatabase.getInstance("https://studentmanager-f345d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPreferences = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val userName = sharedPreferences.getString("username", "Guest")
        binding.tvName.text = "$userName!"

        countStudents() // Count students and update the TextView

        binding.cardAddStudent.setOnClickListener {
            startActivity(Intent(requireContext(), AddNewStudentActivity::class.java))
        }
        binding.cardViewStudents.setOnClickListener {
            startActivity(Intent(requireContext(), ViewStudentsActivity::class.java))
        }
        binding.cardPendingFee.setOnClickListener {
            startActivity(Intent(requireContext(), PendingFeeActivity::class.java))
        }
        binding.cardSubmittedFee.setOnClickListener {
            startActivity(Intent(requireContext(), SubmittedFeeActivity::class.java))
        }
    }

    private fun countStudents() {
        val studentsRef = database.child("Students")  // Replace "Students" with the actual node name if it's different
        studentsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val studentCount = snapshot.childrenCount
                binding.tvTotalStudents.text = studentCount.toString()
            }

            override fun onCancelled(error: DatabaseError) {
                binding.tvTotalStudents.text = "Error: ${error.message}"
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
