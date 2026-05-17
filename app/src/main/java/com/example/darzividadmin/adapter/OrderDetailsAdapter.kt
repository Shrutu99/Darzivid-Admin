package com.example.darzividadmin.adapter

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.darzividadmin.databinding.OrderDetailItemBinding

class OrderDetailsAdapter(
    private var context: Context,
    private var customerNames: ArrayList<String>,
    private var serviceImages: ArrayList<String>,
    private var serviceQuantitys: ArrayList<Int>,
    private var servicePrices: ArrayList<String>
) : RecyclerView.Adapter<OrderDetailsAdapter.OrderDetailsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderDetailsViewHolder {
        val binding =
            OrderDetailItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderDetailsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderDetailsViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int = customerNames.size

    inner class OrderDetailsViewHolder(private val binding: OrderDetailItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.apply {
                // Corrected view references
                customername.text = customerNames[position] // Use binding.customerName
                serviceQuantity.text = serviceQuantitys[position].toString() // Use binding.serviceQuantity

                // Load image with Glide
                val uriString = serviceImages[position]
                val uri = Uri.parse(uriString)
                Glide.with(context).load(uri).into(serviceImage)

                servicePrice.text = servicePrices[position] // Use binding.servicePrice
            }
        }
    }
}
