package com.example.inventiapp.remote

import com.example.inventiapp.model.ProductResponse
import com.example.inventiapp.model.Productos
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
interface ApiService {

    @GET("products")
    suspend fun getProductos(): ProductResponse


    @POST("products/add")
    suspend fun crearProducto(@Body producto: Productos): Productos


    @PUT("products/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: Int,
        @Body producto: Productos
    ): Productos


    @DELETE("products/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Productos


    @GET("products/category/laptops")
    suspend fun getProductos(
        @Query("limit") limit: Int = 5
    ): ProductResponse
}