package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  
  private val mainViewModel: MainViewModel by viewModels()

  private val requestPermissionLauncher = registerForActivityResult(
    androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
  ) {}

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Request vital emergency, alert and reminder permissions dynamically at startup
    val permissions = arrayOf(
      android.Manifest.permission.CALL_PHONE,
      android.Manifest.permission.SEND_SMS,
      android.Manifest.permission.POST_NOTIFICATIONS
    )
    requestPermissionLauncher.launch(permissions)

    setContent {
      MyApplicationTheme {
        var currentScreen by remember { mutableStateOf("dashboard") }

        // Intercept back button to return to dashboard
        if (currentScreen != "dashboard") {
          BackHandler {
            currentScreen = "dashboard"
          }
        }

        // Define Bottom Navigation Tabs
        val navTabs = listOf(
          NavItem("dashboard", "Home", Icons.Default.Home, "nav_home"),
          NavItem("medicines", "Meds", Icons.Default.MedicalServices, "nav_meds"),
          NavItem("hydration", "Fluids", Icons.Default.LocalDrink, "nav_fluids"),
          NavItem("appointments", "Doctor", Icons.Default.DateRange, "nav_doctor"),
          NavItem("assistant", "AI Guide", Icons.Default.AutoAwesome, "nav_ai")
        )

        val showBottomBar = currentScreen in listOf("dashboard", "medicines", "hydration", "appointments", "assistant")

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            if (showBottomBar) {
              Column {
                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                NavigationBar(
                  containerColor = Color.White,
                  tonalElevation = 0.dp
                ) {
                  navTabs.forEach { tab ->
                    NavigationBarItem(
                      selected = currentScreen == tab.route,
                      onClick = { currentScreen = tab.route },
                      icon = { Icon(tab.icon, contentDescription = tab.label) },
                      label = { Text(tab.label) },
                      colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFEFF6FF),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                      ),
                      modifier = Modifier.testTag(tab.testTag)
                    )
                  }
                }
              }
            }
          }
        ) { innerPadding ->
          Crossfade(
            targetState = currentScreen,
            modifier = Modifier
              .fillMaxSize()
              .padding(if (showBottomBar) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp)),
            label = "ScreenTransition"
          ) { screen ->
            when (screen) {
              "dashboard" -> DashboardScreen(
                viewModel = mainViewModel,
                onNavigateToMedicines = { currentScreen = "medicines" },
                onNavigateToHydration = { currentScreen = "hydration" },
                onNavigateToAppointments = { currentScreen = "appointments" },
                onNavigateToFood = { currentScreen = "food" },
                onNavigateToSOS = { currentScreen = "sos" },
                onNavigateToProfile = { currentScreen = "profile" }
              )
              "medicines" -> MedicineScreen(viewModel = mainViewModel)
              "hydration" -> HydrationScreen(viewModel = mainViewModel)
              "appointments" -> AppointmentScreen(viewModel = mainViewModel)
              "assistant" -> AssistantScreen(viewModel = mainViewModel)
              "food" -> FoodRegimenScreen(
                viewModel = mainViewModel,
                onBack = { currentScreen = "dashboard" }
              )
              "sos" -> EmergencySosScreen(
                viewModel = mainViewModel,
                onBack = { currentScreen = "dashboard" }
              )
              "profile" -> ProfileAuthScreen(
                viewModel = mainViewModel,
                onBack = { currentScreen = "dashboard" }
              )
            }
          }
        }
      }
    }
  }
}

data class NavItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val testTag: String
)

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Welcome to HealthBuddy, $name!", modifier = modifier)
}
