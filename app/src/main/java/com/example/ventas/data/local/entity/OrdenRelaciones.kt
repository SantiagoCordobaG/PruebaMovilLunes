package com.example.ventas.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ExamenConParametros(
    @Embedded val examen: ExamenEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "examenId"
    )
    val parametros: List<ParametroResultadoEntity>
)

data class OrdenConExamenes(
    @Embedded val orden: OrdenServiceEntity,
    @Relation(
        entity = ExamenEntity::class,
        parentColumn = "id",
        entityColumn = "ordenId"
    )
    val examenes: List<ExamenConParametros>
)
