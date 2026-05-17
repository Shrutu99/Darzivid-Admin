package com.example.darzividadmin.adapter

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.darzividadmin.databinding.ItemItemBinding
import com.example.darzividadmin.model.AllMenu
import com.google.firebase.database.DatabaseReference

class MenuItemAdapter(
    private val context: Context,
    private val menuList: ArrayList<AllMenu>,
    databaseReference: DatabaseReference,
    private val onDeleteClickListener: (position: Int) -> Unit
) : RecyclerView.Adapter<MenuItemAdapter.AddItemViewHolder>() {

    private val itemQuantities = MutableList(menuList.size) { 1 }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddItemViewHolder {
        val binding = ItemItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AddItemViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int = menuList.size

    inner class AddItemViewHolder(private val binding: ItemItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val menuItem = menuList.getOrNull(position) ?: return  // Prevent crash

            binding.apply {
                val quantity = itemQuantities.getOrNull(position) ?: 1
                val uri = Uri.parse(menuItem.serviceImage ?: "")

                serviceNameTextView.text = menuItem.serviceName ?: "Unknown"
                servicepriceTextView.text = menuItem.servicePrice ?: "N/A"
                Glide.with(context).load(uri).into(serviceImageView)
                quantityTextVIew.text = quantity.toString()

                minusButton.setOnClickListener { decreaseQuantity(position) }
                pluseButton.setOnClickListener { increaseQuantity(position) }
                deleteButton.setOnClickListener { deleteItem(position) }
            }
        }

        private fun increaseQuantity(position: Int) {
            if (position in itemQuantities.indices && itemQuantities[position] < 10) {
                itemQuantities[position]++
                binding.quantityTextVIew.text = itemQuantities[position].toString()
            }
        }

        private fun decreaseQuantity(position: Int) {
            if (position in itemQuantities.indices && itemQuantities[position] > 1) {
                itemQuantities[position]--
                binding.quantityTextVIew.text = itemQuantities[position].toString()
            }
        }

        private fun deleteItem(position: Int) {
            if (position in menuList.indices) {
                menuList.removeAt(position)
                itemQuantities.removeAt(position)  // Ensure both lists remain in sync
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, menuList.size)
                onDeleteClickListener(position)
            }
        }
    }
}
