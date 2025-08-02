package com.example.musict

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.internal.synchronized

@Database(entities = [Playlist::class,Song::class
    ,Movie::class,RecentTableDataBase::class], version = 1, exportSchema = false)
abstract class SongDataBase:RoomDatabase() {

    abstract fun playlistDao():PlaylistDao
    abstract fun playListSongDao():PlayListSongDao
    abstract fun movieDao():MovieDao
    abstract fun recentTableDataBase():RecentTableDao
    companion object{
        @Volatile
        private var INSTANCE:SongDataBase?=null


        fun  getDatabase(context: Context):SongDataBase{
            return  INSTANCE ?: kotlin.synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SongDataBase::class.java,"songs_Database")
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }



}