package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AlertResultDialog
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ControlPanelScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.viewmodel.FloodViewModel

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Dashboard : Screen("dashboard", "Monitoreo", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop)
    object Control : Screen("control", "Simular", Icons.Filled.Settings, Icons.Outlined.Settings)
    object Contacts : Screen("contacts", "Contactos", Icons.Filled.People, Icons.Outlined.People)
    object Logs : Screen("logs", "Bitácora", Icons.Filled.List, Icons.Outlined.List)
    object Report : Screen("report", "Informe", Icons.Filled.Description, Icons.Outlined.Description)
}

@Composable
fun MainNavGraph(
    viewModel: FloodViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    val stations by viewModel.allStations.collectAsStateWithLifecycle()
    val contacts by viewModel.allContacts.collectAsStateWithLifecycle()
    val alertLogs by viewModel.allAlertLogs.collectAsStateWithLifecycle()
    val activeDialog by viewModel.activeDialogMessage.collectAsStateWithLifecycle()

    val bottomTabs = listOf(
        Screen.Dashboard,
        Screen.Control,
        Screen.Contacts,
        Screen.Logs
    )

    // Variable para transferir la estación seleccionada al control panel
    var selectedStationIdForControl by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (currentRoute != Screen.Report.route) {
                    NavigationBar(
                        modifier = Modifier.navigationBarsPadding(),
                        containerColor = Color(0xFFF5F5F5),
                        contentColor = Color(0xFF0D47A1)
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF0D47A1),
                                    selectedTextColor = Color(0xFF0D47A1),
                                    indicatorColor = Color(0xFFBBDEFB),
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Gray
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        stations = stations,
                        isTwilioConfigured = viewModel.isTwilioConfigured,
                        onSendAlertClick = { stationName ->
                            viewModel.triggerManualAlert(stationName)
                        },
                        onEditLevelClick = { st ->
                            selectedStationIdForControl = st.id
                            navController.navigate(Screen.Control.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onTestSmsClick = {
                            viewModel.triggerTestSms("PRUEBA_SYSTEM")
                        },
                        onViewReportClick = {
                            navController.navigate(Screen.Report.route)
                        }
                    )
                }

                composable(Screen.Control.route) {
                    ControlPanelScreen(
                        stations = stations,
                        initialSelectedStationId = selectedStationIdForControl,
                        onUpdateStatus = { id, newStatus, level ->
                            viewModel.updateStationStatus(id, newStatus, level)
                        }
                    )
                }

                composable(Screen.Contacts.route) {
                    ContactsScreen(
                        contacts = contacts,
                        onAddContact = { name, phone ->
                            viewModel.addContact(name, phone)
                        },
                        onDeleteContact = { id ->
                            viewModel.deleteContact(id)
                        }
                    )
                }

                composable(Screen.Logs.route) {
                    LogsScreen(
                        logs = alertLogs,
                        onClearLogs = {
                            viewModel.clearLogs()
                        }
                    )
                }

                composable(Screen.Report.route) {
                    ReportScreen(
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        // Diálogo Emergente de Resultado de Alertas
        activeDialog?.let { result ->
            AlertResultDialog(
                result = result,
                onDismiss = { viewModel.dismissDialog() }
            )
        }
    }
}
