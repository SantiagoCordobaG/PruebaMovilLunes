package com.example.ventas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "examen",
    foreignKeys = [
        ForeignKey(
            entity = OrdenServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ordenId")]
)
data class ExamenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ordenId: Long,
    val nombre: String,
    val tipo: String
)
