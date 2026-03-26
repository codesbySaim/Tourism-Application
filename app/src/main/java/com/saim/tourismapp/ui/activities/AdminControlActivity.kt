package com.saim.tourismapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.saim.tourismapp.databinding.ActivityAdminControlBinding
import com.saim.tourismapp.ui.adapters.AdminTourAdapter
import com.saim.tourismapp.ui.adapters.TourAdapter
import com.saim.tourismapp.viewmodel.ToursViewModel
import kotlinx.coroutines.launch


class AdminControlActivity : AppCompatActivity() {

    val viewModel = ToursViewModel()
    lateinit var user : FirebaseUser
    lateinit var adapter: AdminTourAdapter

    lateinit var binding : ActivityAdminControlBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminControlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        user = FirebaseAuth.getInstance().currentUser!!

        adapter = AdminTourAdapter()
        binding.toursRecyclerView.adapter = adapter
        binding.toursRecyclerView.layoutManager = LinearLayoutManager(this)

        binding.addTourButton.setOnClickListener {
            startActivity(Intent(this, CreateTourActivity::class.java))
        }

        viewModel.getTours()
        viewModel.listenForRealTimeUpdates()

        lifecycleScope.launch {
            viewModel.tours.collect { tours ->
                if (tours.isEmpty()) {
                    binding.noTourText2.visibility = View.VISIBLE
                    binding.toursRecyclerView.visibility = View.GONE
                } else {
                    binding.noTourText2.visibility = View.GONE
                    binding.toursRecyclerView.visibility = View.VISIBLE
                }
                adapter.submitList(tours)
            }
        }


    }
}