package com.example.ventas.data.repository

import androidx.room.withTransaction
import com.example.ventas.data.local.db.AppDatabase
import com.example.ventas.data.local.entity.ExamenEntity
import com.example.ventas.data.local.entity.OrdenConExamenes
import com.example.ventas.data.local.entity.OrdenServiceEntity
import com.example.ventas.data.local.entity.ParametroResultadoEntity
import kotlinx.coroutines.flow.Flow

class OrdenServiceRepository(
    private val database: AppDatabase
) {
    private val dao = database.ordenServiceDao()

    fun observeOrdenesConExamenes(): Flow<List<OrdenConExamenes>> {
        return dao.observeOrdenesConExamenes()
    }

    suspend fun crearOrdenConDetalle(input: CreateOrdenInput) {
        database.withTransaction {
            val ordenId = dao.insertOrden(
                OrdenServiceEntity(
                    codigo = input.codigo,
                    cliente = input.cliente,
                    fecha = input.fecha,
                    estado = input.estado
                )
            )

            input.examenes.forEach { examenInput ->
                val examenId = dao.insertExamen(
                    ExamenEntity(
                        ordenId = ordenId,
                        nombre = examenInput.nombre,
                        tipo = examenInput.tipo
                    )
                )

                val parametros = examenInput.parametros.map { parametro ->
                    ParametroResultadoEntity(
                        examenId = examenId,
                        nombre = parametro.nombre,
                        valor = parametro.valor,
                        unidad = parametro.unidad,
                        rangoRef = parametro.rangoRef,
                        observacion = parametro.observacion
                    )
                }

                if (parametros.isNotEmpty()) {
                    dao.insertParametros(parametros)
                }
            }
        }
    }
}

data class CreateOrdenInput(
    val codigo: String,
    val cliente: String,
    val fecha: Long,
    val estado: String,
    val examenes: List<CreateExamenInput>
)

data class CreateExamenInput(
    val nombre: String,
    val tipo: String,
    val parametros: List<CreateParametroInput>
)

data class CreateParametroInput(
    val nombre: String,
    val valor: String,
    val unidad: String,
    val rangoRef: String,
    val observacion: String
)
