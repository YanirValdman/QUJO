package com.example.qujo.screens.apply

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qujo.data.Application
import com.example.qujo.data.Job

@Composable
fun ApplyScreen(
    job: Job,
    onBack: () -> Unit,
    onSubmit: (Application) -> Unit
) {
    var applicantName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "הגשת מועמדות",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "משרה: ${job.title}",
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = applicantName,
            onValueChange = {
                applicantName = it
                error = false
            },
            label = { Text("שם מלא") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = message,
            onValueChange = {
                message = it
                error = false
            },
            label = { Text("ספר קצת על עצמך ולמה אתה מתאים לעבודה") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )

        if (error) {
            Text(
                text = "יש למלא את כל השדות",
                color = Color.Red
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (
                    applicantName.isNotBlank() &&
                    message.isNotBlank()
                ) {
                    onSubmit(
                        Application(
                            job = job,
                            applicantName = applicantName,
                            message = message
                        )
                    )
                } else {
                    error = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF123F73)
            )
        ) {
            Text("שליחת מועמדות")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("חזרה")
        }
    }
}
