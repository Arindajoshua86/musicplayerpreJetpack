package com.example.musict

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PlayListSongDao {

    // insert song
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addSong(song: Song)

    @Query("SELECT * FROM songs WHERE nameR = :playlistName")
    fun getSongsByPlaylistId(playlistName: String): LiveData<List<Song>>

    // get all playlists
    @Query("SELECT * FROM songs ORDER BY nameR ASC")
    fun getAllSongsTogether():LiveData<List<Song>>
    @Query("DELETE FROM songs WHERE nameR = :name AND id = :id")
    suspend fun deleteSong(name:String,id:Long)



}