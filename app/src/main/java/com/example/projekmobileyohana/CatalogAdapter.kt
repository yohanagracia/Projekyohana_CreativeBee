package com.example.projekmobileyohana

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class CatalogAdapter(
    private var productList: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<CatalogAdapter.ProductViewHolder>() {

    private val defaultImages = listOf(
        R.drawable.clay_honey_bear,
        R.drawable.clay_froggie_pot,
        R.drawable.white_rabbit_clay,
        R.drawable.mini_croissant_clay
    )

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val badge: TextView = itemView.findViewById(R.id.tvBadge)
        val image: ImageView = itemView.findViewById(R.id.imgProduct)
        val name: TextView = itemView.findViewById(R.id.tvProductName)
        val rating: TextView = itemView.findViewById(R.id.tvRating)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_catalog, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        holder.name.text = product.nama_produk
        holder.badge.text = product.deskripsi.ifEmpty { "CLAY CRAFT" }
        holder.rating.text = "Stok: ${product.stok}"
        holder.price.text = "Rp${product.harga}"

        val defaultImageRes = defaultImages[position % defaultImages.size]
        if (!product.gambar_url.isNullOrBlank()) {
            Glide.with(holder.itemView.context)
                .load(product.gambar_url)
                .placeholder(defaultImageRes)
                .error(defaultImageRes)
                .into(holder.image)
        } else {
            holder.image.setImageResource(defaultImageRes)
        }

        holder.itemView.setOnClickListener {
            onItemClick(product)
        }
    }

    override fun getItemCount(): Int = productList.size

    fun updateData(newList: List<Product>) {
        productList = newList
        notifyDataSetChanged()
    }
}