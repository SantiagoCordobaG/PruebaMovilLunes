package com.example.ventas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventas.data.local.db.AppDatabase
import com.example.ventas.data.local.entity.OrdenConExamenes
import com.example.ventas.data.repository.CreateExamenInput
import com.example.ventas.data.repository.CreateOrdenInput
import com.example.ventas.data.repository.CreateParametroInput
import com.example.ventas.data.repository.OrdenServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrdenViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OrdenServiceRepository(AppDatabase.getInstance(application))

    private val _uiState = MutableStateFlow(OrdenFormUiState())
    val uiState: StateFlow<OrdenFormUiState> = _uiState.asStateFlow()

    val reportes: StateFlow<List<OrdenReporteUi>> =
        repository.observeOrdenesConExamenes()
            .map { ordenes -> ordenes.map { it.toUi() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun updateCodigo(value: String) = updateState { copy(codigo = value) }
    fun updateCliente(value: String) = updateState { copy(cliente = value) }
    fun updateEstado(value: String) = updateState { copy(estado = value) }

    fun addExamen() = updateState {
        copy(examenes = examenes + ExamenDraft())
    }

    fun removeExamen(index: Int) = updateState {
        if (index !in examenes.indices) return@updateState this
        copy(examenes = examenes.filterIndexed { current, _ -> current != index })
    }

    fun updateExamenNombre(index: Int, value: String) = updateExamen(index) { copy(nombre = value) }
    fun updateExamenTipo(index: Int, value: String) = updateExamen(index) { copy(tipo = value) }

    fun addParametro(examenIndex: Int) = updateExamen(examenIndex) {
        copy(parametros = parametros + ParametroDraft())
    }

    fun removeParametro(examenIndex: Int, parametroIndex: Int) = updateExamen(examenIndex) {
        if (parametroIndex !in parametros.indices) return@updateExamen this
        copy(parametros = parametros.filterIndexed { current, _ -> current != parametroIndex })
    }

    fun updateParametroNombre(examenIndex: Int, parametroIndex: Int, value: String) =
        updateParametro(examenIndex, parametroIndex) { copy(nombre = value) }

    fun updateParametroValor(examenIndex: Int, parametroIndex: Int, value: String) =
        updateParametro(examenIndex, parametroIndex) { copy(valor = value) }

    fun updateParametroUnidad(examenIndex: Int, parametroIndex: Int, value: String) =
        updateParametro(examenIndex, parametroIndex) { copy(unidad = value) }

    fun updateParametroRango(examenIndex: Int, parametroIndex: Int, value: String) =
        updateParametro(examenIndex, parametroIndex) { copy(rangoRef = value) }

    fun updateParametroObservacion(examenIndex: Int, parametroIndex: Int, value: String) =
        updateParametro(examenIndex, parametroIndex) { copy(observacion = value) }

    fun guardarOrden() {
        val state = _uiState.value
        val codigo = state.codigo.trim()
        val cliente = state.cliente.trim()
        val estado = state.estado.trim()

        when {
            codigo.isEmpty() -> {
                setMessage("El codigo de la orden es obligatorio")
                return
            }

            cliente.isEmpty() -> {
                setMessage("El cliente es obligatorio")
                return
            }

            state.examenes.isEmpty() -> {
                setMessage("Agrega al menos un examen")
                return
            }
        }

        val examenesInput = mutableListOf<CreateExamenInput>()
        for (examen in state.examenes) {
            val nombre = examen.nombre.trim()
            val tipo = examen.tipo.trim()
            if (nombre.isEmpty() || tipo.isEmpty()) {
                setMessage("Cada examen debe tener nombre y tipo")
                return
            }
            if (examen.parametros.isEmpty()) {
                setMessage("Cada examen debe tener al menos un parametro")
                return
            }

            val parametrosInput = mutableListOf<CreateParametroInput>()
            for (parametro in examen.parametros) {
                val parametroNombre = parametro.nombre.trim()
                if (parametroNombre.isEmpty()) {
                    setMessage("Todos los parametros deben tener nombre")
                    return
                }
                parametrosInput += CreateParametroInput(
                    nombre = parametroNombre,
                    valor = parametro.valor.trim(),
                    unidad = parametro.unidad.trim(),
                    rangoRef = parametro.rangoRef.trim(),
                    observacion = parametro.observacion.trim()
                )
            }
            examenesInput += CreateExamenInput(
                nombre = nombre,
                tipo = tipo,
                parametros = parametrosInput
            )
        }

        viewModelScope.launch {
            repository.crearOrdenConDetalle(
                CreateOrdenInput(
                    codigo = codigo,
                    cliente = cliente,
                    fecha = System.currentTimeMillis(),
                    estado = if (estado.isEmpty()) "Registrada" else estado,
                    examenes = examenesInput
                )
            )
            _uiState.value = OrdenFormUiState()
            setMessage("Orden registrada correctamente")
        }
    }

    fun consumeMessage() = updateState { copy(message = null) }

    private fun updateState(transform: OrdenFormUiState.() -> OrdenFormUiState) {
        _uiState.value = _uiState.value.transform()
    }

    private fun setMessage(message: String) {
        updateState { copy(message = message) }
    }

    private fun updateExamen(index: Int, transform: ExamenDraft.() -> ExamenDraft) = updateState {
        if (index !in examenes.indices) return@updateState this
        copy(
            examenes = examenes.mapIndexed { current, examen ->
                if (current == index) examen.transform() else examen
            }
        )
    }

    private fun updateParametro(
        examenIndex: Int,
        parametroIndex: Int,
        transform: ParametroDraft.() -> ParametroDraft
    ) = updateExamen(examenIndex) {
        if (parametroIndex !in parametros.indices) return@updateExamen this
        copy(
            parametros = parametros.mapIndexed { current, parametro ->
                if (current == parametroIndex) parametro.transform() else parametro
            }
        )
    }

}

data class OrdenFormUiState(
    val codigo: String = "",
    val cliente: String = "",
    val estado: String = "",
    val examenes: List<ExamenDraft> = listOf(ExamenDraft()),
    val message: String? = null
)

data class ExamenDraft(
    val nombre: String = "",
    val tipo: String = "",
    val parametros: List<ParametroDraft> = listOf(ParametroDraft())
)

data class ParametroDraft(
    val nombre: String = "",
    val valor: String = "",
    val unidad: String = "",
    val rangoRef: String = "",
    val observacion: String = ""
)

data class OrdenReporteUi(
    val id: Long,
    val codigo: String,
    val cliente: String,
    val estado: String,
    val fecha: Long,
    val examenes: List<ExamenReporteUi>
)

data class ExamenReporteUi(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val parametros: List<ParametroReporteUi>
)

data class ParametroReporteUi(
    val id: Long,
    val nombre: String,
    val valor: String,
    val unidad: String,
    val rangoRef: String,
    val observacion: String
)

private fun OrdenConExamenes.toUi(): OrdenReporteUi {
    return OrdenReporteUi(
        id = orden.id,
        codigo = orden.codigo,
        cliente = orden.cliente,
        estado = orden.estado,
        fecha = orden.fecha,
        examenes = examenes.map { examenConParametros ->
            ExamenReporteUi(
                id = examenConParametros.examen.id,
                nombre = examenConParametros.examen.nombre,
                tipo = examenConParametros.examen.tipo,
                parametros = examenConParametros.parametros.map { parametro ->
                    ParametroReporteUi(
                        id = parametro.id,
                        nombre = parametro.nombre,
                        valor = parametro.valor,
                        unidad = parametro.unidad,
                        rangoRef = parametro.rangoRef,
                        observacion = parametro.observacion
                    )
                }
            )
        }
    )
}
