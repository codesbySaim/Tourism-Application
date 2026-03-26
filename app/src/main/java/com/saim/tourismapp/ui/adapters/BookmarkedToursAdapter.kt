import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.saim.tourismapp.data.model.Tour
import com.saim.tourismapp.databinding.ItemTourBinding

class BookmarkedToursAdapter(
    private var tours: MutableList<Tour> = mutableListOf(),
    private val onTourUnbookmarked: (Tour) -> Unit
) : RecyclerView.Adapter<BookmarkedToursAdapter.TourViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TourViewHolder {
        val binding = ItemTourBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TourViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TourViewHolder, position: Int) {
        holder.bind(tours[position])
    }

    override fun getItemCount(): Int = tours.size

    fun removeTour(position: Int) {
        tours.removeAt(position)
        notifyItemRemoved(position)
    }

    fun setTours(newTours: List<Tour>) {
        tours.clear()
        tours.addAll(newTours)
        notifyDataSetChanged()
    }

    inner class TourViewHolder(private val binding: ItemTourBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(tour: Tour) {
            binding.tourNameTextView.text = tour.name
            binding.descriptionTextView.text = tour.description
            binding.locationTextView.text = tour.location
            binding.availableSeatsTextView.text = ""
            binding.bookBtn.visibility = View.GONE
            binding.bookmark.text = "Unbookmark"
            binding.bookmark.setOnClickListener {
                onTourUnbookmarked(tour)
                removeTour(adapterPosition)
            }
        }
    }
}
