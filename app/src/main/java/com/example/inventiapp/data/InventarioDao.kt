package com.example.inventiapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.example.inventiapp.model.Productos
import kotlinx.coroutines.flow.Flow
import com.example.inventiapp.model.Movimiento
@Dao
interface InventarioDao {
    @Query("SELECT * FROM productos")
    fun getAllProducts(): Flow<List<Productos>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Productos)

    @Update
    suspend fun updateProduct(product: Productos)

    @Query("SELECT * FROM productos WHERE sku = :sku")
    suspend fun getProductBySku(sku: String): Productos?
    @Query("SELECT * FROM movimientos ORDER BY fecha DESC")

    fun getAllMovimientos(): Flow<List<Movimiento>>
    @Insert
    suspend fun insertMovimiento(movimiento: Movimiento)

    @Delete
    suspend fun deleteProducto(producto: Productos)
}