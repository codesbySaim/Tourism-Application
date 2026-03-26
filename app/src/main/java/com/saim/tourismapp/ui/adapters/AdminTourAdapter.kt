package com.saim.tourismapp.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.databinding.ItemAdminTourBinding
import com.saim.tourismapp.databinding.ItemTourBinding
import com.saim.tourismapp.ui.activities.BookingActivity
import com.saim.tourismapp.ui.activities.CreateTourActivity
import com.saim.tourismapp.ui.activities.EditTourActivity
import com.saim.tourismapp.viewmodel.ToursViewModel
import com.saim.tourismapp.viewmodel.UserViewModel

class AdminTourAdapter : ListAdapter<Tour, AdminTourAdapter.AdminTourViewHolder>(TourDiffCallback()) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminTourViewHolder {
        val binding = ItemAdminTourBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AdminTourViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminTourViewHolder, position: Int) {
        val tour = getItem(position)
        holder.bind(tour)
        holder.binding.deleteBtn.setOnClickListener{
            val tourViewModel = ToursViewModel()
            tourViewModel.deleteTour(tour.id)
            notifyItemRemoved(position)
            notifyDataSetChanged()
        }
    }

    inner class AdminTourViewHolder(val binding: ItemAdminTourBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tour: Tour) {
            binding.apply {
                tourNameTextView.text = tour.name
                descriptionTextView.text = tour.description
                locationTextView.text = tour.location
                availableSeatsTextView.text = "Available seats: ${tour.availableSeats}"
            }

            binding.editBtn.setOnClickListener{
                val intent = Intent(binding.root.context, EditTourActivity::class.java)
                intent.putExtra("tourId", tour.id)
                binding.root.context.startActivity(intent)
                notifyDataSetChanged()
            }
        }
    }

    class TourDiffCallback : DiffUtil.ItemCallback<Tour>() {
        override fun areItemsTheSame(oldItem: Tour, newItem: Tour): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Tour, newItem: Tour): Boolean {
            return oldItem == newItem
        }
    }
}
