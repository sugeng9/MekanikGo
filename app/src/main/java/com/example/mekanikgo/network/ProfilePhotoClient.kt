package com.example.mekanikgo.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ProfilePhotoClient {

    private const val BASE_URL =
        "https://mekanikgo-qris-api.sulestari162006.workers.dev/"

    val api: ProfilePhotoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProfilePhotoApi::class.java)
    }
}
