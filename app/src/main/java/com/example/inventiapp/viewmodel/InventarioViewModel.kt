package com.example.inventiapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventiapp.data.AppDatabase
import com.example.inventiapp.model.Productos
import com.example.inventiapp.repository.InventarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.inventiapp.model.Movimiento

class InventarioViewModel @JvmOverloads constructor(
    application: Application,
    private val inventarioRepository: InventarioRepository = InventarioRepository(
        AppDatabase.getDatabase(application).inventarioDao()
    )
) : AndroidViewModel(application) {

    private val _productos = MutableStateFlow<List<Productos>>(emptyList())
    val producto: StateFlow<List<Productos>> = _productos.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()
    private val _movimientos = MutableStateFlow<List<Movimiento>>(emptyList())
    val movimientos: StateFlow<List<Movimiento>> = _movimientos.asStateFlow()

    init {
        fetchProductos()

        viewModelScope.launch {
            inventarioRepository.producto.collect { list ->
                _productos.value = list
            }
        }

        viewModelScope.launch {
            inventarioRepository.movimientos.collect { list ->
                _movimientos.value = list
            }
        }
    }

    fun fetchProductos() {
        viewModelScope.launch {
            try {
                inventarioRepository.insertInitialData()
                inventarioRepository.syncProductosFromApi()
            } catch (e: Exception) {
                _formError.value = "Error al obtener datos: ${e.localizedMessage}"
            }
        }
    }

    fun crearProducto(sku: String, nombre: String, stock: String, minStock: String) {
        val stockInt = stock.toIntOrNull()
        val minStockInt = minStock.toIntOrNull()

        if (sku.isBlank() || nombre.isBlank()) {
            _formError.value = "El SKU y el nombre son obligatorios"
            return
        }
        if (stockInt == null || stockInt < 0 || minStockInt == null || minStockInt < 0) {
            _formError.value = "Stock y stock mínimo deben ser números válidos"
            return
        }

        viewModelScope.launch {
            val nuevo = Productos(
                sku = sku.trim(),
                nombre = nombre.trim(),
                stock = stockInt,
                minStock = minStockInt
            )
            _formError.value = inventarioRepository.crearProducto(nuevo)
        }
    }

    fun actualizarProducto(producto: Productos) {
        if (producto.nombre.isBlank() || producto.stock < 0 || producto.minStock < 0) {
            _formError.value = "Datos inválidos para actualizar el producto"
            return
        }

        viewModelScope.launch {
            _formError.value = inventarioRepository.actualizarProducto(producto)
        }
    }


    fun deleteProduct(producto: Productos) {
        viewModelScope.launch {
            _formError.value = inventarioRepository.deleteProducto(producto)
        }
    }

    fun registrarMovimiento(sku: String, quantity: String, isEntry: Boolean) {
        val qty = quantity.toIntOrNull()
        if (sku.isBlank()) {
            _formError.value = "El SKU no puede estar vacío"
            return
        }
        if (qty == null || qty <= 0) {
            _formError.value = "La cantidad debe ser un número válido mayor a 0"
            return
        }

        viewModelScope.launch {
            val (resultMessage, _) = inventarioRepository.updateStock(sku, qty, isEntry)
            _formError.value = resultMessage
        }
    }

    fun clearError() {
        _formError.value = null
    }
}