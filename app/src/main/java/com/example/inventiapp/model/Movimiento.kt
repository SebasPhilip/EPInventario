package com.example.inventiapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sku: String,
    val nombreProducto: String,
    val cantidad: Int,
    val esEntrada: Boolean,
    val fecha: Long = System.currentTimeMillis()
)