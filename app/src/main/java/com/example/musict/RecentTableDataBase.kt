package com.example.musict

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

import androidx.room.PrimaryKey

@Entity(
    tableName = "recents",
    indices = [Index(value = ["filepath"],
        unique = true

    )]
    )
data class RecentTableDataBase(
    @PrimaryKey (autoGenerate = true)
    var taskId:Long=0L,
    @ColumnInfo(name = "id")
    var id:Long,
    @ColumnInfo(name = "filepath")
    var path:String,
    @ColumnInfo(name="createdAt")
    var createdAt:Long ,
    @ColumnInfo(name = "size")
    var size:Long,
    @ColumnInfo(name = "duration")
    var duration:Long,
    @ColumnInfo(name = "artist")
    var artist:String,
    @ColumnInfo(name = "title")
    var title:String,
    @ColumnInfo(name = "album")
    var album:String


)
