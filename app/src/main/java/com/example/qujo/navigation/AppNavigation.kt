
package com.example.qujo.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.example.qujo.data.Job
import com.example.qujo.data.Application
import com.example.qujo.data.FirestoreRepository
import com.example.qujo.screens.home.HomeScreen
import com.example.qujo.screens.profile.ProfileScreen
import com.example.qujo.screens.createjob.CreateJobScreen
import com.example.qujo.screens.apply.ApplyScreen
import com.example.qujo.screens.mode.ModeSelectionScreen
import com.example.qujo.screens.manageapplications.ManageApplicationsScreen
import com.example.qujo.screens.myjobs.MyJobsScreen
import com.example.qujo.screens.login.LoginScreen
import com.example.qujo.screens.register.RegisterScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }
    val repository = remember { FirestoreRepository() }

    var isLoggedIn by remember {
        mutableStateOf(auth.currentUser != null)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener {
            isLoggedIn = it.currentUser != null
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val jobs = remember {
        mutableStateListOf<Job>()
    }

    val applications = remember {
        mutableStateListOf<Application>()
    }

    val employerApplications = remember {
        mutableStateListOf<Application>()
    }

    var applicationsError by remember {
        mutableStateOf<String?>(null)
    }

    var selectedJob by remember {
        mutableStateOf<Job?>(null)
    }

    var isEmployer by remember {
        mutableStateOf(false)
    }

    var jobsError by remember {
        mutableStateOf<String?>(null)
    }

    // טעינת העבודות
    DisposableEffect(isLoggedIn) {
        var registration: ListenerRegistration? = null

        if (isLoggedIn) {
            registration = repository.listenToJobs(
                onJobsChanged = { updatedJobs ->
                    jobs.clear()
                    jobs.addAll(updatedJobs)
                    jobsError = null
                },
                onError = { error ->
                    jobsError = error
                }
            )
        } else {
            jobs.clear()
        }

        onDispose {
            registration?.remove()
        }
    }

    // טעינת המועמדויות של המעסיק
    DisposableEffect(isLoggedIn, auth.currentUser?.uid) {
        var registration: ListenerRegistration? = null

        val userId = auth.currentUser?.uid

        if (isLoggedIn && userId != null) {
            registration = repository.listenToApplications(
                ownerId = userId,
                onApplicationsChanged = { updatedApplications ->
                    employerApplications.clear()
                    employerApplications.addAll(updatedApplications)
                    applicationsError = null
                },
                onError = { error ->
                    applicationsError = error
                }
            )
        } else {
            employerApplications.clear()
        }

        onDispose {
            registration?.remove()
        }
    }

    // טעינת המועמדויות של העובד
    DisposableEffect(isLoggedIn, auth.currentUser?.uid) {
        var registration: ListenerRegistration? = null

        val userId = auth.currentUser?.uid

        if (isLoggedIn && userId != null) {
            registration = repository.listenToMyApplications(
                applicantId = userId,
                onApplicationsChanged = { updatedApplications ->
                    applications.clear()
                    applications.addAll(updatedApplications)
                    applicationsError = null
                },
                onError = { error ->
                    applicationsError = error
                }
            )
        } else {
            applications.clear()
        }

        onDispose {
            registration?.remove()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(isLoggedIn) {
        val destination = if (isLoggedIn) "mode" else "login"

        navController.navigate(destination) {
            popUpTo(0) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        topBar = {
            if (
                isLoggedIn &&
                currentRoute != "mode" &&
                currentRoute != "login" &&
                currentRoute != "register"
            ) {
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
                        text = if (isEmployer) "מצב מעסיק" else "מצב עובד"
                    )
                }
            }
        },
        bottomBar = {
            if (
                isLoggedIn &&
                currentRoute != "mode" &&
                currentRoute != "apply"
            ) {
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
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("mode") {
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("mode") {
                            popUpTo("register") {
                                inclusive = true
                            }
                        }
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable("mode") {
                ModeSelectionScreen(
                    onWorkerSelected = {
                        isEmployer = false
                        navController.navigate("home") {
                            popUpTo("mode")
                            launchSingleTop = true
                        }
                    },
                    onEmployerSelected = {
                        isEmployer = true
                        navController.navigate("createjob") {
                            popUpTo("mode")
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    jobs = jobs,
                    onDeleteJob = { job ->
                        if (job.ownerId == auth.currentUser?.uid) {
                            repository.deleteJob(job.id) { success, error ->
                                if (!success) {
                                    jobsError = error
                                }
                            }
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
                        val userId = auth.currentUser?.uid

                        if (userId != null) {
                            repository.addJob(
                                newJob.copy(ownerId = userId)
                            ) { success, error ->

                                if (success) {
                                    navController.navigate("myjobs") {
                                        launchSingleTop = true
                                    }
                                } else {
                                    jobsError = error
                                }
                            }
                        }
                    }
                )
            }

            composable("profile") {
                val userId = auth.currentUser?.uid

                if (userId != null) {
                    ProfileScreen(
                        applications = applications,
                        userId = userId,
                        repository = repository
                    )
                }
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
                            val userId = auth.currentUser?.uid

                            if (userId != null) {
                                repository.addApplication(
                                    application.copy(applicantId = userId)
                                ) { success, error ->

                                    if (success) {
                                        navController.navigate("home") {
                                            launchSingleTop = true
                                        }
                                    } else {
                                        jobsError = error
                                    }
                                }
                            }
                        }
                    )
                }
            }

            composable("manageapplications") {
                ManageApplicationsScreen(
                    applications = employerApplications,
                    onUpdateStatus = { application, newStatus ->
                        repository.updateApplicationStatus(
                            applicationId = application.id,
                            newStatus = newStatus
                        ) { success, error ->

                            if (!success) {
                                applicationsError = error
                            }
                        }
                    }
                )
            }

            composable("myjobs") {
                val userId = auth.currentUser?.uid

                MyJobsScreen(
                    jobs = jobs.filter {
                        it.ownerId == userId
                    },
                    onDeleteJob = { job ->
                        if (job.ownerId == userId) {
                            repository.deleteJob(job.id) { success, error ->
                                if (!success) {
                                    jobsError = error
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
