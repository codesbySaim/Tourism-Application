package com.saim.tourismapp.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.saim.tourismapp.data.model.Booking
import com.saim.tourismapp.databinding.ItemBookingBinding
import com.saim.tourismapp.viewmodel.BookingViewModel
import com.saim.tourismapp.viewmodel.UserViewModel

class BookingsAdapter(private var bookings: List<Booking> = listOf()) :
    RecyclerView.Adapter<BookingsAdapter.BookingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(bookings[position])
    }

    override fun getItemCount(): Int = bookings.size

    fun setBookings(newBookings: List<Booking>) {
        bookings = newBookings
        notifyDataSetChanged()
    }

    class BookingViewHolder(private val binding: ItemBookingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            binding.tourNameTextView.text = booking.tourName
            binding.seatsTextView.text = booking.seats.toString()

            binding.cancelBookingBtn.setOnClickListener {
                BookingViewModel().cancelBooking(booking.bookingId, booking.userId)
                UserViewModel().unbookTour(booking.userId,booking.tourId)
            }
        }
    }
}
