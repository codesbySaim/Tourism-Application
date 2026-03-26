package com.saim.tourismapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.saim.tourismapp.databinding.FragmentToursBinding
import com.saim.tourismapp.ui.adapters.TourAdapter
import com.saim.tourismapp.viewmodel.ToursViewModel
import kotlinx.coroutines.launch


class ToursFragment : Fragment() {
    private lateinit var binding: FragmentToursBinding
    val viewModel = ToursViewModel()
    lateinit var user :FirebaseUser
    lateinit var adapter: TourAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentToursBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        user = FirebaseAuth.getInstance().currentUser!!

        adapter = TourAdapter()
        binding.toursRecyclerView.adapter = adapter
        binding.toursRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.getTours()
        viewModel.listenForRealTimeUpdates()

        lifecycleScope.launch {
            viewModel.tours.collect { tours ->
                if (tours.isEmpty()) {
                    binding.noTourText.visibility = View.VISIBLE
                    binding.toursRecyclerView.visibility = View.GONE
                } else {
                    binding.noTourText.visibility = View.GONE
                    binding.toursRecyclerView.visibility = View.VISIBLE
                }
                adapter.submitList(tours)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Stop listening when fragment is destroyed
        viewModel.stopListening()
    }
}