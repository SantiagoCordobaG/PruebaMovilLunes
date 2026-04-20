package com.example.ventas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventas.ui.viewmodel.OrdenReporteUi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReporteOrdenScreen(
    reportes: List<OrdenReporteUi>,
    modifier: Modifier = Modifier
) {
    if (reportes.isEmpty()) {
        Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text("No hay ordenes registradas", style = MaterialTheme.typography.titleMedium)
            Text("Registra una orden en la pestana Registro")
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(reportes, key = { it.id }) { orden ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Orden: ${orden.codigo}", style = MaterialTheme.typography.titleMedium)
                    Text("Cliente: ${orden.cliente}")
                    Text("Estado: ${orden.estado}")
                    Text("Fecha: ${orden.fecha.toReadableDate()}")

                    orden.examenes.forEach { examen ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "Examen: ${examen.nombre} (${examen.tipo})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                examen.parametros.forEach { parametro ->
                                    Text(
                                        "- ${parametro.nombre}: ${parametro.valor} ${parametro.unidad} " +
                                            "(Ref: ${parametro.rangoRef})"
                                    )
                                    if (parametro.observacion.isNotBlank()) {
                                        Text("  Obs: ${parametro.observacion}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Long.toReadableDate(): String {
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return format.format(Date(this))
}
