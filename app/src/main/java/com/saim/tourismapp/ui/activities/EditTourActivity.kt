package com.saim.tourismapp.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.databinding.ActivityEditTourBinding
import com.saim.tourismapp.viewmodel.ToursViewModel
import kotlinx.coroutines.launch

class EditTourActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditTourBinding
    private val viewModel = ToursViewModel()
    private var tourId: String? = null
    private var tour: Tour? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTourBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the tour ID passed from the previous screen
        tourId = intent.getStringExtra("tourId")

        if (tourId != null) {
            tourId?.let { viewModel.getTourById(it) }
            binding.progressBar.visibility = android.view.View.VISIBLE
            binding.updateTourButton.isEnabled = false
            binding.updateTourButton.text = "Updating Tour"
            binding.tourNameEditText.isEnabled = false
            binding.descriptionEditText.isEnabled = false
            binding.locationEditText.isEnabled = false
            binding.seatsEditText.isEnabled = false
        }

        lifecycleScope.launch {
            viewModel.tour.collect { tour ->
                tour?.let {
                    this@EditTourActivity.tour = tour
                    binding.tourNameEditText.setText(it.name)
                    binding.descriptionEditText.setText(it.description)
                    binding.locationEditText.setText(it.location)
                    binding.seatsEditText.setText(it.availableSeats.toString())
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.updateTourButton.isEnabled = true
                    binding.updateTourButton.text = "Update Tour"
                    binding.tourNameEditText.isEnabled = true
                    binding.descriptionEditText.isEnabled = true
                    binding.locationEditText.isEnabled = true
                    binding.seatsEditText.isEnabled = true
                    this@EditTourActivity.tour = tour
                }
            }
        }

        lifecycleScope.launch {
            viewModel.errorMessage.collect { message ->
                message?.let {
                    Toast.makeText(this@EditTourActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.tourUpdateSuccess.collect { success ->
                if (success) {
                    Toast.makeText(
                        this@EditTourActivity,
                        "Tour updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()  // Close the activity on success
                }
            }
        }

        binding.updateTourButton.setOnClickListener {
            updateTour()
        }
    }


    private fun updateTour() {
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
        binding.updateTourButton.isEnabled = false

        tour?.name = tourName
        tour?.description = description
        tour?.location = location
        tour?.availableSeats = availableSeats

        // Pass the updated tour data to the ViewModel
        viewModel.updateTour(tourId!!, tour!!)
    }
}
