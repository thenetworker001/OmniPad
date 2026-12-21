package com.omnipad.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.omnipad.data.database.DatabaseProvider
import com.omnipad.data.repository.LayoutRepository
import com.omnipad.data.repository.SettingsRepository
import com.omnipad.ui.screens.controller.ControllerScreen
import com.omnipad.ui.screens.editor.LayoutEditorScreen
import com.omnipad.ui.screens.home.HomeScreen
import com.omnipad.ui.screens.layouts.LayoutsScreen
import com.omnipad.ui.viewmodel.LayoutViewModel
import com.omnipad.ui.viewmodel.LayoutViewModelFactory
import com.omnipad.ui.viewmodel.ConnectionViewModel
import com.omnipad.ui.screens.connection.ConnectionScreen
import androidx.compose.runtime.collectAsState
import com.omnipad.data.model.BuiltInLayouts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import android.content.ContextWrapper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.Color
import com.omnipad.ui.theme.OmniSurface
import com.omnipad.ui.theme.OmniViolet
import com.omnipad.ui.theme.OmniVioletContainer
import com.omnipad.ui.theme.OmniTextPrimary
import com.omnipad.ui.theme.OmniTextSecondary
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.omnipad.R
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween

private object Routes {
    const val HOME = "home"
    const val LAYOUTS = "layouts"
    const val SETTINGS = "settings"
    const val CONTROLLER = "controller"
    const val EDITOR = "editor"
    const val CONNECTION = "connection"
    const val EDIT_EXISTING = "editor/{layoutId}"
}

