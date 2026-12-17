package com.example.slm_doritos.camera

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.slm_doritos.databinding.FragmentTabQrcodeBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

class TabQrcodeFragment : Fragment() {

    private var _binding: FragmentTabQrcodeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabQrcodeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val buyPrice = activity?.intent?.getStringExtra("EXTRA_BUY_PRICE")
        val productName = activity?.intent?.getStringExtra("EXTRA_PRODUCT_NAME")
        if (!buyPrice.isNullOrEmpty()) {
            val cleanPrice = buyPrice.replace("Rp ", "").trim()
            binding.edtQrInput.setText(cleanPrice)
            if (!productName.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Pembayaran untuk $productName ($buyPrice)", Toast.LENGTH_LONG).show()
            }
        }

        val defaultAmount = binding.edtQrInput.text.toString().trim()
        val formattedAmount = if (defaultAmount.startsWith("Rp ")) defaultAmount else "Rp $defaultAmount"
        binding.ivQrCode.setImageBitmap(createQR("QRIS-ALONZ-BAYAR: $formattedAmount"))

        binding.btnGenerate.setOnClickListener {
            val amountText = binding.edtQrInput.text.toString().trim()
            if (amountText.isEmpty()) {
                Toast.makeText(requireContext(), "Nominal pembayaran tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val fullAmount = if (amountText.startsWith("Rp ")) amountText else "Rp $amountText"
            binding.ivQrCode.setImageBitmap(createQR("QRIS-ALONZ-BAYAR: $fullAmount"))
            Toast.makeText(requireContext(), "QRIS Pembayaran $fullAmount Berhasil Dibuat!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createQR(text: String): Bitmap {
        val writer = QRCodeWriter()
        val matrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            500,
            500,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )
        return Bitmap.createBitmap(500, 500, Bitmap.Config.RGB_565).apply {
            for (x in 0 until 500) {
                for (y in 0 until 500) {
                    setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
