
package com.example.qujo.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qujo.components.JobCard
import com.example.qujo.data.Job
import com.example.qujo.screens.jobdetails.JobDetailsScreen

@Composable
fun HomeScreen(
    jobs: List<Job>,
    onDeleteJob: (Job) -> Unit,
    onApplyJob: (Job) -> Unit
) {
    var selectedJob by remember {
        mutableStateOf<Job?>(null)
    }

    if (selectedJob == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "QUJO",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF123F73),
                modifier = Modifier.padding(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "עבודות מזדמנות לבני נוער",
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(jobs) { job ->
                    JobCard(job) {
                        selectedJob = job
                    }
                }
            }
        }
    } else {
        JobDetailsScreen(
            job = selectedJob!!,
            onBack = {
                selectedJob = null
            },
            onDelete = {
                onDeleteJob(selectedJob!!)
                selectedJob = null
            },
            onApply = {
                onApplyJob(selectedJob!!)
            }
        )
    }
}
