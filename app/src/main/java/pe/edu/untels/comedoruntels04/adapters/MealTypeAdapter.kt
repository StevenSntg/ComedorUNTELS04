package pe.edu.untels.comedoruntels04.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.databinding.ItemMealTypeBinding
import pe.edu.untels.comedoruntels04.models.MealType

class MealTypeAdapter(
    private val mealTypes: List<MealType>,
    private val onMealTypeSelected: (MealType) -> Unit
) : RecyclerView.Adapter<MealTypeAdapter.MealTypeViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealTypeViewHolder {
        val binding = ItemMealTypeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MealTypeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MealTypeViewHolder, position: Int) {
        holder.bind(mealTypes[position], position == selectedPosition)
    }

    override fun getItemCount(): Int = mealTypes.size

    inner class MealTypeViewHolder(private val binding: ItemMealTypeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(mealType: MealType, isSelected: Boolean) {
            binding.tvMealTypeName.text = mealType.name
            binding.tvMealTypeTime.text = mealType.time
            binding.tvMealTypeSlots.text = "${mealType.availableSlots} cupos disponibles"

            // Cargar imagen según el tipo de comida
            val imageRes = when (mealType.name) {
                "Desayuno" -> R.drawable.desayuno
                "Almuerzo" -> R.drawable.almuerzo
                "Cena" -> R.drawable.cena
                else -> R.drawable.logo
            }
            binding.ivMealTypeImage.setImageResource(imageRes)

            // Cambiar color del indicador según el tipo de comida
            binding.viewColorIndicator.setBackgroundResource(mealType.colorResId)

            // Actualizar checkbox
            binding.checkboxSelect.isChecked = isSelected

            // Cambiar borde de la card si está seleccionada
            if (isSelected) {
                binding.cardMealType.strokeWidth = 4
                binding.cardMealType.strokeColor =
                    ContextCompat.getColor(binding.root.context, R.color.primary_blue)
            } else {
                binding.cardMealType.strokeWidth = 0
            }

            // Deshabilitar si no hay cupos
            val isEnabled = mealType.availableSlots > 0
            binding.root.isEnabled = isEnabled
            binding.root.alpha = if (isEnabled) 1.0f else 0.5f

            if (!isEnabled) {
                binding.tvMealTypeSlots.text = "Sin cupos disponibles"
                binding.tvMealTypeSlots.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.error)
                )
            }

            // Click listener
            binding.cardMealType.setOnClickListener {
                if (isEnabled) {
                    val previousPosition = selectedPosition
                    selectedPosition = bindingAdapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onMealTypeSelected(mealType)
                }
            }
        }
    }
}
