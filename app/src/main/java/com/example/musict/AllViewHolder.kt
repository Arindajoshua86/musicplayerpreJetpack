package com.example.musict

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AllViewHolder(@SuppressLint("StaticFieldLeak") private  val context: Context) :ViewModel() {

    private val database = SongDataBase.getDatabase(context)
    private val _currentDuration = MutableLiveData<Long>()
    val currentDuration:LiveData<Long> = _currentDuration
    val playlists: LiveData<List<Playlist>> =database.playlistDao().getAllPlaylists()
   val movies:LiveData<List<Movie>> = database.movieDao().getAllMoviesTogether2()
    val recentlyPlayed:LiveData<List<RecentTableDataBase>> = database.recentTableDataBase().getAllSongsFromRecent()

  fun updateDuration(newDuration:Long){
      _currentDuration.value = newDuration

  }
  fun addToRecentlyPlayed(recentTableDataBase: RecentTableDataBase){
      viewModelScope.launch {
          database.recentTableDataBase().addToRecent(recentTableDataBase)
      }
  }


    fun  bringAllSongsByPlaylist(id:String):LiveData<List<Song>>{
        return  database.playListSongDao().getSongsByPlaylistId(id)
    }

    fun addSongToPlayList(song: Song){
        viewModelScope.launch {
            database.playListSongDao().addSong(song)

        }

    }
    fun createPlaylist(playlist: Playlist){
         viewModelScope.launch {
             val db = SongDataBase.getDatabase(context)

             db.playlistDao().createPlaylist(playlist)

         }


    }

    fun createMovie(movie: Movie){
        viewModelScope.launch {
            val db = SongDataBase.getDatabase(context)
            db.movieDao().addMovie(movie)

        }

    }
    fun deletePlaylist(id:String){
        viewModelScope.launch {
            val db = SongDataBase.getDatabase(context)
            db.playlistDao().deletePlayList(id)

        }


    }
    // delete movie
    fun deleteMovie(filePath:String){
        viewModelScope.launch {
            val db = SongDataBase.getDatabase(context)
            db.movieDao().deleteMovie(filePath)

        }

    }

    fun deleteSong(playlistName:String,songId:Long){
        viewModelScope.launch {
            val db = SongDataBase.getDatabase(context)
            db.playListSongDao().deleteSong(playlistName,songId)

        }

    }









}