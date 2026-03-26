package com.saim.tourismapp.data.model

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Tour (
    var id: String = "",
    var name: String = "",
    var description:String = "",
    var availableSeats : Int = 0,
    var location: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    val expiresAt: Long = System.currentTimeMillis() + (15 * 24 * 60 * 60 * 1000)
)