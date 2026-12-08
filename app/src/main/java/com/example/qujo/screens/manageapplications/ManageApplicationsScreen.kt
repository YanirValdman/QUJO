
package com.example.qujo.screens.manageapplications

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
import com.example.qujo.data.Application

@Composable
fun ManageApplicationsScreen(
    applications: List<Application>,
    onUpdateStatus: (Application, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "ניהול מועמדויות",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123F73)
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (applications.isEmpty()) {
            Text("עדיין לא התקבלו מועמדויות.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(applications) { application ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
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

                            Text("מועמד: ${application.applicantName}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("הודעת המועמד:")

                            Text(application.message)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "סטטוס: ${application.status}",
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onUpdateStatus(
                                            application,
                                            "התקבלה"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2E7D32)
                                    )
                                ) {
                                    Text("אישור")
                                }

                                Button(
                                    onClick = {
                                        onUpdateStatus(
                                            application,
                                            "נדחתה"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFB3261E)
                                    )
                                ) {
                                    Text("דחייה")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
