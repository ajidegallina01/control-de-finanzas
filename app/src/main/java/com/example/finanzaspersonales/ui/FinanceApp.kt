package com.example.finanzaspersonales.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.finanzaspersonales.FinanceViewModel

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME("inicio", "Inicio", Icons.Default.Home),
    MOVEMENTS("movimientos", "Movimientos", Icons.AutoMirrored.Filled.ReceiptLong),
    REPORTS("reportes", "Reportes", Icons.Default.BarChart),
    CATEGORIES("categorias", "Categorías", Icons.Default.Category)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(model: FinanceViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val state by model.ui.collectAsStateWithLifecycle()
    val route = entry?.destination?.route
    val tab = Tab.entries.firstOrNull { it.route == route }
    val editor = route == "editor/{id}"
    val id = entry?.arguments?.getLong("id") ?: 0L
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.operationError) {
        state.operationError?.let {
            snackbar.showSnackbar(it)
            model.clearError()
        }
    }
    BackHandler(enabled = editor && state.busy) {}

    fun openTab(destination: Tab) {
        nav.navigate(destination.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editor) if (id == 0L) "Nuevo movimiento" else "Editar movimiento"
                    else if (tab == Tab.HOME || tab == null) "Finanzas Personales" else tab.label) },
                navigationIcon = {
                    if (editor) IconButton(onClick = { nav.popBackStack() }, enabled = !state.busy) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (!editor) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { if (tab != item) openTab(item) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label, maxLines = 1, softWrap = false) }
                    )
                }
            }
        },
        floatingActionButton = {
            if ((tab == Tab.HOME || tab == Tab.MOVEMENTS) && !state.loading && !state.loadFailed) {
                FloatingActionButton(onClick = { nav.navigate("editor/0") }) {
                    Icon(Icons.Default.Add, "Agregar movimiento")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.padding(padding)) {
            composable(Tab.HOME.route) {
                DataScreen(state.loading, state.loadFailed, model::reload) {
                    Dashboard(state.movements, { openTab(Tab.MOVEMENTS) }, { nav.navigate("editor/$it") })
                }
            }
            composable(Tab.MOVEMENTS.route) {
                DataScreen(state.loading, state.loadFailed, model::reload) {
                    MovementsScreen(state.movements, state.busy, { nav.navigate("editor/$it") }, model::delete)
                }
            }
            composable(Tab.REPORTS.route) {
                DataScreen(state.loading, state.loadFailed, model::reload) { ReportsScreen(state.movements) }
            }
            composable(Tab.CATEGORIES.route) {
                DataScreen(state.loading, state.loadFailed, model::reload) { CategoriesScreen(state.movements) }
            }
            composable("editor/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { page ->
                val movementId = page.arguments?.getLong("id") ?: 0L
                DataScreen(state.loading, state.loadFailed, model::reload) {
                    val movement = state.movements.firstOrNull { it.id == movementId }
                    if (movementId != 0L && movement == null) {
                        EmptyPanel("Movimiento no disponible", "Vuelve a la lista para seleccionar otro movimiento.")
                    } else {
                        MovementEditor(movement, state.busy) { updated ->
                            model.save(updated) {
                                if (nav.currentBackStackEntry == page) nav.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DataScreen(loading: Boolean, failed: Boolean, retry: () -> Unit, content: @Composable () -> Unit) {
    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        failed -> Column(
            Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No se pudieron cargar tus movimientos.")
            TextButton(onClick = retry) { Text("Reintentar") }
        }
        else -> content()
    }
}
