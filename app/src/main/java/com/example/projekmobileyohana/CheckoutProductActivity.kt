package com.example.projekmobileyohana

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.projekmobileyohana.databinding.ActivityCheckoutProductBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutProductBinding

    private var unitPrice: Int = 0
    private var quantity: Int = 1
    private var selectedPaymentMethod: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCheckoutProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarCheckout
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val productName = intent.getStringExtra("PRODUCT_NAME") ?: "Produk Clay"
        unitPrice = intent.getIntExtra("PRODUCT_PRICE", 0)
        val productImage = intent.getStringExtra("PRODUCT_IMAGE")

        binding.tvCheckoutProductName.text = productName
        binding.tvCheckoutProductPrice.text = "Rp$unitPrice"

        if (!productImage.isNullOrBlank()) {
            Glide.with(this)
                .load(productImage)
                .placeholder(R.drawable.clay_honey_bear)
                .error(R.drawable.clay_honey_bear)
                .into(binding.imgCheckout)
        } else {
            binding.imgCheckout.setImageResource(R.drawable.clay_honey_bear)
        }

        val userPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        binding.etCheckoutPhone.setText(userPref.getString("user_phone", ""))

        updateTotal()

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateTotal()
            }
        }

        binding.btnPlus.setOnClickListener {
            quantity++
            updateTotal()
        }

        binding.btnSelectPayment.setOnClickListener {
            val address = binding.etCheckoutAddress.text.toString().trim()
            val phone = binding.etCheckoutPhone.text.toString().trim()

            if (address.isEmpty()) {
                binding.etCheckoutAddress.error = "Alamat pengiriman wajib diisi"
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                binding.etCheckoutPhone.error = "Nomor kontak wajib diisi"
                return@setOnClickListener
            }

            showPaymentBottomSheet(productName, address, phone)
        }
    }

    private fun updateTotal() {
        binding.tvQuantity.text = quantity.toString()
        val total = unitPrice * quantity
        binding.tvTotalPrice.text = "Rp$total"
    }

    private fun showPaymentBottomSheet(productName: String, address: String, phone: String) {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_payment, null)
        dialog.setContentView(view)

        val btnBca = view.findViewById<Button>(R.id.btnPayBca)
        val btnGopay = view.findViewById<Button>(R.id.btnPayGopay)
        val btnCod = view.findViewById<Button>(R.id.btnPayCod)

        btnBca?.setOnClickListener {
            selectedPaymentMethod = "Transfer Bank BCA"
            binding.tvSelectedPayment.text = selectedPaymentMethod
            dialog.dismiss()
            processOrder(productName, address, phone)
        }

        btnGopay?.setOnClickListener {
            selectedPaymentMethod = "GoPay / QRIS"
            binding.tvSelectedPayment.text = selectedPaymentMethod
            dialog.dismiss()
            processOrder(productName, address, phone)
        }

        btnCod?.setOnClickListener {
            selectedPaymentMethod = "COD (Bayar di Tempat)"
            binding.tvSelectedPayment.text = selectedPaymentMethod
            dialog.dismiss()
            processOrder(productName, address, phone)
        }

        dialog.show()
    }

    private fun processOrder(productName: String, address: String, phone: String) {
        val total = unitPrice * quantity
        val dateStr = SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date())

        val ordersPref = getSharedPreferences("user_orders", Context.MODE_PRIVATE)
        val existingOrders = ordersPref.getString("orders_json", "[]") ?: "[]"
        val jsonArray = try {
            JSONArray(existingOrders)
        } catch (e: Exception) {
            JSONArray()
        }

        val orderObj = JSONObject().apply {
            put("id", "ORD-${System.currentTimeMillis()}")
            put("product_name", productName)
            put("quantity", quantity)
            put("total_price", total)
            put("payment_method", selectedPaymentMethod)
            put("address", address)
            put("phone", phone)
            put("date", dateStr)
            put("status", "Diproses")
        }

        jsonArray.put(orderObj)

        ordersPref.edit().putString("orders_json", jsonArray.toString()).apply()

        Toast.makeText(this, "Pesanan berhasil dibuat!", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, OrderHistoryActivity::class.java)
        startActivity(intent)
        finish()
    }
}
