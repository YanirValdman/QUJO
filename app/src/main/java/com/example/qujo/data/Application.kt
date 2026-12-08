
package com.example.qujo.data

import java.util.UUID

data class Application(
    val id: String = UUID.randomUUID().toString(),
    val job: Job,
    val applicantId: String = "",
    val applicantName: String,
    val message: String,
    var status: String = "ממתינה"
)
