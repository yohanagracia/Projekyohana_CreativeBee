
package com.example.projekmobileyohana

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface SupabaseApiService {

    // 1. REGISTER (USERS)
    @POST("rest/v1/users")
    fun registerUser(
        @Body user: User
    ): Call<Void>

    // 2. CRUD PRODUCTS
    @GET("rest/v1/products?select=*&order=created_at.desc")
    fun getProducts(): Call<List<Product>>

    @POST("rest/v1/products")
    fun createProduct(
        @Body product: Product
    ): Call<Void>

    @PATCH("rest/v1/products")
    fun updateProduct(
        @Query("id") idFilter: String,
        @Body product: Product
    ): Call<Void>

    @DELETE("rest/v1/products")
    fun deleteProduct(
        @Query("id") idFilter: String
    ): Call<Void>

    // 3. CRUD WORKSHOPS
    @GET("rest/v1/workshops?select=*&order=created_at.desc")
    fun getWorkshops(): Call<List<Workshop>>

    @POST("rest/v1/workshops")
    fun createWorkshop(
        @Body workshop: Workshop
    ): Call<Void>

    @PATCH("rest/v1/workshops")
    fun updateWorkshop(
        @Query("id") idFilter: String,
        @Body workshop: Workshop
    ): Call<Void>

    @DELETE("rest/v1/workshops")
    fun deleteWorkshop(
        @Query("id") idFilter: String
    ): Call<Void>

    // 4. UPLOAD FOTO PRODUK
    @POST("storage/v1/object/product-image/{fileName}")
    fun uploadProductImage(
        @Path("fileName") fileName: String,
        @Body image: RequestBody,
        @Header("Content-Type") contentType: String = "image/jpeg",
        @Header("x-upsert") upsert: String = "false"
    ): Call<ResponseBody>
}
