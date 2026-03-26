package com.saim.tourismapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.saim.tourismapp.MainActivity
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.databinding.ActivityCreateTourBinding
import com.saim.tourismapp.viewmodel.ToursViewModel
import kotlinx.coroutines.launch

class CreateTourActivity : AppCompatActivity() {
    private val viewModel = ToursViewModel()
    private lateinit var binding: ActivityCreateTourBinding
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTourBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            viewModel.errorMessage.collect { message ->
                message?.let {
                    Toast.makeText(this@CreateTourActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.tourCreationSuccess.collect { success ->
                if (success) {
                    Toast.makeText(this@CreateTourActivity, "Tour created successfully", Toast.LENGTH_SHORT).show()
                    navigateBackToMainActivity()  // Navigate back to MainActivity on success
                }
            }
        }

        binding.createTourButton.setOnClickListener {
            createTour()
        }
    }

    private fun createTour() {
        val tourName = binding.tourNameEditText.text.toString().trim()
        val description = binding.descriptionEditText.text.toString().trim()
        val location = binding.locationEditText.text.toString().trim()
        val seats = binding.seatsEditText.text.toString().trim()

        if (tourName.isEmpty() || description.isEmpty() || location.isEmpty() || seats.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val availableSeats = seats.toIntOrNull()
        if (availableSeats == null || availableSeats <= 0) {
            Toast.makeText(this, "Invalid seat count", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.createTourButton.isEnabled = false

        val tour = Tour(
            name = tourName,
            description = description,
            location = location,
            availableSeats = availableSeats
        )

        viewModel.addTour(tour)
    }

    private fun navigateBackToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()  // Close the current activity
    }
}
