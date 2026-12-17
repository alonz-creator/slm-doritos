package com.example.slm_doritos.main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.example.slm_doritos.R
import com.example.slm_doritos.camera.KameraAlonzActivity
import com.example.slm_doritos.data.api.SupabaseApiClient
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.databinding.DialogProductDetailBinding
import com.example.slm_doritos.databinding.FragmentBerandaBinding
import com.example.slm_doritos.info.WebViewActivity
import com.example.slm_doritos.onboarding.PanduanActivity
import com.example.slm_doritos.product.ProductAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private var allProductsList: List<ProductSupabaseModel> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Member Alonz")
        binding.tvGreeting.text = "Halo, $username!"

        binding.cardTotalPangkas.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Total Pangkas Hari Ini: 15 Pelanggan Selesai",
                Snackbar.LENGTH_SHORT
            ).setAction("Tutup") {
                Log.e("Info Snackbar", "Snackbar Total Pangkas ditutup")
            }.show()
        }

        binding.cardSlotAntrean.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Slot Antrean: 3 Slot Masih Tersedia Hari Ini",
                Snackbar.LENGTH_SHORT
            ).setAction("Tutup") {
                Log.e("Info Snackbar", "Snackbar Slot Antrean ditutup")
            }.show()
        }

        binding.cardBarberOnDuty.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Barber On-Duty: 4 Stylist Profesional Siap Melayani",
                Snackbar.LENGTH_SHORT
            ).setAction("Tutup") {
                Log.e("Info Snackbar", "Snackbar Barber On-Duty ditutup")
            }.show()
        }

        binding.cardRatingLayanan.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Rating Barbershop: 4.9/5.0 dari 500+ Ulasan",
                Snackbar.LENGTH_SHORT
            ).setAction("Tutup") {
                Log.e("Info Snackbar", "Snackbar Rating ditutup")
            }.show()
        }

        binding.rvHomeProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        loadHomeProducts()

        binding.etSearchProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterHomeProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnKlaimPromo.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Kode PROMO20 Berhasil Diklaim!",
                Snackbar.LENGTH_SHORT
            ).setAction("Tutup") {}.show()
        }
    }

    private fun loadHomeProducts() {
        if (_binding == null) return
        lifecycleScope.launch {
            try {
                var products = try {
                    SupabaseApiClient.apiService.getProducts()
                } catch (e: Exception) {
                    Log.e("BerandaFragment", "Supabase fetch error, fallback list: ${e.localizedMessage}")
                    getFallbackProducts()
                }

                if (products.isEmpty()) {
                    products = getFallbackProducts()
                }

                if (products.size % 2 != 0) {
                    val fallback = getFallbackProducts()
                    val nextItem = fallback[products.size % fallback.size]
                    products = products + nextItem
                }

                allProductsList = products

                if (_binding != null) {
                    filterHomeProducts(binding.etSearchProduct.text.toString())
                }
            } catch (e: Exception) {
                Log.e("BerandaFragment", "Gagal memuat produk home: ${e.localizedMessage}")
            }
        }
    }

    private fun filterHomeProducts(query: String) {
        if (_binding == null) return
        val filtered = if (query.trim().isEmpty()) {
            allProductsList
        } else {
            allProductsList.filter { product ->
                product.name.contains(query, ignoreCase = true)
            }
        }

        val adapter = ProductAdapter(
            productList = filtered,
            onItemClick = { product, position ->
                showProductDetailBottomSheet(product, position)
            }
        )
        binding.rvHomeProducts.adapter = adapter
    }

    private fun showProductDetailBottomSheet(product: ProductSupabaseModel, position: Int) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogProductDetailBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(dialogBinding.root)

        dialogBinding.tvProductNameDetail.text = product.name
        dialogBinding.tvProductPriceDetail.text = product.price

        val imageSource = ProductAdapter.resolveProductImage(product, position, requireContext())

        Glide.with(requireContext())
            .load(imageSource)
            .placeholder(R.drawable.img_pomade_alonz)
            .error(R.drawable.img_pomade_alonz)
            .into(dialogBinding.imgProductDetail)

        dialogBinding.btnBuyNow.setOnClickListener {
            bottomSheetDialog.dismiss()
            val intent = Intent(requireContext(), KameraAlonzActivity::class.java).apply {
                putExtra("EXTRA_BUY_PRICE", product.price)
                putExtra("EXTRA_PRODUCT_NAME", product.name)
            }
            startActivity(intent)
        }

        bottomSheetDialog.show()
    }

    private fun getFallbackProducts(): List<ProductSupabaseModel> {
        return listOf(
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
    }

    @Suppress("DEPRECATION")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.main_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    @Suppress("DEPRECATION")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_faq -> {
                val intent = Intent(requireContext(), PanduanActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
