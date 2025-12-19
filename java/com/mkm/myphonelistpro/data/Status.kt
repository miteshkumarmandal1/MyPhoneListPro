package com.mkm.myphonelistpro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "status_table")
data class Status(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val message: String,
    val group: Int
)
