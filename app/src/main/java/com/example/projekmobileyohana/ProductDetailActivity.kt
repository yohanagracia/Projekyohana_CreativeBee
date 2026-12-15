package com.example.projekmobileyohana

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.projekmobileyohana.databinding.ActivityProductDetailBinding
import org.json.JSONArray
import org.json.JSONObject

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarProductDetail
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""
        val productName = intent.getStringExtra("PRODUCT_NAME") ?: "Produk Clay"
        val productDesc = intent.getStringExtra("PRODUCT_DESC") ?: ""
        val productPrice = intent.getIntExtra("PRODUCT_PRICE", 0)
        val productStock = intent.getIntExtra("PRODUCT_STOCK", 0)
        val productImage = intent.getStringExtra("PRODUCT_IMAGE")

        binding.tvProductNameDetail.text = productName
        binding.tvProductPriceDetail.text = "Rp$productPrice"
        binding.tvProductStockDetail.text = "Stok: $productStock"
        binding.tvProductDescDetail.text = productDesc.ifEmpty { "Produk kerajinan clay eksklusif buatan tangan dari Creative Bee." }

        if (!productImage.isNullOrBlank()) {
            Glide.with(this)
                .load(productImage)
                .placeholder(R.drawable.clay_honey_bear)
                .error(R.drawable.clay_honey_bear)
                .into(binding.imgProductDetail)
        } else {
            binding.imgProductDetail.setImageResource(R.drawable.clay_honey_bear)
        }

        binding.btnAddToCart.setOnClickListener {
            addToCart(productId, productName, productPrice, productImage)
        }

        binding.btnBuyNow.setOnClickListener {
            val intent = Intent(this, CheckoutProductActivity::class.java).apply {
                putExtra("PRODUCT_ID", productId)
                putExtra("PRODUCT_NAME", productName)
                putExtra("PRODUCT_PRICE", productPrice)
                putExtra("PRODUCT_IMAGE", productImage)
            }
            startActivity(intent)
        }
    }

    private fun addToCart(id: String, name: String, price: Int, imageUrl: String?) {
        val prefs = getSharedPreferences("user_cart", Context.MODE_PRIVATE)
        val existingJson = prefs.getString("cart_json", "[]") ?: "[]"
        val jsonArray = try {
            JSONArray(existingJson)
        } catch (e: Exception) {
            JSONArray()
        }

        var found = false
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            if (obj.optString("id") == id) {
                val currentQty = obj.optInt("quantity", 1)
                obj.put("quantity", currentQty + 1)
                found = true
                break
            }
        }

        if (!found) {
            val newObj = JSONObject().apply {
                put("id", id)
                put("name", name)
                put("price", price)
                put("quantity", 1)
                put("image_url", imageUrl ?: "")
            }
            jsonArray.put(newObj)
        }

        prefs.edit().putString("cart_json", jsonArray.toString()).apply()

        Toast.makeText(this, "Produk berhasil dimasukkan ke keranjang! 🛒", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, CartActivity::class.java)
        startActivity(intent)
    }
}
