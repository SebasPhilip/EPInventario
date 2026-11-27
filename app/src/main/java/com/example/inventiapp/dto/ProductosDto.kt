package com.example.inventiapp.dto

import com.example.inventiapp.model.Productos
import com.google.gson.annotations.SerializedName

data class ProductResponseDto(
    val products: List<ProductoDto>
)

data class ProductoDto(
    val sku: String,
    @SerializedName("title")
    val nombre: String,
    val stock: Int,
    @SerializedName("minimumOrderQuantity")
    val minStock: Int
) {
    fun toModel() = Productos(sku = sku, nombre = nombre, stock = stock, minStock = minStock)

    companion object {
        fun from(p: Productos) = ProductoDto(p.sku, p.nombre, p.stock, p.minStock)
    }
}