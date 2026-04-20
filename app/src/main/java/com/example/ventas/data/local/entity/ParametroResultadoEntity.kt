package com.example.ventas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "parametro_resultado",
    foreignKeys = [
        ForeignKey(
            entity = ExamenEntity::class,
            parentColumns = ["id"],
            childColumns = ["examenId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examenId")]
)
data class ParametroResultadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examenId: Long,
    val nombre: String,
    val valor: String,
    val unidad: String,
    val rangoRef: String,
    val observacion: String = ""
)
