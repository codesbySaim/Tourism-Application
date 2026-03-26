package com.saim.tourismapp.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.saim.tourismapp.data.model.Booking
import kotlinx.coroutines.tasks.await

class BookingRepository {
    private val db = FirebaseFirestore.getInstance()





    suspend fun cancelBooking(bookingId: String): Result<Boolean> {
        return try {
            val bookingRef = db.collection("Bookings").document(bookingId)
            val bookingSnapshot = bookingRef.get().await()
            val booking = bookingSnapshot.toObject(Booking::class.java)
            val tourRef = db.collection("tours").document(booking?.tourId!!)
            val tourSnapshot = tourRef.get().await()
            val currentSeats = tourSnapshot.getLong("availableSeats")
            tourRef.update("availableSeats", currentSeats?.plus(booking.seats)).await()
            bookingRef.delete().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addBooking(booking: Booking): Result<Boolean> {
        return try {
            val bookingId = db.collection("Bookings").document().id
            val newBooking = booking.copy(bookingId = bookingId)
            db.collection("Bookings").document(bookingId).set(newBooking).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBookingsByUser(userId: String): Result<List<Booking>?> {
        return try {
            val snapshot = db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val bookings = snapshot.toObjects(Booking::class.java)
            Result.success(bookings)
        } catch (e: Exception) {
            Result.failure(e) // Return the error
        }
    }

    suspend fun getBookingsByTour(tourId: String): Result<List<Booking>?> {
        return try {
            val snapshot = db.collection("Bookings")
                .whereEqualTo("tourId", tourId)
                .get()
                .await() // Wait for the query to complete
            val bookings = snapshot.toObjects(Booking::class.java)
            Result.success(bookings)
        } catch (e: Exception) {
            Result.failure(e) // Return the error
        }
    }
}
