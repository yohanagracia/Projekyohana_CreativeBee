
package com.example.projekmobileyohana

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object SupabaseClient {

    private const val BASE_URL =
        "https://figzhbpcxdjwydgubjgg.supabase.co/"

    private const val API_KEY =
        "sb_publishable_3ovSMflBO6mdTP3s3LDJOg_HjWGhhOh"

    private val client = OkHttpClient.Builder()

        // Waktu untuk menghubungkan ke Supabase
        .connectTimeout(60, TimeUnit.SECONDS)

        // Waktu untuk mengirim foto
        .writeTimeout(120, TimeUnit.SECONDS)

        // Waktu menunggu respons Supabase
        .readTimeout(120, TimeUnit.SECONDS)

        // Batas total waktu satu request
        .callTimeout(180, TimeUnit.SECONDS)

        .addInterceptor { chain ->
            val originalRequest = chain.request()

            val requestBuilder = originalRequest.newBuilder()
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer $API_KEY")

            if (originalRequest.header("Content-Type") == null && originalRequest.body?.contentType() == null) {
                requestBuilder.header("Content-Type", "application/json")
            }

            if (originalRequest.url.encodedPath.startsWith("/rest/")) {
                requestBuilder.header("Prefer", "return=minimal")
            }

            chain.proceed(requestBuilder.build())
        }

        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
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