@Composable
fun OmniPadApp() {

    val context = LocalContext.current

    // Initialize the database.
    val database = remember(context) {
        DatabaseProvider.getDatabase(context)
    }

    // Create the layout repository.
    val repository = remember(database) {
        LayoutRepository(database.controllerLayoutDao())
    }

    // Create the settings repository.
    val appContext = context.applicationContext

    val settingsRepository = remember(appContext) {
        SettingsRepository(appContext)
    }

    // Create the ViewModel factory.
    val factory = remember(repository, settingsRepository) {
        LayoutViewModelFactory(
            repository,
            settingsRepository
        )
    }

    // Obtain the shared ViewModel.
    val layoutViewModel: LayoutViewModel = viewModel(
        factory = factory
    )

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(layoutViewModel) {
        layoutViewModel.uiMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val connectionViewModel: ConnectionViewModel = viewModel()

    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    SideEffect {
        val activity = context.findActivity()

        activity?.requestedOrientation =
            if (
                currentRoute == Routes.EDITOR ||
                currentRoute == Routes.EDIT_EXISTING ||
                currentRoute == Routes.CONTROLLER
            ) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }

        activity?.window?.let { window ->

            val controller = WindowCompat.getInsetsController(
                window,
                window.decorView
            )

            if (
                currentRoute == Routes.CONTROLLER ||
                currentRoute == Routes.EDITOR ||
                currentRoute == Routes.EDIT_EXISTING
            ) {
                controller.hide(
                    WindowInsetsCompat.Type.systemBars()
                )

                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            } else {
                controller.show(
                    WindowInsetsCompat.Type.systemBars()
                )
            }
        }
    }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            if (
                currentRoute != Routes.EDITOR &&
                currentRoute != Routes.EDIT_EXISTING &&
                currentRoute != Routes.CONTROLLER
            ) {
                NavigationBar(
                    containerColor = OmniSurface,
                    contentColor = OmniTextPrimary,
                    tonalElevation = 0.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OmniViolet,
                        selectedTextColor = OmniViolet,
                        indicatorColor = OmniVioletContainer,
                        unselectedIconColor = OmniTextSecondary,
                        unselectedTextColor = OmniTextSecondary
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navigateToTopLevel(Routes.HOME)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = {
                            Text(
                                "Home",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = itemColors
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.CONNECTION,
                        onClick = {
                            navigateToTopLevel(Routes.CONNECTION)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Wifi,
                                contentDescription = "Connections"
                            )
                        },
                        label = {
                            Text(
                                "Connections",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = itemColors
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.LAYOUTS,
                        onClick = {
                            navigateToTopLevel(Routes.LAYOUTS)
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_gamepad),
                                contentDescription = "Layouts"
                            )
                        },
                        label = {
                            Text(
                                "Layouts",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = itemColors
                    )

                    // Settings Screen
//                    NavigationBarItem(
//                        selected = currentRoute == Routes.SETTINGS,
//                        onClick = {
//                            navigateToTopLevel(Routes.SETTINGS)
//                        },
//                        icon = {
//                            Icon(
//                                imageVector = Icons.Outlined.Settings,
//                                contentDescription = "Settings"
//                            )
//                        },
//                        label = {
//                            Text(
//                                "Settings",
//                                style = MaterialTheme.typography.labelSmall
//                            )
//                        },
//                        colors = itemColors
//                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            enterTransition = {
                fadeIn(animationSpec = tween(100))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(100))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(100))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(100))
            },
            modifier = if (
                currentRoute == Routes.EDITOR ||
                currentRoute == Routes.EDIT_EXISTING ||
                currentRoute == Routes.CONTROLLER
            ) {
                Modifier
            } else {
                Modifier.padding(innerPadding)
            }
        ) {

            composable(Routes.HOME) {
                HomeScreen(
                    layoutViewModel = layoutViewModel,
                    connectionViewModel = connectionViewModel,
                    onStartController = {
                        navController.navigate(Routes.CONTROLLER)
                    },
                    onChangeLayout = {
                        navController.navigate(Routes.LAYOUTS)
                    },
                    onManageConnection = {
                        navController.navigate(Routes.CONNECTION)
                    }
                )
            }

            composable(Routes.LAYOUTS) {
                LayoutsScreen(
                    layoutViewModel = layoutViewModel,
                    onOpenLayout = { layoutId ->
                        layoutViewModel.activateLayout(layoutId)
                        navController.navigate(Routes.CONTROLLER)
                    },
                    onCreateLayout = {
                        navController.navigate(Routes.EDITOR)
                    },
                    onEditLayout = { layoutId ->
                        navController.navigate("editor/$layoutId")
                    }
                )
            }

            composable(Routes.SETTINGS) {
                Text("Settings screen")
            }

            composable(Routes.EDITOR) {
                LayoutEditorScreen(
                    layoutViewModel = layoutViewModel,
                    initialLayout = null,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.EDIT_EXISTING) { backStackEntry ->

                val layoutId = backStackEntry.arguments?.getString("layoutId")

                val layouts by layoutViewModel.layouts.collectAsState()

                val selectedLayout = layouts.firstOrNull {
                    it.id == layoutId
                }

                if (selectedLayout != null && !selectedLayout.isBuiltIn) {

                    LayoutEditorScreen(
                        layoutViewModel = layoutViewModel,
                        initialLayout = selectedLayout,
                        onBack = {
                            navController.popBackStack()
                        }
                    )

                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            composable(Routes.CONTROLLER) {

                val layouts by layoutViewModel.layouts.collectAsState()
                val activeLayoutId by layoutViewModel.activeLayoutId.collectAsState()

                val activeLayout = layouts.firstOrNull {
                    it.id == activeLayoutId
                } ?: BuiltInLayouts.DEFAULT_GAMEPAD

                ControllerScreen(
                    layout = activeLayout,
                    connectionViewModel = connectionViewModel,
                    onExit = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.CONNECTION) {
                ConnectionScreen(connectionViewModel = connectionViewModel)
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current = this

    while (current is ContextWrapper) {
        if (current is Activity) return current

        val base = current.baseContext

        if (base === current) return null

        current = base
    }

    return current as? Activity
}