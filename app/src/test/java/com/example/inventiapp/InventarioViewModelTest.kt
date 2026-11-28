package com.example.inventiapp


import android.app.Application
import com.example.inventiapp.model.Productos
import com.example.inventiapp.repository.InventarioRepository
import com.example.inventiapp.viewmodel.InventarioViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModelTest : StringSpec({

    val testDispatcher = UnconfinedTestDispatcher()
    val app = mockk<Application>(relaxed = true)
    val repo = mockk<InventarioRepository>(relaxed = true)
    val productosFlow = MutableStateFlow<List<Productos>>(emptyList())

    beforeTest {
        Dispatchers.setMain(testDispatcher)
        every { repo.producto } returns productosFlow
        every { repo.movimientos } returns MutableStateFlow(emptyList())
    }

    afterTest { Dispatchers.resetMain() }

    "producto StateFlow debe contener los productos del repositorio" {
        val lista = listOf(Productos("SKU001", "Router", 15, 5))
        productosFlow.value = lista
        val viewModel = InventarioViewModel(app, repo)

        viewModel.producto.value shouldContainExactly lista
    }

    "crearProducto debe validar campos vacíos y crear cuando son válidos" {
        coEvery { repo.crearProducto(any()) } returns "Producto creado con éxito (ID API: 10)"
        val viewModel = InventarioViewModel(app, repo)

        viewModel.crearProducto("", "", "10", "2")
        viewModel.formError.value shouldBe "El SKU y el nombre son obligatorios"

        viewModel.crearProducto("SKU10", "Teclado", "10", "2")
        viewModel.formError.value shouldBe "Producto creado con éxito (ID API: 10)"
    }

    "registrarMovimiento debe validar cantidad y actualizar stock" {
        val prod = Productos("SKU001", "Router", 20, 5)
        coEvery { repo.updateStock("SKU001", 5, true) } returns ("Producto actualizado con éxito" to prod)
        val viewModel = InventarioViewModel(app, repo)

        viewModel.registrarMovimiento("SKU001", "0", true)
        viewModel.formError.value shouldBe "La cantidad debe ser un número válido mayor a 0"

        viewModel.registrarMovimiento("SKU001", "5", true)
        viewModel.formError.value shouldBe "Producto actualizado con éxito"
    }
})