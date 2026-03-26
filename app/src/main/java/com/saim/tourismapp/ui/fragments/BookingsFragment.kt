package com.saim.tourismapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.saim.tourismapp.databinding.FragmentBookingsBinding
import com.saim.tourismapp.ui.adapters.BookingsAdapter
import com.saim.tourismapp.viewmodel.BookingViewModel
import kotlinx.coroutines.launch

class BookingsFragment : androidx.fragment.app.Fragment() {
    lateinit var binding: FragmentBookingsBinding
    private lateinit var adapter: BookingsAdapter
    val viewModel = BookingViewModel()
    val user = FirebaseAuth.getInstance().currentUser

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BookingsAdapter()
        binding.bookingsRecyclerView.adapter = adapter
        binding.bookingsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.getBookingsByUser(user?.uid ?: "")
        viewModel.listenToBookingsByUser(user?.uid ?: "")

        lifecycleScope.launch {
            viewModel.userBookings.collect { bookings ->
                if (bookings.isNullOrEmpty()) {
                    binding.noBookingsMessage.visibility = View.VISIBLE
                    binding.bookingsRecyclerView.visibility = View.GONE
                } else {
                    binding.noBookingsMessage.visibility = View.GONE
                    binding.bookingsRecyclerView.visibility = View.VISIBLE
                    adapter.setBookings(bookings)
                    adapter.notifyDataSetChanged()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.errorMessage.collect { errorMessage ->
                if (!errorMessage.isNullOrEmpty()) {
                    binding.noBookingsMessage.visibility = View.VISIBLE
                    binding.noBookingsMessage.text = errorMessage
                    binding.bookingsRecyclerView.visibility = View.GONE
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

