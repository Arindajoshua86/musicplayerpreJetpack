package com.example.musict

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent


class NotificationReceiver: BroadcastReceiver() {
    private var musicService:MusicService?=null
    fun setService(service:MusicService){
        this.musicService = service
    }



    override fun onReceive(context: Context, intent: Intent) {


        when(intent.action){

            "ACTION_PAUSE" ->{

                musicService?.pausePlayMusic()
            }
            "ACTION_Next" ->{

                musicService?.next()
            }
            "ACTION_FORWARD"->{

                musicService?.prev()
            }
            "REWIND"->{
                musicService?.rewind2()

            }
            "FORWARD"->{
                musicService?.forward2()

            }
            "RADIOPAUSE"->{
                musicService?.pauseFm()
            }
            "URI_PLAY"->{
                musicService?.pausePlayMusic()

            }
            "STOP_RECORDING"->{
                musicService?.stopRecording()

            }
            "REPEAT_NOW"->{
                musicService?.repeatFromNotification()

            }

            "SHUFFLE_NOW"->{
                musicService?.setUpShuffleState()

            }
            "SPEED_INCREASE"->{
                musicService?.increaseSpeedFromNotification()

            }
            "PITCH_INCREASE"->{
                musicService?.increasePitchFromNotification()

            }
            "PITCH_DECREASE"->{
                musicService?.decreasePitchFromNotification()

            }
            "SPEED_DECREASE"->{
                musicService?.decreaseSpeedFromNotification()

            }



        }

    }
}