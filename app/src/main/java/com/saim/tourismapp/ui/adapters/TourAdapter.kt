package com.saim.tourismapp.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.databinding.ItemTourBinding
import com.saim.tourismapp.ui.activities.BookingActivity
import com.saim.tourismapp.viewmodel.UserViewModel

class TourAdapter : ListAdapter<Tour, TourAdapter.TourViewHolder>(TourDiffCallback()) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TourViewHolder {
        val binding = ItemTourBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TourViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TourViewHolder, position: Int) {
        val tour = getItem(position)
        holder.bind(tour)
        holder.binding.bookBtn.setOnClickListener{
            val intent = Intent(holder.itemView.context, BookingActivity::class.java)
            intent.putExtra("tourId", tour.id)
            intent.putExtra("userId", FirebaseAuth.getInstance().currentUser?.uid)
            intent.putExtra("tourName", tour.name)
            intent.putExtra("availableSeats", tour.availableSeats)
            holder.itemView.context.startActivity(intent)
        }
    }

    inner class TourViewHolder(val binding: ItemTourBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tour: Tour) {
            binding.apply {
                tourNameTextView.text = tour.name
                descriptionTextView.text = tour.description
                locationTextView.text = tour.location
                availableSeatsTextView.text = "Available seats: ${tour.availableSeats}"
            }

            binding.bookmark.setOnClickListener{
                val userViewModel = UserViewModel()
                userViewModel.bookmarkTour(FirebaseAuth.getInstance().currentUser?.uid!!, tour.id)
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
