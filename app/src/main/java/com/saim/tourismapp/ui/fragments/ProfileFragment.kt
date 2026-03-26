package com.saim.tourismapp.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.saim.tourismapp.R
import com.google.firebase.auth.FirebaseAuth
import com.bumptech.glide.Glide
import com.saim.tourismapp.ui.auth.LoginActivity

class ProfileFragment : Fragment() {

    private lateinit var profilePicture: ImageView
    private lateinit var userName: TextView
    private lateinit var userEmail: TextView
    private lateinit var logoutButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        profilePicture = view.findViewById(R.id.profile_picture)
        userName = view.findViewById(R.id.user_name)
        userEmail = view.findViewById(R.id.user_email)
        logoutButton = view.findViewById(R.id.logout_button)

        // Set user data (this would usually come from Firebase or another data source)
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            userName.text = currentUser.displayName ?: "Guest User"
            userEmail.text = currentUser.email ?: "Not Available"
            currentUser.photoUrl?.let {
                Glide.with(this).load(it).into(profilePicture)
            }
        } else {
            userName.text = "Guest User"
            userEmail.text = "Not Available"
            profilePicture.setImageResource(R.drawable.baseline_person_24)
        }

        // Logout button click listener
        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            requireContext().startActivity(intent)
            requireActivity().finish()
        }

        return view
    }
}
