package com.example.ventas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventas.ui.viewmodel.OrdenFormUiState
import com.example.ventas.ui.viewmodel.OrdenViewModel

@Composable
fun RegistroOrdenScreen(
    state: OrdenFormUiState,
    viewModel: OrdenViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Registro de Orden Service", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = state.codigo,
            onValueChange = viewModel::updateCodigo,
            label = { Text("Codigo de orden") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.cliente,
            onValueChange = viewModel::updateCliente,
            label = { Text("Cliente/Paciente") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.estado,
            onValueChange = viewModel::updateEstado,
            label = { Text("Estado") },
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()
        Text(text = "Examenes", style = MaterialTheme.typography.titleMedium)

        state.examenes.forEachIndexed { examenIndex, examen ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Examen ${examenIndex + 1}", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { viewModel.removeExamen(examenIndex) }) {
                            Text("Eliminar")
                        }
                    }

                    OutlinedTextField(
                        value = examen.nombre,
                        onValueChange = { viewModel.updateExamenNombre(examenIndex, it) },
                        label = { Text("Nombre del examen") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = examen.tipo,
                        onValueChange = { viewModel.updateExamenTipo(examenIndex, it) },
                        label = { Text("Tipo") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Parametros", style = MaterialTheme.typography.titleSmall)
                    examen.parametros.forEachIndexed { parametroIndex, parametro ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Parametro ${parametroIndex + 1}")
                                    TextButton(
                                        onClick = {
                                            viewModel.removeParametro(examenIndex, parametroIndex)
                                        }
                                    ) {
                                        Text("Quitar")
                                    }
                                }
                                OutlinedTextField(
                                    value = parametro.nombre,
                                    onValueChange = {
                                        viewModel.updateParametroNombre(examenIndex, parametroIndex, it)
                                    },
                                    label = { Text("Nombre") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = parametro.valor,
                                    onValueChange = {
                                        viewModel.updateParametroValor(examenIndex, parametroIndex, it)
                                    },
                                    label = { Text("Valor") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = parametro.unidad,
                                    onValueChange = {
                                        viewModel.updateParametroUnidad(examenIndex, parametroIndex, it)
                                    },
                                    label = { Text("Unidad") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = parametro.rangoRef,
                                    onValueChange = {
                                        viewModel.updateParametroRango(examenIndex, parametroIndex, it)
                                    },
                                    label = { Text("Rango referencia") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = parametro.observacion,
                                    onValueChange = {
                                        viewModel.updateParametroObservacion(examenIndex, parametroIndex, it)
                                    },
                                    label = { Text("Observacion") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    TextButton(onClick = { viewModel.addParametro(examenIndex) }) {
                        Text("Agregar parametro")
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = viewModel::addExamen) {
                Text("Agregar examen")
            }
            Button(onClick = viewModel::guardarOrden) {
                Text("Guardar orden")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
