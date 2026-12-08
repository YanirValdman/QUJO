package com.example.qujo.data

import java.util.UUID

data class Job(
    val id: String = UUID.randomUUID().toString(),
    val ownerId: String,
    val title: String,
    val location: String,
    val payment: String,
    val description: String
)
