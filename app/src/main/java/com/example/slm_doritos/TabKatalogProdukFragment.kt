package com.example.slm_doritos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.slm_doritos.data.api.SupabaseApiClient
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.databinding.FragmentTabKatalogProdukBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Pertemuan 11 & 12: Fragment pengelola RecyclerView Katalog Produk terintegrasi REST API Supabase (CRUD)
 */
class TabKatalogProdukFragment : Fragment() {

    private var _binding: FragmentTabKatalogProdukBinding? = null
    private val binding get() = _binding!!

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
                // Pertemuan 12: GET data dari tabel products Supabase
                var products = SupabaseApiClient.apiService.getProducts()

                // Seed data awal jika tabel produk di Supabase masih kosong
                if (products.isEmpty()) {
                    seedDefaultProductsToSupabase()
                    products = SupabaseApiClient.apiService.getProducts()
                }

                val adapter = ProductAdapter(
                    productList = products,
                    onItemClick = { product ->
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
            ProductSupabaseModel(name = "Alonz Matte Pomade", price = "Rp 85.000", image_url = "https://picsum.photos/seed/pomade1/400/300"),
            ProductSupabaseModel(name = "Alonz Hair Wax Strong Hold", price = "Rp 75.000", image_url = "https://picsum.photos/seed/wax1/400/300"),
            ProductSupabaseModel(name = "Alonz Beard Oil Organic", price = "Rp 65.000", image_url = "https://picsum.photos/seed/beardoil1/400/300"),
            ProductSupabaseModel(name = "Alonz Hair Tonic Ginseng", price = "Rp 95.000", image_url = "https://picsum.photos/seed/tonic1/400/300")
        )
        for (item in initialList) {
            try {
                SupabaseApiClient.apiService.createProduct(product = item)
            } catch (_: Exception) {}
        }
    }

    private fun showAddProductDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        val etName = EditText(requireContext()).apply { hint = "Nama Produk" }
        val etPrice = EditText(requireContext()).apply { hint = "Harga (misal: Rp 80.000)" }
        layout.addView(etName)
        layout.addView(etPrice)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tambah Produk Baru ke Supabase")
            .setView(layout)
            .setPositiveButton("Simpan (POST)") { dialog, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().trim()
                if (name.isNotEmpty() && price.isNotEmpty()) {
                    addProductToSupabase(name, price)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun addProductToSupabase(name: String, price: String) {
        lifecycleScope.launch {
            try {
                // Pertemuan 12: POST data produk baru ke Supabase
                val newProduct = ProductSupabaseModel(
                    name = name,
                    price = price,
                    image_url = "https://picsum.photos/seed/${name.hashCode()}/400/300"
                )
                SupabaseApiClient.apiService.createProduct(product = newProduct)
                Toast.makeText(requireContext(), "Produk $name berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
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
                            // Pertemuan 12: PATCH data produk ke Supabase (id=eq.X)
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
                // Pertemuan 12: DELETE data produk dari Supabase (id=eq.X)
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
