
package com.example.projekmobileyohana

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val BASE_URL =
        "https://figzhbpcxdjwydgubjgg.supabase.co/"

    private const val API_KEY =
        "sb_publishable_3ovSMflBO6mdTP3s3LDJOg_HjWGhhOh"

    private val client = OkHttpClient.Builder()

        .addInterceptor { chain ->

            val request = chain.request().newBuilder()
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .build()

            chain.proceed(request)
        }

        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )

        .build()

    val apiService: SupabaseApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}
