package com.example.ventas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ventas.ui.screens.RegistroOrdenScreen
import com.example.ventas.ui.screens.ReporteOrdenScreen
import com.example.ventas.ui.theme.VentasTheme
import com.example.ventas.ui.viewmodel.OrdenViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VentasTheme {
                val viewModel: OrdenViewModel = viewModel(
                    factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
                )
                val state by viewModel.uiState.collectAsState()
                val reportes by viewModel.reportes.collectAsState()
                val snackState = remember { SnackbarHostState() }
                var tab by remember { mutableStateOf(MainTab.REGISTRO) }

                LaunchedEffect(state.message) {
                    val message = state.message ?: return@LaunchedEffect
                    snackState.showSnackbar(message)
                    viewModel.consumeMessage()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackState) },
                    bottomBar = {
                        NavigationBar {
                            MainTab.entries.forEach { item ->
                                NavigationBarItem(
                                    selected = tab == item,
                                    onClick = { tab = item },
                                    label = { Text(item.label) },
                                    icon = {}
                                )
                            }
                        }
                    )
                ) { innerPadding ->
                    when (tab) {
                        MainTab.REGISTRO -> RegistroOrdenScreen(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )

                        MainTab.REPORTE -> ReporteOrdenScreen(
                            reportes = reportes,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

private enum class MainTab(val label: String) {
    REGISTRO("Registro"),
    REPORTE("Reporte")
}