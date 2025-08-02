package com.example.musict

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun createPlaylist(playlist: Playlist)

    // get all playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt ASC")
    fun getAllPlaylists():LiveData<List<Playlist>>
    // delete
    @Query("DELETE FROM playlists WHERE nameR = :name")
    suspend fun deletePlayList(name:String)





}