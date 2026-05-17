package com.example.darzividadmin

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.darzividadmin.databinding.ActivityAddItemBinding
import com.example.darzividadmin.model.AllMenu
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage

class AddItemActivity : AppCompatActivity() {

    // service item Details

    private lateinit var servicePrice: String
    private lateinit var serviceName: String
    private lateinit var serviceDescription: String
    private lateinit var serviceIngredient: String
    private  var serviceImageUri: Uri? = null

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    private val binding: ActivityAddItemBinding by lazy {
        ActivityAddItemBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        // initialize FireBase
        auth = FirebaseAuth.getInstance()
        // Initialize Firebase database instance
        database = FirebaseDatabase.getInstance()

        binding.AddItemButton.setOnClickListener {
            // Get Data from Filed
            serviceName = binding.serviceName.text.toString().trim()
            servicePrice = binding.servicePrice.text.toString().trim()
            serviceDescription = binding.description.text.toString().trim()
            serviceIngredient= binding.ingredint.text.toString().trim()

            if (!(serviceName.isBlank()||servicePrice.isBlank()||serviceDescription.isBlank()||serviceIngredient.isBlank())){
                uploadData()
                Toast.makeText(this, "Item Add Successfully", Toast.LENGTH_SHORT).show()
                finish()
            }else{
                Toast.makeText(this, "Fill all the details", Toast.LENGTH_SHORT).show()
            }
        }
        binding.selectImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun uploadData() {

        // get a reference to the "menu" node in the database
        val menuRef = database.getReference("menu")
        // Generate a unique key for the new menu item
        val newItemKey = menuRef.push().key

        if (serviceImageUri != null){

            val storageRef = FirebaseStorage.getInstance().reference
            val imageRef = storageRef.child("menu_images/${newItemKey}.jpg")
            val uploadTask =  imageRef.putFile(serviceImageUri!!)

            uploadTask.addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener {
                        downloadUrl->
                    //
                    //Create a new menu item
                    val newItem = AllMenu(
                        newItemKey,
                        serviceName = serviceName,
                        servicePrice = servicePrice,
                        serviceDescription = serviceDescription,
                        serviceImage = downloadUrl.toString(),
                        serviceIngredient = serviceIngredient,
                    )
                    newItemKey?.let {
                            key ->
                        menuRef.child(key).setValue(newItem).addOnSuccessListener {
                            Toast.makeText(this, "data uploaded successfully", Toast.LENGTH_SHORT).show()
                        }
                            .addOnFailureListener {
                                Toast.makeText(this, "data uploaded failed", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Image Upload failed", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "Please select an image ", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                binding.selectedImage.setImageURI(uri)
                serviceImageUri = uri
            }
        }
}