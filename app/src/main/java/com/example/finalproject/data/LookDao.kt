package com.example.finalproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LookDao {

    @Query("SELECT * FROM look ORDER BY savedAt DESC")
    fun getAll(): Flow<List<LookEntity>>

    @Insert
    suspend fun insert(look: LookEntity)

    @Delete
    suspend fun delete(look: LookEntity)

    @Query("DELETE FROM look")
    suspend fun deleteAll()
}
