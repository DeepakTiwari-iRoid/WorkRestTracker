package com.deepakRtiwari.workresttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.deepakRtiwari.workresttracker.ui.InputScreen
import com.deepakRtiwari.workresttracker.ui.TimeTrackerViewModel
import com.deepakRtiwari.workresttracker.ui.TimeTrackerViewModelFactory
import com.deepakRtiwari.workresttracker.ui.TrackerScreen
import com.deepakRtiwari.workresttracker.ui.theme.WorkRestTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkRestTrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val application =
        (androidx.compose.ui.platform.LocalContext.current.applicationContext as WorkRestTrackerApp)
    val viewModel: TimeTrackerViewModel = viewModel(
        factory = TimeTrackerViewModelFactory(application)
    )
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "input",
        modifier = modifier
    ) {
        composable("input") {
            InputScreen(
                uiState = uiState,
                onStartTimeChanged = viewModel::setStartTime,
                onTargetTimeChanged = viewModel::setTargetTime,
                onBreakAdded = viewModel::addBreak,
                onBreakRemoved = viewModel::removeBreak,
                onNavigateToTracker = { navController.navigate("tracker") }
            )
        }
        composable("tracker") {
            TrackerScreen(
                uiState = uiState,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}