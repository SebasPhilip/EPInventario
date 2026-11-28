package com.example.inventiapp



import com.example.inventiapp.data.InventarioDao
import com.example.inventiapp.model.Productos
import com.example.inventiapp.remote.ApiService
import com.example.inventiapp.repository.InventarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf

class InventarioRepositoryTest : StringSpec({

    val dao = mockk<InventarioDao>(relaxed = true)
    val api = mockk<ApiService>(relaxed = true)
    coEvery { dao.getAllProducts() } returns flowOf(emptyList())
    coEvery { dao.getAllMovimientos() } returns flowOf(emptyList())
    val repository = InventarioRepository(dao, api)

    "crearProducto debe guardar en API y Room" {
        val nuevo = Productos("SKU99", "Monitor 24", 8, 2)
        coEvery { api.crearProducto(nuevo) } returns nuevo.copy(id = 50)

        repository.crearProducto(nuevo) shouldBe "Producto creado con éxito (ID API: 50)"
        coVerify { dao.insertProduct(nuevo.copy(id = 50)) }
    }

    "updateStock debe sumar stock en entrada y rechazar salida sin stock" {
        val prod = Productos("SKU001", "Router", 10, 5, id = 1)
        coEvery { dao.getProductBySku("SKU001") } returns prod
        coEvery { api.actualizarProducto(any(), any()) } returns prod

        val (msgOk, actualizado) = repository.updateStock("SKU001", 5, isEntry = true)
        msgOk shouldBe "Producto actualizado con éxito"
        actualizado?.stock shouldBe 15

        val (msgErr, _) = repository.updateStock("SKU001", 50, isEntry = false)
        msgErr shouldBe "Stock insuficiente para la salida"
    }

    "deleteProducto debe eliminar en API y Room" {
        val prod = Productos("SKU001", "Router", 15, 5, id = 1)
        repository.deleteProducto(prod) shouldBe "Producto eliminado con éxito"
        coVerify { dao.deleteProducto(prod) }
    }
})