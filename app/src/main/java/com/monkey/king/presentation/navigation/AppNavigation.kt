package com.monkey.king.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.monkey.king.presentation.screens.appselector.AppSelectorScreen
import com.monkey.king.presentation.screens.appselector.AppSelectorViewModel
import com.monkey.king.presentation.screens.reports.ReportDetailScreen
import com.monkey.king.presentation.screens.reports.ReportsListScreen
import com.monkey.king.presentation.screens.settings.SettingsScreen
import com.monkey.king.presentation.screens.test.TestConfigScreen
import com.monkey.king.presentation.screens.test.TestConfigViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Test : Screen("test", "测试", Icons.Filled.PlayArrow)
    object Reports : Screen("reports", "报告", Icons.Filled.Assessment)
    object Settings : Screen("settings", "设置", Icons.Filled.Settings)
    object AppSelector : Screen("app_selector", "选择应用")
    object ReportDetail : Screen("report_detail/{reportId}", "报告详情") {
        fun createRoute(reportId: Long) = "report_detail/$reportId"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Test,
        Screen.Reports,
        Screen.Settings
    )

    // 判断是否显示底部导航
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            Screen.Test.route -> "monkey测试"
                            Screen.Reports.route -> "测试报告"
                            Screen.Settings.route -> "设置"
                            Screen.AppSelector.route -> "选择应用"
                            Screen.ReportDetail.route -> "报告详情"
                            else -> "monkey测试"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let { icon ->
                                    Icon(icon, contentDescription = screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Test.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Test.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Test.route) {
                val viewModel: TestConfigViewModel = hiltViewModel()
                TestConfigScreen(
                    viewModel = viewModel,
                    onNavigateToAppSelector = {
                        navController.navigate(Screen.AppSelector.route)
                    }
                )
            }

            composable(Screen.Reports.route) {
                ReportsListScreen(
                    onReportClick = { reportId ->
                        navController.navigate(Screen.ReportDetail.createRoute(reportId))
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen()
            }

            composable(Screen.AppSelector.route) {
                val testViewModel: TestConfigViewModel = hiltViewModel(
                    remember { navController.getBackStackEntry(Screen.Test.route) }
                )
                val appSelectorViewModel: AppSelectorViewModel = hiltViewModel()

                AppSelectorScreen(
                    viewModel = appSelectorViewModel,
                    onAppSelected = { app ->
                        testViewModel.updateSelectedApp(app)
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.ReportDetail.route,
                arguments = listOf(navArgument("reportId") { type = NavType.LongType })
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getLong("reportId") ?: 0L
                ReportDetailScreen(reportId = reportId)
            }
        }
    }
}
