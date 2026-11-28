package com.example.inventiapp

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.inventiapp.data.AppDatabase
import com.example.inventiapp.model.Productos
import com.example.inventiapp.repository.InventarioRepository
import com.example.inventiapp.ui.HomeScreen
import com.example.inventiapp.viewmodel.AuthViewModel
import com.example.inventiapp.viewmodel.InventarioViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.test.junit4.createComposeRule

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun productos_deben_aparecer_en_pantalla() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        runBlocking {
            db.inventarioDao().insertProduct(
                Productos("SKU001", "Router Wi-Fi D-Link", 15, 5)
            )
        }

        val repo = InventarioRepository(db.inventarioDao())
        val vm = InventarioViewModel(context, repo)
        val authVm = AuthViewModel()

        composeRule.setContent {
            HomeScreen(rememberNavController(), authVm, vm)
        }

        composeRule.onNodeWithText("Stock Actual").assertIsDisplayed()
        composeRule.onNodeWithText("Router Wi-Fi D-Link").assertIsDisplayed()
    }
}