package com.example.projekmobileyohana

data class Product(
    val id: String? = null,
    val nama_produk: String = "",
    val deskripsi: String = "",
    val harga: Int = 0,
    val stok: Int = 0,
    val gambar_url: String? = null
)