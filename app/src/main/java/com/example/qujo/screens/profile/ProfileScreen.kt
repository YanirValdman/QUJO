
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
import com.example.qujo.data.FirestoreRepository
import com.example.qujo.data.UserProfile

@Composable
fun ProfileScreen(
    applications: List<Application>,
    userId: String,
    repository: FirestoreRepository
) {
    var fullName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var messageColor by remember { mutableStateOf(Color.Gray) }
    var isSaving by remember { mutableStateOf(false) }

    // טעינת הפרופיל מ-Firestore בפתיחת המסך
    LaunchedEffect(userId) {
        repository.getProfile(
            userId = userId,
            onProfileLoaded = { profile ->
                if (profile != null) {
                    fullName = profile.fullName
                    age = profile.age
                    city = profile.city
                    description = profile.description
                }
            },
            onError = { error ->
                message = error
                messageColor = Color.Red
            }
        )
    }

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
                message = ""
            },
            label = { Text("שם מלא") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = age,
            onValueChange = {
                age = it
                message = ""
            },
            label = { Text("גיל") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = city,
            onValueChange = {
                city = it
                message = ""
            },
            label = { Text("עיר מגורים") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                message = ""
            },
            label = { Text("קצת עליי") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (
                    fullName.isBlank() ||
                    age.isBlank() ||
                    city.isBlank() ||
                    description.isBlank()
                ) {
                    message = "יש להשלים את כל הפרטים"
                    messageColor = Color.Red
                } else {
                    isSaving = true
                    message = ""

                    val profile = UserProfile(
                        fullName = fullName,
                        age = age,
                        city = city,
                        description = description
                    )

                    repository.saveProfile(
                        userId = userId,
                        profile = profile
                    ) { success, error ->
                        isSaving = false

                        if (success) {
                            message = "הפרופיל נשמר בהצלחה!"
                            messageColor = Color(0xFF2E7D32)
                        } else {
                            message = error ?: "שגיאה בשמירת הפרופיל"
                            messageColor = Color.Red
                        }
                    }
                }
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF123F73)
            )
        ) {
            Text(if (isSaving) "שומר..." else "שמירת פרופיל")
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = messageColor,
                modifier = Modifier.padding(top = 12.dp)
            )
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

                        Text("ההודעה ששלחת:")

                        Text(application.message)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "סטטוס: ${application.status}",
                            color = when (application.status) {
                                "התקבלה" -> Color(0xFF2E7D32)
                                "נדחתה" -> Color.Red
                                else -> Color(0xFFE69500)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
