
package com.example.projekmobileyohana

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.projekmobileyohana.databinding.ActivityCatalogBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private lateinit var catalogAdapter: CatalogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarCatalog)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        catalogAdapter = CatalogAdapter(emptyList()) { selectedProduct ->
            showActionOptionsDialog(selectedProduct)
        }

        binding.rvCatalog.layoutManager = GridLayoutManager(this, 2)
        binding.rvCatalog.adapter = catalogAdapter

        binding.btnAddProduct.setOnClickListener {
            showProductFormDialog(existingProduct = null)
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

                        Log.e(
                            "SUPABASE_GET",
                            "Code: ${response.code()}, Error: $errorMessage"
                        )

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

    // PILIHAN EDIT DAN HAPUS PRODUK
    private fun showActionOptionsDialog(product: Product) {
        val options = arrayOf("Edit Produk", "Hapus Produk")

        AlertDialog.Builder(this)
            .setTitle(product.nama_produk)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showProductFormDialog(existingProduct = product)
                    1 -> confirmDeleteProduct(product)
                }
            }
            .show()
    }

    // FORM TAMBAH DAN EDIT PRODUK
    private fun showProductFormDialog(existingProduct: Product?) {
        val isEdit = existingProduct != null

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val etNama = EditText(this).apply {
            hint = "Nama Produk (contoh: Clay Honey Bear)"
            setText(existingProduct?.nama_produk ?: "")
        }

        val etDeskripsi = EditText(this).apply {
            hint = "Deskripsi / Label (contoh: BEST SELLER)"
            setText(existingProduct?.deskripsi ?: "")
        }

        val etHarga = EditText(this).apply {
            hint = "Harga (angka saja, contoh: 35000)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingProduct?.harga?.toString() ?: "")
        }

        val etStok = EditText(this).apply {
            hint = "Stok (angka saja, contoh: 15)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingProduct?.stok?.toString() ?: "")
        }

        layout.addView(etNama)
        layout.addView(etDeskripsi)
        layout.addView(etHarga)
        layout.addView(etStok)

        AlertDialog.Builder(this)
            .setTitle(
                if (isEdit) "Edit Produk" else "Tambah Produk Baru"
            )
            .setView(layout)
            .setPositiveButton(
                if (isEdit) "Simpan Perubahan" else "Tambah"
            ) { _, _ ->

                val nama = etNama.text.toString().trim()
                val deskripsi = etDeskripsi.text.toString().trim()
                val harga = etHarga.text.toString().toIntOrNull()
                val stok = etStok.text.toString().toIntOrNull()

                if (nama.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Nama produk wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (harga == null || harga < 0) {
                    Toast.makeText(
                        this,
                        "Harga harus diisi dengan angka 0 atau lebih",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (stok == null || stok < 0) {
                    Toast.makeText(
                        this,
                        "Stok harus diisi dengan angka 0 atau lebih",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val payload = Product(
                    nama_produk = nama,
                    deskripsi = deskripsi,
                    harga = harga,
                    stok = stok
                )

                if (isEdit && existingProduct?.id != null) {
                    updateProductInSupabase(
                        existingProduct.id,
                        payload
                    )
                } else {
                    createProductInSupabase(payload)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // TAMBAH PRODUK KE SUPABASE
    private fun createProductInSupabase(product: Product) {
        SupabaseClient.apiService.createProduct(product)
            .enqueue(object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@CatalogActivity,
                            "Produk ditambahkan!",
                            Toast.LENGTH_SHORT
                        ).show()

                        fetchProducts()
                    } else {
                        val errorMessage = response.errorBody()?.string()

                        Log.e(
                            "SUPABASE_INSERT",
                            "Code: ${response.code()}, Error: $errorMessage"
                        )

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

    // UPDATE PRODUK DI SUPABASE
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
                    Toast.makeText(
                        this@CatalogActivity,
                        "Produk diperbarui!",
                        Toast.LENGTH_SHORT
                    ).show()

                    fetchProducts()
                } else {
                    val errorMessage = response.errorBody()?.string()

                    Log.e(
                        "SUPABASE_UPDATE",
                        "Code: ${response.code()}, Error: $errorMessage"
                    )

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

    // KONFIRMASI HAPUS PRODUK
    private fun confirmDeleteProduct(product: Product) {
        val productId = product.id ?: return

        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage(
                "Yakin ingin menghapus '${product.nama_produk}' dari katalog?"
            )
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

                            Log.e(
                                "SUPABASE_DELETE",
                                "Code: ${response.code()}, Error: $errorMessage"
                            )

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
