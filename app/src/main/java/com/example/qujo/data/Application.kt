package com.example.qujo.data

data class Application(
    val job: Job,
    val applicantName: String,
    val message: String,
    var status: String = "ממתינה"
)