package com.saim.tourismapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    fun logout():Result<Boolean>{
        FirebaseAuth.getInstance().signOut()
        return Result.success(true)
    }

    suspend fun login(email:String,password:String):Result<FirebaseUser>{
        try {
            val result= FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
            return Result.success(result.user!!)
        }catch (e:Exception){
            return Result.failure(e)
        }
    }
    suspend fun signup(email: String, password: String, name: String): Result<FirebaseUser> {
        try {
            val result = FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!

            // Update profile to set the display name
            val profileUpdates = userProfileChangeRequest {
                displayName = name
            }
            user.updateProfile(profileUpdates).await()

            // Save user data in Firestore
            val userMap = mapOf(
                "uid" to user.uid,
                "name" to name,
                "email" to email,
                "bookmarkedTours" to emptyList<String>(),
                "bookedTours" to emptyList<String>()
            )
            FirebaseFirestore.getInstance().collection("users").document(user.uid).set(userMap).await()

            return Result.success(user)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }


    suspend fun resetPassword(email:String):Result<Boolean>{
        try {
            val result= FirebaseAuth.getInstance().sendPasswordResetEmail(email).await()
            return Result.success(true)
        }catch (e:Exception){
            return Result.failure(e)
        }
    }

    fun getCurrentUser(): FirebaseUser?{
        return FirebaseAuth.getInstance().currentUser
    }
}