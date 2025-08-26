package com.example.taskloggerapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class TodoData(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val color: Long,
    val date: String,
    val time: String

)