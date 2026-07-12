package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.update.UpdateState
import com.example.ui.components.UpdateDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CvViewModel
import com.example.viewmodel.UpdateViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val navController = rememberNavController()
        val cvViewModel: CvViewModel = viewModel()
        val updateViewModel: UpdateViewModel = viewModel()

        val updateState by updateViewModel.updateState.collectAsState()

        // Check for updates automatically on app startup
        LaunchedEffect(Unit) {
          updateViewModel.checkForAppUpdates()
        }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
          ) {
            composable("dashboard") {
              DashboardScreen(
                viewModel = cvViewModel,
                onEditCv = { cv ->
                  cvViewModel.selectCv(cv)
                  navController.navigate("editor")
                },
                onPreviewCv = { cv ->
                  cvViewModel.selectCv(cv)
                  navController.navigate("preview")
                }
              )
            }
            composable("editor") {
              EditorScreen(
                viewModel = cvViewModel,
                onBack = {
                  cvViewModel.clearCurrentCv()
                  navController.popBackStack()
                },
                onNavigateToPreview = {
                  navController.navigate("preview")
                }
              )
            }
            composable("preview") {
              PreviewScreen(
                viewModel = cvViewModel,
                onBack = {
                  navController.popBackStack()
                }
              )
            }
          }
        }

        // Global Update Alert Dialog overlay
        if (updateState is UpdateState.UpdateAvailable) {
          val info = (updateState as UpdateState.UpdateAvailable).updateInfo
          UpdateDialog(
            updateInfo = info,
            onDismiss = { updateViewModel.dismissUpdate() }
          )
        }
      }
    }
  }
}
