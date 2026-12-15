package com.example.projekmobileyohana

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projekmobileyohana.databinding.ActivityOrderHistoryBinding
import com.google.android.material.tabs.TabLayout
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OrderItem(
    val id: String,
    val productName: String,
    val quantity: Int,
    val totalPrice: Int,
    val paymentMethod: String,
    val date: String,
    val status: String
)

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var adapter: OrderAdapter
    private val allOrders = mutableListOf<OrderItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarOrderHistory
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.tabLayoutOrders.addTab(binding.tabLayoutOrders.newTab().setText("Diproses"))
        binding.tabLayoutOrders.addTab(binding.tabLayoutOrders.newTab().setText("Selesai"))

        adapter = OrderAdapter(emptyList())
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter

        loadOrdersFromPref()
        filterOrdersByTab(0)

        binding.tabLayoutOrders.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                filterOrdersByTab(tab?.position ?: 0)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadOrdersFromPref() {
        allOrders.clear()
        val ordersPref = getSharedPreferences("user_orders", Context.MODE_PRIVATE)
        val jsonStr = ordersPref.getString("orders_json", "[]") ?: "[]"

        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                allOrders.add(
                    OrderItem(
                        id = obj.optString("id", "ORD-001"),
                        productName = obj.optString("product_name", "Produk Clay"),
                        quantity = obj.optInt("quantity", 1),
                        totalPrice = obj.optInt("total_price", 0),
                        paymentMethod = obj.optString("payment_method", "Transfer Bank BCA"),
                        date = obj.optString("date", "Hari ini"),
                        status = obj.optString("status", "Diproses")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (allOrders.isEmpty()) {
            allOrders.add(
                OrderItem(
                    id = "ORD-000",
                    productName = "Honey Bear Clay Pot",
                    quantity = 1,
                    totalPrice = 85000,
                    paymentMethod = "GoPay / QRIS",
                    date = "10 Okt 2024",
                    status = "Selesai"
                )
            )
        }
    }

    private fun filterOrdersByTab(position: Int) {
        val targetStatus = if (position == 0) "Diproses" else "Selesai"
        val filtered = allOrders.filter { it.status.equals(targetStatus, ignoreCase = true) }
        adapter.updateData(filtered)
    }

    private class OrderAdapter(private var orders: List<OrderItem>) :
        RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

        class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val date: TextView = itemView.findViewById(R.id.tvOrderDate)
            val status: TextView = itemView.findViewById(R.id.tvOrderStatus)
            val productName: TextView = itemView.findViewById(R.id.tvOrderProductName)
            val details: TextView = itemView.findViewById(R.id.tvOrderDetails)
            val totalPrice: TextView = itemView.findViewById(R.id.tvOrderTotalPrice)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_order_history, parent, false)
            return OrderViewHolder(view)
        }

        override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
            val order = orders[position]
            holder.date.text = order.date
            holder.status.text = order.status
            holder.productName.text = order.productName
            holder.details.text = "${order.quantity} barang • ${order.paymentMethod}"
            holder.totalPrice.text = "Rp${order.totalPrice}"
        }

        override fun getItemCount(): Int = orders.size

        fun updateData(newOrders: List<OrderItem>) {
            orders = newOrders
            notifyDataSetChanged()
        }
    }
}
