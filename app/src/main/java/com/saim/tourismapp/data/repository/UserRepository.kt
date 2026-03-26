package com.saim.tourismapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.saim.tourismapp.data.model.User
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getUserData(userId: String): Result<User> {
        try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)
            return Result.success(user!!)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun unbookmarkTour(userId: String, tourId: String): Result<Boolean> {
        return try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)
            val bookmarkedTours = user?.bookmarkedTours?.toMutableList() ?: mutableListOf()
            bookmarkedTours.remove(tourId)
            db.collection("users").document(userId).update("bookmarkedTours", bookmarkedTours)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun bookmarkTour(userId: String, tourId: String): Result<Boolean> {
        return try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)
            val bookmarkedTours = user?.bookmarkedTours?.toMutableSet() ?: mutableSetOf()
            bookmarkedTours.add(tourId)
            db.collection("users").document(userId).update("bookmarkedTours", bookmarkedTours.toMutableList())
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun bookTour(userId: String, tourId: String): Result<Boolean> {
        return try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)
            val bookedTours = user?.bookedTours?.toMutableList() ?: mutableListOf()
            bookedTours.add(tourId)
            db.collection("users").document(userId).update("bookedTours", bookedTours).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unbookTour(userId: String, tourId: String): Result<Boolean> {
        return try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)

            val bookedTours = user?.bookedTours?.toMutableList() ?: mutableListOf()
            if (tourId in bookedTours) {
                bookedTours.remove(tourId)
                db.collection("users").document(userId).update("bookedTours", bookedTours).await()
                Result.success(true)
            } else {
                Result.failure(Exception("Tour not found in user's booked tours"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun getBookmarkTour(userId: String): Result<List<String>> {
        return try {
            val documentSnapshot = db.collection("users").document(userId).get().await()
            val user = documentSnapshot.toObject(User::class.java)
            Result.success(user?.bookmarkedTours ?: emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
