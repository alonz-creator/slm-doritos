package com.example.slm_doritos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.databinding.ItemProductBinding

/**
 * Pertemuan 11 & 12: RecyclerView.Adapter untuk mengikat data produk Supabase (GET, POST, PATCH, DELETE)
 */
class ProductAdapter(
    private val productList: List<ProductSupabaseModel>,
    private val onItemClick: (ProductSupabaseModel) -> Unit,
    private val onItemLongClick: (ProductSupabaseModel) -> Unit = {}
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = productList[position]
        with(holder.binding) {
            tvProductName.text = item.name
            tvProductPrice.text = item.price

            // Memuat gambar produk menggunakan Glide
            val imgUrl = if (item.image_url.isNullOrEmpty()) "https://picsum.photos/seed/barber/400/300" else item.image_url
            Glide.with(holder.itemView.context)
                .load(imgUrl)
                .into(imgProduct)

            root.setOnClickListener {
                onItemClick(item)
            }

            root.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
        }
    }

    override fun getItemCount(): Int = productList.size
}
