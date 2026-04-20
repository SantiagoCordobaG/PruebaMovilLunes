package com.example.ventas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orden_service")
data class OrdenServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigo: String,
    val cliente: String,
    val fecha: Long,
    val estado: String
)
