package com.example.slm_doritos.product

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.slm_doritos.R
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.databinding.ItemProductBinding

/**
 * Pertemuan 11 & 12: RecyclerView.Adapter untuk mengikat data produk Supabase (GET, POST, PATCH, DELETE)
 */
class ProductAdapter(
    private val productList: List<ProductSupabaseModel>,
    private val onItemClick: (ProductSupabaseModel, Int) -> Unit,
    private val onItemLongClick: (ProductSupabaseModel) -> Unit = {}
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    companion object {
        fun resolveProductImage(product: ProductSupabaseModel, position: Int, context: Context): Any {
            val nameLower = product.name.lowercase()
            val rawImage = product.image_url ?: ""

            val uniqueDrawables = arrayOf(
                R.drawable.img_clipper_wahl,
                R.drawable.img_pomade_alonz,
                R.drawable.img_gunting_barber,
                R.drawable.img_razor_cukur,
                R.drawable.img_hair_dryer,
                R.drawable.img_celemek_barber,
                R.drawable.img_spray_semprot,
                R.drawable.img_kuas_barber,
                R.drawable.img_tisu_leher,
                R.drawable.img_jaring_pangkas,
                R.drawable.img_sarung_tangan,
                R.drawable.img_spray_rambut
            )

            return when {
                nameLower.contains("gunting") || nameLower.contains("scissor") || rawImage == "img_gunting_barber" -> R.drawable.img_gunting_barber
                nameLower.contains("clipper") || nameLower.contains("wahl") || rawImage == "img_clipper_wahl" -> R.drawable.img_clipper_wahl
                nameLower.contains("razor") || nameLower.contains("pisau") -> R.drawable.img_razor_cukur
                nameLower.contains("beard") || nameLower.contains("oil") -> R.drawable.img_razor_cukur
                nameLower.contains("tonic") || nameLower.contains("ginseng") -> R.drawable.img_kuas_barber
                nameLower.contains("wax") -> R.drawable.img_spray_rambut
                nameLower.contains("dryer") || nameLower.contains("pengering") -> R.drawable.img_hair_dryer
                nameLower.contains("celemek") || nameLower.contains("apron") -> R.drawable.img_celemek_barber
                nameLower.contains("semprot") || nameLower.contains("water") -> R.drawable.img_spray_semprot
                nameLower.contains("kuas") || nameLower.contains("brush") -> R.drawable.img_kuas_barber
                nameLower.contains("tisu") || nameLower.contains("neck") -> R.drawable.img_tisu_leher
                nameLower.contains("jaring") || nameLower.contains("cape") -> R.drawable.img_jaring_pangkas
                nameLower.contains("sarung") || nameLower.contains("glove") -> R.drawable.img_sarung_tangan
                nameLower.contains("salt") || nameLower.contains("spray") -> R.drawable.img_spray_rambut
                nameLower.contains("pomade") || rawImage == "img_pomade_alonz" -> R.drawable.img_pomade_alonz
                rawImage.startsWith("content://") || rawImage.startsWith("file://") -> rawImage
                else -> uniqueDrawables[position % uniqueDrawables.size]
            }
        }
    }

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

            val context = holder.itemView.context
            val imageSource = resolveProductImage(item, position, context)

            Glide.with(context)
                .load(imageSource)
                .placeholder(R.drawable.img_pomade_alonz)
                .error(R.drawable.img_pomade_alonz)
                .into(imgProduct)

            root.setOnClickListener {
                onItemClick(item, position)
            }

            root.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
        }
    }

    override fun getItemCount(): Int = productList.size
}
