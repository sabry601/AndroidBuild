package com.example.routersapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.routersapp.ui.AdminLoginScreen
import com.example.routersapp.ui.RoutersScreen
import com.example.routersapp.ui.components.AuroraBackdrop
import com.example.routersapp.ui.theme.AuroraCyan
import com.example.routersapp.ui.theme.RoutersAppTheme

class MainActivity : ComponentActivity() {

    private val viewModel: RoutersViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoutersAppTheme {
                when {
                    viewModel.isCheckingSession -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            AuroraBackdrop(modifier = Modifier.fillMaxSize())
                            CircularProgressIndicator(color = AuroraCyan)
                        }
                    }
                    !viewModel.isAuthenticated -> {
                        AdminLoginScreen(viewModel = viewModel)
                    }
                    else -> {
                        RoutersScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
