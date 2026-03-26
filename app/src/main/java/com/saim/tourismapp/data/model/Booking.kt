package com.saim.tourismapp.data.model

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val tourName:String = "",
    val tourId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val seats: Int = 0
)
