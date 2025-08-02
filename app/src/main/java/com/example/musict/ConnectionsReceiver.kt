@file:Suppress("DEPRECATION")

package com.example.musict

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo

@Suppress("DEPRECATION")
class ConnectionsReceiver : BroadcastReceiver() {
    private var musicService:MusicService?=null
    fun setService(service:MusicService){
        this.musicService = service
    }

    override fun onReceive(context: Context, intent: Intent) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)as ConnectivityManager
        val activeNetWork: NetworkInfo?=cm.activeNetworkInfo
        val isConnected:Boolean= activeNetWork?.isConnectedOrConnecting == true
        if (isConnected){
            musicService?.connected()
        }else{
            musicService?.disConnected()


        }
    }
}