package com.example.qujo.screens.myjobs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qujo.data.Job

@Composable
fun MyJobsScreen(
    jobs: List<Job>,
    onDeleteJob: (Job) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "העבודות שלי",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (jobs.isEmpty()) {
            Text("עדיין לא פרסמת עבודות.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(jobs) { job ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = job.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("מיקום: ${job.location}")
                            Text("תשלום: ${job.payment}")

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(job.description)

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    onDeleteJob(job)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFB3261E)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("מחיקת עבודה")
                            }
                        }
                    }
                }
            }
        }
    }
}
