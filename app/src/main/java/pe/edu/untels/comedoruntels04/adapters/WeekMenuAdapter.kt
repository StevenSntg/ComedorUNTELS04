package pe.edu.untels.comedoruntels04.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.recyclerview.widget.RecyclerView
import pe.edu.untels.comedoruntels04.databinding.ItemDayMenuBinding
import pe.edu.untels.comedoruntels04.models.DayMenu

class WeekMenuAdapter(private val menuList: List<DayMenu>) :
    RecyclerView.Adapter<WeekMenuAdapter.MenuViewHolder>() {

    private var lastPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemDayMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(menuList[position])

        // Animación de entrada suave
        if (position > lastPosition) {
            holder.itemView.alpha = 0f
            holder.itemView.translationY = 100f
            holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setInterpolator(OvershootInterpolator(0.5f))
                .setStartDelay((position * 80).toLong())
                .start()

            lastPosition = position
        }
    }

    override fun getItemCount(): Int = menuList.size

    class MenuViewHolder(private val binding: ItemDayMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(dayMenu: DayMenu) {
            binding.tvDayName.text = dayMenu.dayName
            binding.tvBreakfast.text = dayMenu.breakfast
            binding.tvLunch.text = dayMenu.lunch
            binding.tvDinner.text = dayMenu.dinner
        }
    }
}
