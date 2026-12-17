package com.example.slm_doritos.haircut

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.slm_doritos.R
import com.example.slm_doritos.data.model.HaircutModel
import com.example.slm_doritos.databinding.ItemHaircutModelBinding

/**
 * Adapter RecyclerView untuk pilihan foto Model Gaya Rambut di LayananFragment
 */
class HaircutAdapter(
    private val haircutList: List<HaircutModel>,
    private val onHaircutSelected: (HaircutModel) -> Unit
) : RecyclerView.Adapter<HaircutAdapter.HaircutViewHolder>() {

    private var selectedPosition = 0

    inner class HaircutViewHolder(val binding: ItemHaircutModelBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HaircutViewHolder {
        val binding = ItemHaircutModelBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HaircutViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HaircutViewHolder, position: Int) {
        val item = haircutList[position]
        with(holder.binding) {
            tvHaircutName.text = item.name
            tvHaircutPrice.text = item.price

            Glide.with(holder.itemView.context)
                .load(item.imageResId)
                .into(imgHaircut)

            val isSelected = position == selectedPosition
            val context = holder.itemView.context
            val strokeColor = ContextCompat.getColor(
                context,
                if (isSelected) R.color.gold_primary else R.color.card_stroke
            )
            val strokeWidth = if (isSelected) 6 else 2

            cardHaircutItem.strokeColor = strokeColor
            cardHaircutItem.strokeWidth = strokeWidth

            root.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = holder.bindingAdapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onHaircutSelected(item)
            }
        }
    }

    override fun getItemCount(): Int = haircutList.size
}
