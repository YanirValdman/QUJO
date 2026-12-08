package com.example.qujo.screens.mode

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModeSelectionScreen(
    onWorkerSelected: () -> Unit,
    onEmployerSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "איך תרצה להשתמש ב-QUJO?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("אפשר להחליף מצב בכל שלב.")

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onWorkerSelected,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF123F73)
            )
        ) {
            Text("מצב עובד")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onEmployerSelected,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("מצב מעסיק")
        }
    }
}
