package com.example.taskloggerapp.tododao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.taskloggerapp.data.TodoData
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todoData: TodoData)

    @Delete
    suspend fun delete(todoData: TodoData)

    @Query("SELECT * FROM TodoData WHERE title LIKE '%' || :title || '%'")
    suspend fun searchByTitle(title: String): List<TodoData>


    @Query("SELECT * FROM TodoData")
    fun getAllTodos(): Flow<List<TodoData>>
}