package pe.edu.untels.comedoruntels04.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.databinding.ItemReservationBinding
import pe.edu.untels.comedoruntels04.models.Reservation

class ReservationsAdapter(
    private val showCancelButton: Boolean = true,
    private val onCancelClick: (Reservation) -> Unit
) : ListAdapter<Reservation, ReservationsAdapter.ReservationViewHolder>(ReservationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
        val binding = ItemReservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReservationViewHolder(binding, showCancelButton, onCancelClick)
    }

    override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ReservationViewHolder(
        private val binding: ItemReservationBinding,
        private val showCancelButton: Boolean,
        private val onCancelClick: (Reservation) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(reservation: Reservation) {
            binding.tvMealType.text = reservation.mealType
            binding.tvReservationDate.text = reservation.date
            binding.tvReservationTime.text = reservation.time

            // Color del indicador según tipo de comida
            val indicatorColor = when (reservation.mealTypeCode) {
                "breakfast" -> binding.root.context.getColor(R.color.breakfast_color)
                "lunch" -> binding.root.context.getColor(R.color.lunch_color)
                "dinner" -> binding.root.context.getColor(R.color.dinner_color)
                else -> binding.root.context.getColor(R.color.primary_blue)
            }
            binding.viewMealIndicator.setBackgroundColor(indicatorColor)

            // Mostrar/ocultar botón de cancelar
            binding.btnCancelReservation.visibility =
                if (showCancelButton) View.VISIBLE else View.GONE

            // Click en cancelar
            binding.btnCancelReservation.setOnClickListener {
                onCancelClick(reservation)
            }
        }
    }

    class ReservationDiffCallback : DiffUtil.ItemCallback<Reservation>() {
        override fun areItemsTheSame(oldItem: Reservation, newItem: Reservation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reservation, newItem: Reservation): Boolean {
            return oldItem == newItem
        }
    }
}
