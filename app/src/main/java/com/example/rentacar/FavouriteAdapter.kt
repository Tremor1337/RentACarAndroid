package com.example.rentacar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FavouriteAdapter(
    private var items: List<Car>,
    private val onClick: (Car) -> Unit
) : RecyclerView.Adapter<FavouriteAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.imgFav)
        val name: TextView = v.findViewById(R.id.txtFavName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favourite, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val car = items[position]
        holder.img.setImageResource(car.imageRes)
        holder.name.text = car.name
        holder.itemView.setOnClickListener { onClick(car) }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<Car>) {
        items = newItems
        notifyDataSetChanged()
    }
}
