
package com.example.qujo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import com.example.qujo.screens.home.HomeScreen
import com.example.qujo.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    QujoApp()
                }
            }
        }
    }
}

@Composable
fun QujoApp() {
    var showSplash by remember {
        mutableStateOf(true)
    }

    if (showSplash) {
        SplashScreen {
            showSplash = false
        }
    } else {
        AppNavigation()
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(500)
        onFinished()
    }

    Image(
        painter = painterResource(R.drawable.qujo_logo),
        contentDescription = "QUJO logo",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Fit
    )
}
