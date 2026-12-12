package com.example.mekanikgo.data.remote.dto

data class BaseResponse<T>(
    val status: Boolean = true,
    val message: String? = null,
    val data: T? = null
)
