
package com.example.qujo.screens.profile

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
import com.example.qujo.data.Application

@Composable
fun ProfileScreen(applications: List<Application>) {

    var fullName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "הפרופיל האישי שלי",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                saved = false
            },
            label = { Text("שם מלא") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = age,
            onValueChange = {
                age = it
                saved = false
            },
            label = { Text("גיל") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = city,
            onValueChange = {
                city = it
                saved = false
            },
            label = { Text("עיר מגורים") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                saved = false
            },
            label = { Text("קצת עליי") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                saved = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF123F73)
            )
        ) {
            Text("שמירת פרופיל")
        }

        if (saved) {
            if (
                fullName.isBlank() ||
                age.isBlank() ||
                city.isBlank() ||
                description.isBlank()
            ) {
                Text(
                    text = "יש להשלים את כל הפרטים",
                    color = Color.Red,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                Text(
                    text = "הפרופיל נשמר בהצלחה!",
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "המועמדויות שלי",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (applications.isEmpty()) {
            Text("עדיין לא הגשת מועמדות לאף עבודה.")
        } else {
            applications.forEach { application ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = application.job.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "מיקום: ${application.job.location}"
                        )

                        Text(
                            text = "תשלום: ${application.job.payment}"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "ההודעה ששלחת:"
                        )

                        Text(text = application.message)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "סטטוס: ממתינה",
                            color = Color(0xFFE69500),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
