package com.example.mekanikgo.data.remote.dto

data class ErrorResponse(
    val status: Boolean = false,
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)
