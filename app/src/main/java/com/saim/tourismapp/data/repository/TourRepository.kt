package com.saim.tourismapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.data.model.User
import kotlinx.coroutines.tasks.await

class TourRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun updateTour(tourId: String, updatedTour: Tour): Result<Boolean> {
        return try {
            db.collection("tours").document(tourId).set(updatedTour).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTours(): Result<List<Tour>> {
        try {
            val querySnapshot = db.collection("tours").get().await()
            val tours = querySnapshot.toObjects(Tour::class.java)
            return Result.success(tours)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun getTourById(tourId: String): Result<Tour?> {
        return try {
            val querySnapshot = db.collection("tours").document(tourId).get().await()
            val tours = querySnapshot.toObject(Tour::class.java)
            Result.success(tours)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addTour(tour: Tour): Result<Boolean> {
        try {
            val document = db.collection("tours").document()
            tour.id = document.id
            document.set(tour).await()
            return Result.success(true)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun deleteTour(tourId: String): Result<Boolean> {
        return try {
            // Delete the document from the "tours" collection where the document ID matches tourId
            db.collection("tours").document(tourId).delete().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBookmarkedTours(userId: String): Result<List<Tour>> {
        try {
            val querySnapshot = db.collection("users").document(userId).get().await()

            val bookmarkedTourIds = querySnapshot.toObject(User::class.java)?.bookmarkedTours
            val bookmarkedTours =
                db.collection("tours").whereIn("id", bookmarkedTourIds!!).get().await()
            val tours = bookmarkedTours.toObjects(Tour::class.java)
            return Result.success(tours)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun updateSeats(tourId: String, seats: Int): Result<Boolean> {
        try {
            db.collection("tours").document(tourId).update("availableSeats", seats).await()
            return Result.success(true)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}
