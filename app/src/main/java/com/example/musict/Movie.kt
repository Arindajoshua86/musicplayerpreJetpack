package com.example.musict

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

import androidx.room.PrimaryKey

@Entity(
    tableName = "movies",
    indices = [Index(value = ["id"],
        unique = true

    )]

)
data class Movie(
    @PrimaryKey (autoGenerate = true)
    var taskId:Long=0L,
    @ColumnInfo(name = "id")
    var id:Long,
    @ColumnInfo(name = "filepath")
    var path:String,
    @ColumnInfo(name = "title")
    var title:String,
    @ColumnInfo(name = "size")
    var size:Long,
    @ColumnInfo(name = "resolution")
    var resolution:Long,
    @ColumnInfo(name = "duration")
    var duration:Long,
    @ColumnInfo(name = "lastDuration")
    var lastDuration:Long,
    @ColumnInfo(name = "height")
    var height:Long




)
