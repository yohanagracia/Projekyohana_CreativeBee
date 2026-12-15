package com.example.projekmobileyohana

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkshopAdapter(
    private var workshopList: List<Workshop>,
    private val isAdmin: Boolean = false,
    private val onEditClick: (Workshop) -> Unit = {},
    private val onDeleteClick: (Workshop) -> Unit = {},
    private val onItemClick: (Workshop) -> Unit = {}
) : RecyclerView.Adapter<WorkshopAdapter.WorkshopViewHolder>() {

    class WorkshopViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView = itemView.findViewById(R.id.tvWorkshopTitle)
        val description: TextView = itemView.findViewById(R.id.tvWorkshopDescription)
        val location: TextView = itemView.findViewById(R.id.tvWorkshopLocation)
        val schedule: TextView = itemView.findViewById(R.id.tvWorkshopSchedule)
        val price: TextView = itemView.findViewById(R.id.tvWorkshopPrice)
        val edit: Button = itemView.findViewById(R.id.btnEditWorkshop)
        val delete: Button = itemView.findViewById(R.id.btnDeleteWorkshop)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkshopViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workshop, parent, false)

        return WorkshopViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkshopViewHolder,
        position: Int
    ) {
        val workshop = workshopList[position]

        holder.title.text = workshop.judul_workshop
        holder.description.text = workshop.deskripsi
        holder.location.text = "📍 ${workshop.lokasi}"
        holder.schedule.text = "🕐 ${workshop.jadwal}"
        holder.price.text = "Rp${workshop.harga}"

        if (isAdmin) {
            holder.edit.visibility = View.VISIBLE
            holder.delete.visibility = View.VISIBLE

            holder.edit.setOnClickListener {
                onEditClick(workshop)
            }

            holder.delete.setOnClickListener {
                onDeleteClick(workshop)
            }
        } else {
            holder.edit.visibility = View.GONE
            holder.delete.visibility = View.GONE

            holder.itemView.setOnClickListener {
                onItemClick(workshop)
            }
        }
    }

    override fun getItemCount(): Int = workshopList.size

    fun updateData(newList: List<Workshop>) {
        workshopList = newList
        notifyDataSetChanged()
    }
}
