package com.example.slm_doritos.product

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.slm_doritos.R
import com.example.slm_doritos.data.api.SupabaseApiClient
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.databinding.FragmentTabKatalogProdukBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Pertemuan 11 & 12: Fragment pengelola RecyclerView Katalog Produk terintegrasi REST API Supabase (CRUD)
 */
class TabKatalogProdukFragment : Fragment() {

    private var _binding: FragmentTabKatalogProdukBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            Toast.makeText(requireContext(), "Foto produk dipilih dari galeri!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabKatalogProdukBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)

        binding.btnAddProduct.setOnClickListener {
            showAddProductDialog()
        }

        loadProductsFromSupabase()
    }

    private fun loadProductsFromSupabase() {
        lifecycleScope.launch {
            try {
                var products = SupabaseApiClient.apiService.getProducts()

                if (products.size < 10) {
                    seedDefaultProductsToSupabase()
                    products = SupabaseApiClient.apiService.getProducts()
                }

                val adapter = ProductAdapter(
                    productList = products,
                    onItemClick = { product, _ ->
                        Toast.makeText(requireContext(), "Produk: ${product.name} (${product.price})", Toast.LENGTH_SHORT).show()
                    },
                    onItemLongClick = { product ->
                        showProductOptionsDialog(product)
                    }
                )
                binding.rvProducts.adapter = adapter
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat produk Supabase: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun seedDefaultProductsToSupabase() {
        val initialList = listOf(
            ProductSupabaseModel(name = "Wahl Cordless Magic Clip", price = "Rp 1.450.000", image_url = "img_clipper_wahl"),
            ProductSupabaseModel(name = "Alonz Premium Matte Pomade", price = "Rp 85.000", image_url = "img_pomade_alonz"),
            ProductSupabaseModel(name = "Gunting Barber Precision Set", price = "Rp 250.000", image_url = "img_gunting_barber"),
            ProductSupabaseModel(name = "Pisau Razor Cukur Lipat", price = "Rp 65.000", image_url = "img_razor_cukur"),
            ProductSupabaseModel(name = "Professional Hair Dryer 1200W", price = "Rp 380.000", image_url = "img_hair_dryer"),
            ProductSupabaseModel(name = "Celemek Barber Leather Apron", price = "Rp 120.000", image_url = "img_celemek_barber"),
            ProductSupabaseModel(name = "Botol Spray Water Semprot", price = "Rp 35.000", image_url = "img_spray_semprot"),
            ProductSupabaseModel(name = "Kuas Leher Barber Soft", price = "Rp 45.000", image_url = "img_kuas_barber"),
            ProductSupabaseModel(name = "Tisu Leher Barber Neck Roll", price = "Rp 30.000", image_url = "img_tisu_leher"),
            ProductSupabaseModel(name = "Kain Jaring Pangkas Barber", price = "Rp 55.000", image_url = "img_jaring_pangkas"),
            ProductSupabaseModel(name = "Sarung Tangan Latex Barber", price = "Rp 25.000", image_url = "img_sarung_tangan"),
            ProductSupabaseModel(name = "Sea Salt Hair Styling Spray", price = "Rp 95.000", image_url = "img_spray_rambut")
        )
        for (item in initialList) {
            try {
                SupabaseApiClient.apiService.createProduct(product = item)
            } catch (_: Exception) {}
        }
    }

    private fun showAddProductDialog() {
        selectedImageUri = null
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        val etName = EditText(requireContext()).apply { hint = "Nama Produk" }
        val etPrice = EditText(requireContext()).apply { hint = "Harga (misal: Rp 80.000)" }
        val btnPickImage = MaterialButton(requireContext()).apply {
            text = "📁 Pilih Foto dari Galeri (Choose File)"
            setBackgroundColor(resources.getColor(R.color.card_dark, null))
            setTextColor(resources.getColor(R.color.gold_primary, null))
            setOnClickListener {
                pickImageLauncher.launch("image/*")
            }
        }
        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(btnPickImage)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tambah Produk Baru ke Supabase")
            .setView(layout)
            .setPositiveButton("Simpan (POST)") { dialog, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().trim()
                val imageUrl = selectedImageUri?.toString() ?: "img_pomade_alonz"

                if (name.isNotEmpty() && price.isNotEmpty()) {
                    addProductToSupabase(name, price, imageUrl)
                } else {
                    Toast.makeText(requireContext(), "Nama dan Harga harus diisi!", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun addProductToSupabase(name: String, price: String, imageUrl: String) {
        lifecycleScope.launch {
            try {
                val newProduct = ProductSupabaseModel(
                    name = name,
                    price = price,
                    image_url = imageUrl
                )
                SupabaseApiClient.apiService.createProduct(product = newProduct)
                Toast.makeText(requireContext(), "Produk $name berhasil ditambahkan ke Supabase!", Toast.LENGTH_SHORT).show()
                loadProductsFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal tambah produk: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showProductOptionsDialog(product: ProductSupabaseModel) {
        val options = arrayOf("Edit Harga (PATCH)", "Hapus Produk (DELETE)")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(product.name)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showEditProductDialog(product)
                    1 -> deleteProductFromSupabase(product)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showEditProductDialog(product: ProductSupabaseModel) {
        if (product.id == null) return
        val etPrice = EditText(requireContext()).apply {
            hint = "Harga Baru"
            setText(product.price)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Harga: ${product.name}")
            .setView(etPrice)
            .setPositiveButton("Simpan (PATCH)") { dialog, _ ->
                val newPrice = etPrice.text.toString().trim()
                if (newPrice.isNotEmpty()) {
                    lifecycleScope.launch {
                        try {
                            val updated = product.copy(price = newPrice)
                            SupabaseApiClient.apiService.updateProduct(idEq = "eq.${product.id}", product = updated)
                            Toast.makeText(requireContext(), "Harga berhasil diupdate!", Toast.LENGTH_SHORT).show()
                            loadProductsFromSupabase()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Gagal edit: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun deleteProductFromSupabase(product: ProductSupabaseModel) {
        if (product.id == null) return
        lifecycleScope.launch {
            try {
                SupabaseApiClient.apiService.deleteProduct(idEq = "eq.${product.id}")
                Toast.makeText(requireContext(), "Produk ${product.name} dihapus!", Toast.LENGTH_SHORT).show()
                loadProductsFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal hapus: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
