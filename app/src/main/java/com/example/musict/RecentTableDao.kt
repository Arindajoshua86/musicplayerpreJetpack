package com.example.musict

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface RecentTableDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToRecent(recentTableDataBase: RecentTableDataBase)

    @Query("SELECT * FROM recents ORDER BY createdAt ASC")
    fun getAllSongsFromRecent(): LiveData<List<RecentTableDataBase>>
}