package com.saim.tourismapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saim.tourismapp.data.model.User
import com.saim.tourismapp.data.repository.UserRepository
import kotlinx.coroutines.launch

class UserViewModel() : ViewModel() {
    private val userRepository = UserRepository()

    private val _userData = MutableLiveData<Result<User>>()
    val userData: LiveData<Result<User>> = _userData

    private val _bookmarkTourResult = MutableLiveData<Result<Boolean>>()
    val bookmarkTourResult: LiveData<Result<Boolean>> = _bookmarkTourResult

    private val _bookTourResult = MutableLiveData<Result<Boolean>>()
    val bookTourResult: LiveData<Result<Boolean>> = _bookTourResult

    private val _bookmarkedTours = MutableLiveData<Result<List<String>>>()
    val bookmarkedTours: LiveData<Result<List<String>>> = _bookmarkedTours

    private val _unbookTourResult = MutableLiveData<Result<Boolean>>()
    val unbookTourResult: LiveData<Result<Boolean>> = _unbookTourResult

    val error = MutableLiveData<String>()


    // Fetch user data by userId
    fun getUserData(userId: String) {
        viewModelScope.launch {
            val result = userRepository.getUserData(userId)
            if (result.isSuccess) {
                _userData.postValue(result)
            } else {
                error.postValue(result.exceptionOrNull()?.message)
            }
        }
    }


    // Bookmark a tour for the user
    fun bookmarkTour(userId: String, tourId: String) {
        viewModelScope.launch {
            val result = userRepository.bookmarkTour(userId, tourId)
            if (result.isSuccess) {
                _bookmarkTourResult.postValue(result)
                getBookmarkedTours(userId)
            } else {
                error.postValue(result.exceptionOrNull()?.message)
            }
        }
    }

    fun unbookmarkTour(userId: String, tourId: String) {
        viewModelScope.launch {
            val result = userRepository.unbookmarkTour(userId, tourId)
            if (result.isSuccess) {
                _bookmarkTourResult.postValue(result)
                getBookmarkedTours(userId)
            } else {
                error.postValue(result.exceptionOrNull()?.message)
            }
        }
    }

    // Book a tour for the user
    fun bookTour(userId: String, tourId: String) {
        viewModelScope.launch {
            val result = userRepository.bookTour(userId, tourId)
            if (result.isSuccess) {
                _bookTourResult.postValue(result)
                getBookmarkedTours(userId)
            } else {
                error.postValue(result.exceptionOrNull()?.message)
            }
        }
    }

    fun getBookmarkedTours(userId: String) {
        viewModelScope.launch {
            val result = userRepository.getBookmarkTour(userId)
            if (result.isSuccess) {
                _bookmarkedTours.postValue(result)
            } else {
                error.postValue(result.exceptionOrNull()?.message)

            }
        }
    }

    fun unbookTour(userId: String, tourId: String) {
        viewModelScope.launch {
            val result = userRepository.unbookTour(userId, tourId)
            if (result.isSuccess) {
                _unbookTourResult.postValue(result)
                getBookmarkedTours(userId)
            } else {
                error.postValue(result.exceptionOrNull()?.message)
            }
        }
    }
}
