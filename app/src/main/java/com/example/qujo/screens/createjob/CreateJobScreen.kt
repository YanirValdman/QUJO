
package com.example.qujo.screens.createjob

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qujo.data.Job

@Composable
fun CreateJobScreen(onJobCreated: (Job) -> Unit) {

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Text(
            text = "פרסום עבודה חדשה",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("שם העבודה") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("מיקום") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = payment,
            onValueChange = { payment = it },
            label = { Text("תשלום") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("תיאור העבודה") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (
                    title.isNotBlank() &&
                    location.isNotBlank() &&
                    payment.isNotBlank() &&
                    description.isNotBlank()
                ) {
                    val newJob = Job(
                        ownerId = "",
                        title = title,
                        location = location,
                        payment = payment,
                        description = description
                    )

                    onJobCreated(newJob)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF123F73)
            )
        ) {
            Text("פרסום עבודה")
        }
    }
}
