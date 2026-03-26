package com.saim.tourismapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.saim.tourismapp.data.model.Booking
import com.saim.tourismapp.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel(private val bookingRepository: BookingRepository = BookingRepository()) : ViewModel() {

    // State flows for bookings
    private val _addBookingSuccess = MutableStateFlow(false)
    val addBookingSuccess: StateFlow<Boolean> get() = _addBookingSuccess

    private val _userBookings = MutableStateFlow<List<Booking>?>(null)
    val userBookings: StateFlow<List<Booking>?> get() = _userBookings

    private val _tourBookings = MutableStateFlow<List<Booking>?>(null)
    val tourBookings: StateFlow<List<Booking>?> get() = _tourBookings

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage


    fun listenToBookingsByUser(userId: String) {
        FirebaseFirestore.getInstance().collection("Bookings")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _errorMessage.value = e.message
                    return@addSnapshotListener
                }

                val bookings = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(Booking::class.java)
                } ?: emptyList()

                _userBookings.value = bookings
            }
    }

    fun cancelBooking(bookingId: String, userId: String) {
        viewModelScope.launch {
            val result = bookingRepository.cancelBooking(bookingId)
            if (result.isSuccess) {
                getBookingsByUser(userId = userId)
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    // Add a booking
    fun addBooking(booking: Booking) {
        viewModelScope.launch {
            val result = bookingRepository.addBooking(booking)
            if (result.isSuccess) {
                _addBookingSuccess.value = true
            } else {
                _addBookingSuccess.value = false
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    // Fetch bookings for a specific user
    fun getBookingsByUser(userId: String) {
        viewModelScope.launch {
            val result = bookingRepository.getBookingsByUser(userId)
            if (result.isSuccess) {
                _userBookings.value = result.getOrNull()
            } else {
                _userBookings.value = null
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    // Fetch bookings for a specific tour
    fun getBookingsByTour(tourId: String) {
        viewModelScope.launch {
            val result = bookingRepository.getBookingsByTour(tourId)
            if (result.isSuccess) {
                _tourBookings.value = result.getOrNull()
            } else {
                _tourBookings.value = null
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }
}
