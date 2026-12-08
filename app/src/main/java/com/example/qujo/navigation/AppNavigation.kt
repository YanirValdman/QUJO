
package com.example.qujo.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.qujo.data.Job
import com.example.qujo.data.Application
import com.example.qujo.screens.home.HomeScreen
import com.example.qujo.screens.profile.ProfileScreen
import com.example.qujo.screens.createjob.CreateJobScreen
import com.example.qujo.screens.apply.ApplyScreen
import com.example.qujo.screens.mode.ModeSelectionScreen
import com.example.qujo.screens.manageapplications.ManageApplicationsScreen
import com.example.qujo.screens.myjobs.MyJobsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val currentUserId = remember {
        "local_user_1"
    }

    val jobs = remember {
        mutableStateListOf<Job>()
    }

    val applications = remember {
        mutableStateListOf<Application>()
    }

    var selectedJob by remember {
        mutableStateOf<Job?>(null)
    }

    var isEmployer by remember {
        mutableStateOf(false)
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        topBar = {
            if (currentRoute != "mode") {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            navController.navigate("mode") {
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.padding(top = 32.dp)
                    ) {
                        Text("החלפת מצב")
                    }

                    Text(
                        text = if (isEmployer) {
                            "מצב מעסיק"
                        } else {
                            "מצב עובד"
                        }
                    )
                }
            }
        },

        bottomBar = {
            if (currentRoute != "mode" && currentRoute != "apply") {
                NavigationBar {
                    if (!isEmployer) {
                        NavigationBarItem(
                            selected = currentRoute == "home",
                            onClick = {
                                navController.navigate("home") {
                                    launchSingleTop = true
                                }
                            },
                            icon = { Text("⌂") },
                            label = { Text("עבודות") }
                        )

                        NavigationBarItem(
                            selected = currentRoute == "profile",
                            onClick = {
                                navController.navigate("profile") {
                                    launchSingleTop = true
                                }
                            },
                            icon = { Text("●") },
                            label = { Text("פרופיל") }
                        )
                    } else {
                        NavigationBarItem(
                            selected = currentRoute == "createjob",
                            onClick = {
                                navController.navigate("createjob") {
                                    launchSingleTop = true
                                }
                            },
                            icon = { Text("+") },
                            label = { Text("פרסום עבודה") }
                        )

                        NavigationBarItem(
                            selected = currentRoute == "manageapplications",
                            onClick = {
                                navController.navigate("manageapplications") {
                                    launchSingleTop = true
                                }
                            },
                            icon = { Text("●") },
                            label = { Text("מועמדים") }
                        )

                        NavigationBarItem(
                            selected = currentRoute == "myjobs",
                            onClick = {
                                navController.navigate("myjobs") {
                                    launchSingleTop = true
                                }
                            },
                            icon = { Text("▣") },
                            label = { Text("העבודות שלי") }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "mode",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("mode") {
                ModeSelectionScreen(
                    onWorkerSelected = {
                        isEmployer = false

                        navController.navigate("home") {
                            popUpTo("mode") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    onEmployerSelected = {
                        isEmployer = true

                        navController.navigate("createjob") {
                            popUpTo("mode") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    jobs = jobs,
                    onDeleteJob = { job ->
                        if (job.ownerId == currentUserId) {
                            jobs.remove(job)
                        }
                    },
                    onApplyJob = { job ->
                        selectedJob = job
                        navController.navigate("apply")
                    }
                )
            }

            composable("createjob") {
                CreateJobScreen(
                    onJobCreated = { newJob ->
                        jobs.add(
                            newJob.copy(
                                ownerId = currentUserId
                            )
                        )

                        navController.navigate("manageapplications") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("profile") {
                ProfileScreen(
                    applications = applications
                )
            }

            composable("apply") {
                val job = selectedJob

                if (job != null) {
                    ApplyScreen(
                        job = job,
                        onBack = {
                            navController.popBackStack()
                        },
                        onSubmit = { application ->
                            applications.add(application)

                            navController.navigate("home") {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            composable("manageapplications") {
                ManageApplicationsScreen(
                    applications = applications.filter { application ->
                        application.job.ownerId == currentUserId
                    },
                    onUpdateStatus = { application, newStatus ->
                        val index = applications.indexOf(application)

                        if (index != -1) {
                            applications[index] = application.copy(
                                status = newStatus
                            )
                        }
                    }
                )
            }

            composable("myjobs") {
                MyJobsScreen(
                    jobs = jobs.filter { job ->
                        job.ownerId == currentUserId
                    },
                    onDeleteJob = { job ->
                        jobs.remove(job)
                    }
                )
            }
        }
    }
}
