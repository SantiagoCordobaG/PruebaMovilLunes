package com.example.ventas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.ventas.data.local.entity.ExamenEntity
import com.example.ventas.data.local.entity.OrdenConExamenes
import com.example.ventas.data.local.entity.OrdenServiceEntity
import com.example.ventas.data.local.entity.ParametroResultadoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenServiceDao {
    @Insert
    suspend fun insertOrden(orden: OrdenServiceEntity): Long

    @Insert
    suspend fun insertExamen(examen: ExamenEntity): Long

    @Insert
    suspend fun insertParametros(parametros: List<ParametroResultadoEntity>)

    @Transaction
    @Query("SELECT * FROM orden_service ORDER BY fecha DESC, id DESC")
    fun observeOrdenesConExamenes(): Flow<List<OrdenConExamenes>>
}
