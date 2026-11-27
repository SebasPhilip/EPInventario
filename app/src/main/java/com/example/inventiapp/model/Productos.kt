package com.example.inventiapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class ProductResponse(
    val products: List<Productos>
)

@Entity(tableName = "productos")
data class Productos(@PrimaryKey val sku: String,
                     @SerializedName("title") val nombre: String,
                     var stock: Int,
                     @SerializedName("minimumOrderQuantity") val minStock: Int,
                     val id: Int = 0
)