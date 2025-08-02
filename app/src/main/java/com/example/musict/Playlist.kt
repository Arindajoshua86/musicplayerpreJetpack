package com.example.musict

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "playlists",
    indices = [Index(value = ["nameR"],
        unique = true

    )]

)

data class Playlist(
    @PrimaryKey
    val playlistId:Long,
    @ColumnInfo(name = "nameR")
    val nameP:String,
    @ColumnInfo(name="createdAt")
    val createdAt:Long = System.currentTimeMillis()


)
