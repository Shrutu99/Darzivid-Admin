package com.example.darzividadmin

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.darzividadmin.adapter.PendingOrderAdapter
import com.example.darzividadmin.databinding.ActivityPendingOrderBinding
import com.example.darzividadmin.model.OrderDetails
import com.google.firebase.database.*

class PendingOrderActivity : AppCompatActivity(), PendingOrderAdapter.OnItemClicked {
    private lateinit var binding: ActivityPendingOrderBinding
    private var listOfName: MutableList<String> = mutableListOf()
    private var listOfTotalPrice: MutableList<String> = mutableListOf()
    private var listOfImageFirstserviceOrder: MutableList<String> = mutableListOf()
    private var listOfOrderItem: MutableList<OrderDetails> = mutableListOf()
    private lateinit var database: FirebaseDatabase
    private lateinit var databaseOrderDetails: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPendingOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()
        databaseOrderDetails = database.reference.child("OrderDetails")

        getOrdersDetails()

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun getOrdersDetails() {
        databaseOrderDetails.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listOfOrderItem.clear()  // Clear previous data to prevent duplicates
                if (!snapshot.exists()) {
                    Toast.makeText(this@PendingOrderActivity, "No Pending Orders", Toast.LENGTH_SHORT).show()
                    return
                }

                for (orderSnapshot in snapshot.children) {
                    val orderDetails = orderSnapshot.getValue(OrderDetails::class.java)
                    orderDetails?.let {
                        listOfOrderItem.add(it)
                    }
                }

                addDataToListForRecyclerView()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PendingOrderActivity, "Failed to load orders", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun addDataToListForRecyclerView() {
        listOfName.clear()
        listOfTotalPrice.clear()
        listOfImageFirstserviceOrder.clear()

        for (orderItem in listOfOrderItem) {
            orderItem.userName?.let { listOfName.add(it) }
            orderItem.totalPrice?.let { listOfTotalPrice.add(it) }
            orderItem.serviceImages?.filterNot { it.isEmpty() }?.forEach {
                listOfImageFirstserviceOrder.add(it)
            }
        }

        setAdapter()
    }

    private fun setAdapter() {
        if (listOfName.isEmpty() || listOfTotalPrice.isEmpty() || listOfImageFirstserviceOrder.isEmpty()) {
            Toast.makeText(this, "No Pending Orders", Toast.LENGTH_SHORT).show()
            return
        }

        binding.pendingOrderRecyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = PendingOrderAdapter(this, listOfName, listOfTotalPrice, listOfImageFirstserviceOrder, this)
        binding.pendingOrderRecyclerView.adapter = adapter
    }

    override fun onItemClickListener(position: Int) {
        if (position < listOfOrderItem.size) {
            val intent = Intent(this, OrderDetailsActivity::class.java)
            intent.putExtra("UserOrderDetails", listOfOrderItem[position])
            startActivity(intent)
        }
    }

    override fun onItemAcceptClickListener(position: Int) {
        if (position < listOfOrderItem.size) {
            val childItemPushKey = listOfOrderItem[position].itemPushKey
            val clickItemOrderReference = childItemPushKey?.let {
                database.reference.child("OrderDetails").child(it)
            }
            clickItemOrderReference?.child("orderAccepted")?.setValue(true)
            updateOrderAcceptStatus(position)
        }
    }

    override fun onItemDispatchClickListener(position: Int) {
        if (position < listOfOrderItem.size) {
            val dispatchItemPushKey = listOfOrderItem[position].itemPushKey ?: return
            val dispatchItemOrderReference = database.reference.child("CompletedOrder").child(dispatchItemPushKey)
            dispatchItemOrderReference.setValue(listOfOrderItem[position])
                .addOnSuccessListener {
                    deleteThisItemFromOrderDetails(dispatchItemPushKey)
                }
        }
    }

    private fun deleteThisItemFromOrderDetails(dispatchItemPushKey: String) {
        val orderDetailsItemsReference = database.reference.child("OrderDetails").child(dispatchItemPushKey)
        orderDetailsItemsReference.removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Order is Dispatched", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to Dispatch Order", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateOrderAcceptStatus(position: Int) {
        if (position < listOfOrderItem.size) {
            val userIdOfClickedItem = listOfOrderItem[position].userUid ?: return
            val pushKeyOfClickedItem = listOfOrderItem[position].itemPushKey ?: return
            val buyHistoryReference = database.reference.child("user").child(userIdOfClickedItem)
                .child("BuyHistory").child(pushKeyOfClickedItem)
            buyHistoryReference.child("orderAccepted").setValue(true)
            databaseOrderDetails.child(pushKeyOfClickedItem).child("orderAccepted").setValue(true)
        }
    }
}
