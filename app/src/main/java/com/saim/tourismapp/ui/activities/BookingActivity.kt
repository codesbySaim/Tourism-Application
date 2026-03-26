package com.saim.tourismapp.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saim.tourismapp.data.model.Booking
import com.saim.tourismapp.databinding.ActivityBookingBinding
import com.saim.tourismapp.viewmodel.BookingViewModel
import com.saim.tourismapp.viewmodel.ToursViewModel
import com.saim.tourismapp.viewmodel.UserViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class BookingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookingBinding
    private val bookingViewModel = BookingViewModel()
    private val uservViewModel = UserViewModel()
    private val tourViewModel = ToursViewModel()
    private var availableSeats: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tourId = intent.getStringExtra("tourId") ?: ""
        val userId = intent.getStringExtra("userId") ?: ""
        val tourName = intent.getStringExtra("tourName") ?: ""
        availableSeats = intent.getIntExtra("availableSeats", 0)

        binding.makeBookingButton.setOnClickListener {
            val seatsToBook = binding.seatsEditText.text.toString().toIntOrNull()
            if (seatsToBook == null || seatsToBook <= 0) {
                Toast.makeText(this, "Please enter a valid number of seats", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            } else if (
                seatsToBook > availableSeats
            ) {
                Toast.makeText(this, "Not enough seats available", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            makeBooking(userId, tourName, tourId, seatsToBook)
        }
        observeViewModel()
    }

    private fun makeBooking(userId: String, tourName: String, tourId: String, seatsToBook: Int) {
        val booking = Booking(
            bookingId = UUID.randomUUID().toString(),
            userId = userId,
            tourName = tourName,
            tourId = tourId,
            seats = seatsToBook
        )
        tourViewModel.updateSeats(tourId, availableSeats - seatsToBook)
        bookingViewModel.addBooking(booking)
        uservViewModel.bookTour(userId, tourId)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            bookingViewModel.addBookingSuccess.collectLatest { success ->
                if (success) {
                    Toast.makeText(this@BookingActivity, "Booking successful!", Toast.LENGTH_SHORT)
                        .show()
                    finish()
                } else {
                    bookingViewModel.errorMessage.collectLatest { error ->
                        Toast.makeText(
                            this@BookingActivity,
                            error ?: "Booking failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}
