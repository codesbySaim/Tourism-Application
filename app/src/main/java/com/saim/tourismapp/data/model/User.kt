package com.saim.tourismapp.data.model

data class User(
    val id: String = "",
    val email:String = "",
    val name: String = "",
    val bookmarkedTours: List<String> = listOf(),
    val bookedTours: List<String> = listOf(),
)
