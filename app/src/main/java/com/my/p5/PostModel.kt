package com.my.p5

data class PostModel(
    val id: Int,
    val username: String,
    val caption: String,
    val imageUri: String? = null,
    val imageRes: Int? = null
)
