package com.example.inventiapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.inventiapp.model.Productos
import com.example.inventiapp.model.ROLES
import com.example.inventiapp.navigation.Screen
import com.example.inventiapp.viewmodel.AuthViewModel
import com.example.inventiapp.viewmodel.InventarioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    inventarioViewModel: InventarioViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val productList by inventarioViewModel.producto.collectAsState()
    val currentRole by authViewModel.currentRole.collectAsState()
    val statusMessage by inventarioViewModel.formError.collectAsState()

    val puedeEditar = currentRole == ROLES.BODEGA || currentRole == ROLES.ADMINISTRADOR

    var showDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Productos?>(null) }
    var skuInput by remember { mutableStateOf("") }
    var nombreInput by remember { mutableStateOf("") }
    var stockInput by remember { mutableStateOf("") }
    var minStockInput by remember { mutableStateOf("") }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(3000)
            inventarioViewModel.clearError()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menú Inventario (${currentRole?.name})",
                    modifier = Modifier.padding(16.dp)
                )

                if (puedeEditar) {
                    NavigationDrawerItem(
                        label = { Text(text = "Registrar Movimiento") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Movements.route)
                        }
                    )
                }

                if (currentRole == ROLES.ADMINISTRADOR) {
                    NavigationDrawerItem(
                        label = { Text(text = "Configuración") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                NavigationDrawerItem(
                    label = { Text(text = "Cerrar Sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        authViewModel.logout {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Stock Actual") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            floatingActionButton = {
                if (puedeEditar) {
                    FloatingActionButton(
                        onClick = {
                            editingProduct = null
                            skuInput = ""
                            nombreInput = ""
                            stockInput = ""
                            minStockInput = ""
                            showDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                statusMessage?.let { msg ->
                    val isOk = msg.contains("éxito") || msg.contains("localmente")
                    Text(
                        text = msg,
                        color = if (isOk) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(productList, key = { it.sku }) { product ->
                        val isLowStock = product.stock <= product.minStock
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLowStock) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.nombre,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "SKU: ${product.sku}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Stock: ${product.stock} (Mín: ${product.minStock})",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }


                                if (puedeEditar) {
                                    IconButton(
                                        onClick = {
                                            editingProduct = product
                                            skuInput = product.sku
                                            nombreInput = product.nombre
                                            stockInput = product.stock.toString()
                                            minStockInput = product.minStock.toString()
                                            showDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                                    }

                                    IconButton(
                                        onClick = { inventarioViewModel.deleteProduct(product) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(if (editingProduct == null) "Nuevo Producto" else "Editar Producto")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = skuInput,
                        onValueChange = { skuInput = it },
                        label = { Text("SKU") },
                        enabled = editingProduct == null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nombreInput,
                        onValueChange = { nombreInput = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stockInput,
                        onValueChange = { stockInput = it },
                        label = { Text("Stock actual") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minStockInput,
                        onValueChange = { minStockInput = it },
                        label = { Text("Stock mínimo") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editingProduct == null) {
                            inventarioViewModel.crearProducto(
                                skuInput,
                                nombreInput,
                                stockInput,
                                minStockInput
                            )
                        } else {
                            val stockInt = stockInput.toIntOrNull() ?: editingProduct!!.stock
                            val minInt = minStockInput.toIntOrNull() ?: editingProduct!!.minStock
                            inventarioViewModel.actualizarProducto(
                                editingProduct!!.copy(
                                    nombre = nombreInput.trim(),
                                    stock = stockInt,
                                    minStock = minInt
                                )
                            )
                        }
                        showDialog = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}