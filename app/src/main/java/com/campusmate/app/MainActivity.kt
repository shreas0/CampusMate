package com.campusmate.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campusmate.app.ui.screens.AssignmentScreen
import com.campusmate.app.ui.screens.AttendanceScreen
import com.campusmate.app.ui.screens.DashboardScreen
import com.campusmate.app.ui.screens.NotesScreen
import com.campusmate.app.ui.screens.TimetableScreen
import com.campusmate.app.ui.theme.CampusMateTheme

/**
 * Screen enumeration defining all 5 modules of CampusMate.
 */
enum class Screen(val title: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Home),
    Timetable("Timetable", Icons.Default.CalendarMonth),
    Assignments("Assignments", Icons.Default.Assignment),
    Notes("Notes", Icons.Default.EditNote),
    Attendance("Attendance", Icons.Default.HowToReg)
}

/**
 * MainActivity is the single entry point of CampusMate.
 * It manages the bottom navigation bar and displays the active screen.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Modern edge-to-edge Android window styling
        enableEdgeToEdge()
        
        setContent {
            CampusMateTheme {
                MainAppContainer()
            }
        }
    }
}

@Composable
fun MainAppContainer() {
    val context = LocalContext.current
    
    // Obtain the ViewModel instance tied to the application context
    val viewModel = remember {
        CampusMateViewModel(context.applicationContext as Application)
    }

    // Keep track of the currently selected screen
    // rememberSaveable ensures the screen position is preserved across screen rotations!
    var currentScreen by rememberSaveable { mutableStateOf(Screen.Home) }

    // If user is not on Home and presses Android's back button, go to Home first!
    if (currentScreen != Screen.Home) {
        BackHandler {
            currentScreen = Screen.Home
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Modern Material 3 Bottom Navigation Bar
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Screen.values().forEach { screen ->
                    val isSelected = currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = screen },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Display the active screen based on selected bottom tab
            when (currentScreen) {
                Screen.Home -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { targetScreen -> currentScreen = targetScreen }
                )
                Screen.Timetable -> TimetableScreen(viewModel = viewModel)
                Screen.Assignments -> AssignmentScreen(viewModel = viewModel)
                Screen.Notes -> NotesScreen(viewModel = viewModel)
                Screen.Attendance -> AttendanceScreen(viewModel = viewModel)
            }
        }
    }
}
