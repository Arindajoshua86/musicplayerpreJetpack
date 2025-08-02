package com.example.musict

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addMovie(movie: Movie)

    @Query("SELECT * FROM movies ORDER BY taskId DESC")
    fun getAllMoviesTogether2():LiveData<List<Movie>>

    @Query("DELETE FROM movies WHERE filepath = :filePath")
    suspend fun deleteMovie(filePath:String)




}