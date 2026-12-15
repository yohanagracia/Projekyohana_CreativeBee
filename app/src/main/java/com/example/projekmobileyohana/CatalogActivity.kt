package com.example.projekmobileyohana

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.example.projekmobileyohana.databinding.ActivityCatalogBinding
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.util.UUID

class CatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private lateinit var catalogAdapter: CatalogAdapter

    private var capturedImage: Bitmap? = null
    private var activeImagePreview: ImageView? = null

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                capturedImage = bitmap
                activeImagePreview?.setImageBitmap(bitmap)

                Toast.makeText(
                    this,
                    "Foto produk berhasil diambil!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Pengambilan foto dibatalkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarCatalog)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val isAdmin = sharedPref.getString("userRole", "customer") == "admin"

        if (!isAdmin) {
            binding.btnAddProduct.visibility = android.view.View.GONE
        } else {
            binding.btnAddProduct.visibility = android.view.View.VISIBLE
        }

        catalogAdapter = CatalogAdapter(emptyList()) { selectedProduct ->
            if (isAdmin) {
                showActionOptionsDialog(selectedProduct)
            } else {
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra("PRODUCT_ID", selectedProduct.id)
                    putExtra("PRODUCT_NAME", selectedProduct.nama_produk)
                    putExtra("PRODUCT_DESC", selectedProduct.deskripsi)
                    putExtra("PRODUCT_PRICE", selectedProduct.harga)
                    putExtra("PRODUCT_STOCK", selectedProduct.stok)
                    putExtra("PRODUCT_IMAGE", selectedProduct.gambar_url)
                }
                startActivity(intent)
            }
        }

        binding.rvCatalog.layoutManager = GridLayoutManager(this, 2)
        binding.rvCatalog.adapter = catalogAdapter

        binding.btnAddProduct.setOnClickListener {
            showProductFormDialog(null)
        }

        binding.btnWebsite.setOnClickListener {
            startActivity(Intent(this, WebsiteActivity::class.java))
        }

        fetchProducts()
    }

    // MENAMPILKAN DATA PRODUK
    private fun fetchProducts() {
        SupabaseClient.apiService.getProducts()
            .enqueue(object : Callback<List<Product>> {

                override fun onResponse(
                    call: Call<List<Product>>,
                    response: Response<List<Product>>
                ) {
                    if (response.isSuccessful) {
                        catalogAdapter.updateData(
                            response.body() ?: emptyList()
                        )
                    } else {
                        val errorMessage = response.errorBody()?.string()
                        Log.e("SUPABASE_GET", "Code: ${response.code()}, Error: $errorMessage")

                        Toast.makeText(
                            this@CatalogActivity,
                            "Gagal memuat produk (${response.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<Product>>,
                    t: Throwable
                ) {
                    Log.e("SUPABASE_GET", "Error koneksi", t)

                    Toast.makeText(
                        this@CatalogActivity,
                        "Error koneksi: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // PILIHAN EDIT DAN HAPUS
    private fun showActionOptionsDialog(product: Product) {
        val options = arrayOf("Edit Produk", "Hapus Produk")

        AlertDialog.Builder(this)
            .setTitle(product.nama_produk)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showProductFormDialog(product)
                    1 -> confirmDeleteProduct(product)
                }
            }
            .show()
    }

    // FORM TAMBAH DAN EDIT PRODUK
    private fun showProductFormDialog(existingProduct: Product?) {
        val isEdit = existingProduct != null
        capturedImage = null

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        // PREVIEW FOTO
        val imagePreview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                350
            )
            scaleType = ImageView.ScaleType.CENTER_CROP

            if (!existingProduct?.gambar_url.isNullOrBlank()) {
                Glide.with(this@CatalogActivity)
                    .load(existingProduct?.gambar_url)
                    .placeholder(android.R.drawable.ic_menu_camera)
                    .error(android.R.drawable.ic_menu_camera)
                    .into(this)
            } else {
                setImageResource(android.R.drawable.ic_menu_camera)
            }
        }

        activeImagePreview = imagePreview

        // TOMBOL KAMERA
        val btnAmbilFoto = Button(this).apply {
            text = "Ambil Foto Produk"
            setOnClickListener {
                cameraLauncher.launch(null)
            }
        }

        val etNama = EditText(this).apply {
            hint = "Nama Produk"
            setText(existingProduct?.nama_produk ?: "")
        }

        val etDeskripsi = EditText(this).apply {
            hint = "Deskripsi / Label"
            setText(existingProduct?.deskripsi ?: "")
        }

        val etHarga = EditText(this).apply {
            hint = "Harga"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingProduct?.harga?.toString() ?: "")
        }

        val etStok = EditText(this).apply {
            hint = "Stok"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingProduct?.stok?.toString() ?: "")
        }

        layout.addView(imagePreview)
        layout.addView(btnAmbilFoto)
        layout.addView(etNama)
        layout.addView(etDeskripsi)
        layout.addView(etHarga)
        layout.addView(etStok)

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Produk" else "Tambah Produk Baru")
            .setView(layout)
            .setPositiveButton(if (isEdit) "Simpan Perubahan" else "Tambah", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val nama = etNama.text.toString().trim()
                    val deskripsi = etDeskripsi.text.toString().trim()
                    val harga = etHarga.text.toString().toIntOrNull()
                    val stok = etStok.text.toString().toIntOrNull()

                    if (nama.isEmpty()) {
                        etNama.error = "Nama produk wajib diisi"
                        return@setOnClickListener
                    }

                    if (harga == null || harga < 0) {
                        etHarga.error = "Harga tidak valid"
                        return@setOnClickListener
                    }

                    if (stok == null || stok < 0) {
                        etStok.error = "Stok tidak valid"
                        return@setOnClickListener
                    }

                    val payload = Product(
                        nama_produk = nama,
                        deskripsi = deskripsi,
                        harga = harga,
                        stok = stok
                    )

                    dialog.dismiss()
                    saveProductWithImage(payload, existingProduct)
                }
        }

        dialog.setOnDismissListener {
            activeImagePreview = null
        }

        dialog.show()
    }

    // UPLOAD FOTO KE SUPABASE STORAGE
    private fun saveProductWithImage(
        product: Product,
        existingProduct: Product?
    ) {
        val bitmap = capturedImage

        // JIKA TIDAK MENGAMBIL FOTO BARU
        if (bitmap == null) {
            val finalProduct = product.copy(
                gambar_url = existingProduct?.gambar_url
            )

            if (existingProduct?.id != null) {
                updateProductInSupabase(existingProduct.id, finalProduct)
            } else {
                createProductInSupabase(finalProduct)
            }
            return
        }

        val outputStream = ByteArrayOutputStream()

        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            85,
            outputStream
        )

        val imageBytes = outputStream.toByteArray()
        val fileName = "${UUID.randomUUID()}.jpg"

        val requestBody = imageBytes.toRequestBody(
            "image/jpeg".toMediaType()
        )

        Toast.makeText(
            this,
            "Mengunggah foto produk...",
            Toast.LENGTH_SHORT
        ).show()

        SupabaseClient.apiService.uploadProductImage(
            fileName,
            requestBody,
            "image/jpeg"
        ).enqueue(object : Callback<ResponseBody> {

            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {
                if (response.isSuccessful) {

                    // PERHATIKAN: BUCKET product-image
                    val imageUrl =
                        "https://figzhbpcxdjwydgubjgg.supabase.co/storage/v1/object/public/product-image/$fileName"

                    val finalProduct = product.copy(
                        gambar_url = imageUrl
                    )

                    if (existingProduct?.id != null) {
                        updateProductInSupabase(
                            existingProduct.id,
                            finalProduct
                        )
                    } else {
                        createProductInSupabase(finalProduct)
                    }

                } else {
                    val error = response.errorBody()?.string()
                    Log.e("UPLOAD_IMAGE", "Code: ${response.code()}, Error: $error")

                    Toast.makeText(
                        this@CatalogActivity,
                        "Gagal upload foto: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<ResponseBody>,
                t: Throwable
            ) {
                Log.e("UPLOAD_IMAGE", "Upload error", t)

                Toast.makeText(
                    this@CatalogActivity,
                    "Upload foto gagal: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    // TAMBAH PRODUK
    private fun createProductInSupabase(product: Product) {
        SupabaseClient.apiService.createProduct(product)
            .enqueue(object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {
                    if (response.isSuccessful) {
                        capturedImage = null

                        Toast.makeText(
                            this@CatalogActivity,
                            "Produk ditambahkan!",
                            Toast.LENGTH_SHORT
                        ).show()

                        fetchProducts()
                    } else {
                        val errorMessage = response.errorBody()?.string()
                        Log.e("SUPABASE_INSERT", "Code: ${response.code()}, Error: $errorMessage")

                        Toast.makeText(
                            this@CatalogActivity,
                            "Gagal menambah (${response.code()}): $errorMessage",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {
                    Log.e("SUPABASE_INSERT", "Error koneksi", t)

                    Toast.makeText(
                        this@CatalogActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // UPDATE PRODUK
    private fun updateProductInSupabase(
        productId: String,
        product: Product
    ) {
        SupabaseClient.apiService.updateProduct(
            "eq.$productId",
            product
        ).enqueue(object : Callback<Void> {

            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    capturedImage = null

                    Toast.makeText(
                        this@CatalogActivity,
                        "Produk diperbarui!",
                        Toast.LENGTH_SHORT
                    ).show()

                    fetchProducts()
                } else {
                    val errorMessage = response.errorBody()?.string()
                    Log.e("SUPABASE_UPDATE", "Code: ${response.code()}, Error: $errorMessage")

                    Toast.makeText(
                        this@CatalogActivity,
                        "Gagal memperbarui (${response.code()}): $errorMessage",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<Void>,
                t: Throwable
            ) {
                Log.e("SUPABASE_UPDATE", "Error koneksi", t)

                Toast.makeText(
                    this@CatalogActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    // HAPUS PRODUK
    private fun confirmDeleteProduct(product: Product) {
        val productId = product.id ?: return

        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage("Yakin ingin menghapus '${product.nama_produk}' dari katalog?")
            .setPositiveButton("Hapus") { _, _ ->

                SupabaseClient.apiService.deleteProduct(
                    "eq.$productId"
                ).enqueue(object : Callback<Void> {

                    override fun onResponse(
                        call: Call<Void>,
                        response: Response<Void>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@CatalogActivity,
                                "Produk dihapus!",
                                Toast.LENGTH_SHORT
                            ).show()

                            fetchProducts()
                        } else {
                            val errorMessage = response.errorBody()?.string()
                            Log.e("SUPABASE_DELETE", "Code: ${response.code()}, Error: $errorMessage")

                            Toast.makeText(
                                this@CatalogActivity,
                                "Gagal menghapus (${response.code()}): $errorMessage",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<Void>,
                        t: Throwable
                    ) {
                        Log.e("SUPABASE_DELETE", "Error koneksi", t)

                        Toast.makeText(
                            this@CatalogActivity,
                            "Error: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
