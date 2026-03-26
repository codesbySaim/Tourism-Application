package com.saim.tourismapp.ui.fragments

import BookmarkedToursAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.saim.tourismapp.databinding.FragmentBookmarkedBinding
import com.saim.tourismapp.viewmodel.ToursViewModel
import com.saim.tourismapp.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class BookmarkedFragment : Fragment() {

    private var _binding: FragmentBookmarkedBinding? = null
    private val binding get() = _binding!!

    private val toursViewModel: ToursViewModel by viewModels()
    private lateinit var adapter: BookmarkedToursAdapter
    private val user = FirebaseAuth.getInstance().currentUser
    private val userViewMode = UserViewModel()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarkedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        toursViewModel.getBookmarkedTours(userId = user?.uid ?: "")
        toursViewModel.startRealTimeListener(user?.uid ?: "")
    }

    private fun setupRecyclerView() {
        adapter = BookmarkedToursAdapter(
            onTourUnbookmarked = { tour ->
                // Unbookmark the tour in the ViewModel
                userViewMode.unbookmarkTour(userId = user?.uid ?: "", tourId = tour.id)
            }
        )
        binding.bookmarkedRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.bookmarkedRecyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            toursViewModel.bookmarkedTours.collect { tours ->
                if (tours.isEmpty()) {
                    binding.emptyTextView.visibility = View.VISIBLE
                    binding.bookmarkedRecyclerView.visibility = View.GONE
                } else {
                    binding.emptyTextView.visibility = View.GONE
                    binding.bookmarkedRecyclerView.visibility = View.VISIBLE
                    adapter.setTours(tours)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        toursViewModel.removeListener()
    }
}
