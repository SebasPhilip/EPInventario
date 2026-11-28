package com.example.inventiapp.repository

import com.example.inventiapp.data.InventarioDao
import com.example.inventiapp.model.Productos
import com.example.inventiapp.remote.RetrofitInstance
import kotlinx.coroutines.flow.Flow
import com.example.inventiapp.model.Movimiento
import com.example.inventiapp.remote.ApiService

class InventarioRepository(
    private val inventarioDao: InventarioDao,
    private val api: ApiService = RetrofitInstance.api
) {

    val producto: Flow<List<Productos>> = inventarioDao.getAllProducts()
    val movimientos: Flow<List<Movimiento>> = inventarioDao.getAllMovimientos()
    suspend fun syncProductosFromApi() {
        try {
            val response = api.getProductos()
            response.products.forEach { productoRemoto ->
                if (inventarioDao.getProductBySku(productoRemoto.sku) == null) {
                    inventarioDao.insertProduct(productoRemoto)
                }
            }
        } catch (e: Exception) {
            println("Error al sincronizar con la API: ${e.localizedMessage}")
        }
    }

    suspend fun crearProducto(nuevo: Productos): String {
        return try {
            val creado = api.crearProducto(nuevo)
            inventarioDao.insertProduct(nuevo.copy(id = creado.id))
            "Producto creado con éxito (ID API: ${creado.id})"
        } catch (e: Exception) {
            "Error al crear producto: ${e.localizedMessage}"
        }
    }

    suspend fun actualizarProducto(producto: Productos): String {
        inventarioDao.updateProduct(producto)
        return try {
            val idApi = if (producto.id > 0) producto.id else 1
            api.actualizarProducto(idApi, producto)
            "Producto actualizado con éxito"
        } catch (e: Exception) {
            "Actualizado localmente (sin conexión API)"
        }
    }

    suspend fun deleteProducto(producto: Productos): String {
        return try {
            val idApi = if (producto.id > 0) producto.id else 1
            api.eliminarProducto(idApi)
            inventarioDao.deleteProducto(producto)
            "Producto eliminado con éxito"
        } catch (e: Exception) {
            "Error al eliminar producto: ${e.localizedMessage}"
        }
    }

    suspend fun updateStock(sku: String, quantity: Int, isEntry: Boolean): Pair<String, Productos?> {
        val skuLimpio = sku.trim().uppercase()
        val product = inventarioDao.getProductBySku(skuLimpio) ?: return "Producto no encontrado" to null

        if (!isEntry && product.stock < quantity) {
            return "Stock insuficiente para la salida" to null
        }
        product.stock = if (isEntry) product.stock + quantity else product.stock - quantity

        inventarioDao.insertMovimiento(
            Movimiento(
                sku = product.sku,
                nombreProducto = product.nombre,
                cantidad = quantity,
                esEntrada = isEntry
            )
        )

        val msg = actualizarProducto(product)
        return msg to product
    }

    suspend fun insertInitialData() {
        if (inventarioDao.getProductBySku("SKU001") == null) {
            inventarioDao.insertProduct(Productos("SKU001", "Router Wi-Fi D-Link", 15, 5))
            inventarioDao.insertProduct(Productos("SKU002", "Cable UTP Cat 6 (m)", 120, 50))
            inventarioDao.insertProduct(Productos("SKU003", "Switch 8 puertos", 3, 5))
        }
    }
}