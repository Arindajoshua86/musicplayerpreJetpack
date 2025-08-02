package com.example.musict

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

class CallReceiver : BroadcastReceiver() {
    private var musicService:MusicService?=null
    fun set(musicService: MusicService){
        this.musicService = musicService
    }


    override fun onReceive(context: Context, intent: Intent) {
        val state = intent.extras?.getString(TelephonyManager.EXTRA_STATE)
        when(state){
            TelephonyManager.EXTRA_STATE_RINGING ->{
               musicService?.videoPauser()
            }
           TelephonyManager.EXTRA_STATE_OFFHOOK->{
               musicService?.pppppp()
           }
        }


    }
}