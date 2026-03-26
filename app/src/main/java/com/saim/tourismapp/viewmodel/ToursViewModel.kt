package com.saim.tourismapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.data.repository.TourRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ToursViewModel : ViewModel() {
    private val tourRepository = TourRepository()

    private val _tours = MutableStateFlow<List<Tour>>(emptyList())
    val tours: StateFlow<List<Tour>> get() = _tours

    private val _tour = MutableStateFlow<Tour?>(null)
    val tour: StateFlow<Tour?> get() = _tour

    private val _bookmarkedTours = MutableStateFlow<List<Tour>>(emptyList())
    val bookmarkedTours: StateFlow<List<Tour>> get() = _bookmarkedTours

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    val tourCreationSuccess = MutableStateFlow(false)

    private val _tourUpdateSuccess = MutableStateFlow(false)
    val tourUpdateSuccess: StateFlow<Boolean> get() = _tourUpdateSuccess

    private var listenerRegistration: ListenerRegistration? = null

    private var tourListener: ListenerRegistration? = null

    fun startRealTimeListener(userId: String) {
        val firestore = FirebaseFirestore.getInstance()

        listenerRegistration = firestore.collection("bookmarks")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _errorMessage.value = error.message
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val tours = snapshot.documents.mapNotNull { it.toObject(Tour::class.java) }
                    _bookmarkedTours.value = tours
                } else {
                    _bookmarkedTours.value = emptyList()
                }
            }
    }

    fun removeListener(){
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    fun getTourById(tourId: String) {
        viewModelScope.launch {
            val result = tourRepository.getTourById(tourId)
            if (result.isSuccess) {
                _tour.value = result.getOrNull()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun getTours() {
        viewModelScope.launch {
            val result = tourRepository.getTours()
            if (result.isSuccess) {
                _tours.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun addTour(tour: Tour) {
        viewModelScope.launch {
            val result = tourRepository.addTour(tour)
            if (result.isSuccess) {
                tourCreationSuccess.value = true
                getTours()
            } else {
                tourCreationSuccess.value = false
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun deleteTour(tourId: String) {
        viewModelScope.launch {
            val result = tourRepository.deleteTour(tourId)
            if (result.isSuccess) {
                getTours()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun updateTour(tourId: String, updatedTour: Tour) {
        viewModelScope.launch {
            val result = tourRepository.updateTour(tourId, updatedTour)
            if (result.isSuccess) {
                _tourUpdateSuccess.value = true
            } else {
                _tourUpdateSuccess.value = false
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun updateSeats(tourId: String, seats: Int) {
        viewModelScope.launch {
            val result = tourRepository.updateSeats(tourId, seats)
            if (result.isSuccess) {
                getTours()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun getBookmarkedTours(userId: String) {
        viewModelScope.launch {
            val result = tourRepository.getBookmarkedTours(userId)
            if (result.isSuccess) {
                _bookmarkedTours.value = result.getOrDefault(emptyList())
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun listenForRealTimeUpdates() {
        val db = FirebaseFirestore.getInstance()
        tourListener = db.collection("tours")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    _errorMessage.value = exception.localizedMessage
                    return@addSnapshotListener
                }
                snapshot?.let {
                    val tours = it.toObjects(Tour::class.java)
                    _tours.value = tours
                }
            }
    }

    fun stopListening() {
        tourListener?.remove()
    }
}
