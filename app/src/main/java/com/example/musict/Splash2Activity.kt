package com.example.musict

import android.app.ActivityManager
import android.content.ComponentName

import android.content.Context
import android.content.Intent


import android.content.ServiceConnection
import android.content.pm.PackageManager

import android.os.Build

import android.os.Bundle
import android.os.Handler


import android.os.IBinder
import android.os.Looper

import android.view.View

import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat


import androidx.core.content.ContextCompat
import androidx.transition.Explode
import androidx.transition.Fade

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class Splash2Activity : AppCompatActivity() {
    private  var myService: MusicService?=null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()

        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_splash)
        Handler(Looper.getMainLooper()).postDelayed({
            fullStart()
        },1800L)


    }
    private fun fullStart(){
        GlobalScope.launch (Dispatchers.IO){
            runningChecker()
            withContext(Dispatchers.Main){
                if (!isTaskRoot){

                    finish()
                }else{


                    startUp()
                }

            }
        }

    }

    private fun startUp(){
        when{
            Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_AUDIO)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                        this, arrayOf(
                            android.Manifest.permission.READ_MEDIA_AUDIO,
                            android.Manifest.permission.READ_MEDIA_VIDEO,
                            android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.BLUETOOTH,
                            android.Manifest.permission.BROADCAST_STICKY,
                            android.Manifest.permission.MEDIA_CONTENT_CONTROL,
                            android.Manifest.permission.WRITE_SETTINGS,
                            android.Manifest.permission.RECORD_AUDIO
                        ), 19
                    )
                }  else{
                    moveActivity()

                }


            }
            Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                        this, arrayOf(
                            android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            android.Manifest.permission.BLUETOOTH,
                            android.Manifest.permission.BROADCAST_STICKY,
                            android.Manifest.permission.MEDIA_CONTENT_CONTROL,
                            android.Manifest.permission.WRITE_SETTINGS,
                            android.Manifest.permission.RECORD_AUDIO
                        ), 19
                    )
                }  else{

                        moveActivity()





                }

            }
            else->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                        this, arrayOf(
                            android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            android.Manifest.permission.BLUETOOTH,
                            android.Manifest.permission.BROADCAST_STICKY,
                            android.Manifest.permission.MEDIA_CONTENT_CONTROL,
                            android.Manifest.permission.WRITE_SETTINGS,
                            android.Manifest.permission.RECORD_AUDIO
                        ), 19
                    )
                }  else{

                      moveActivity()



                }

            }

        }


    }


    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty()&&requestCode==19){

           moveActivity()
        }else{
            startUp()
        }
    }



    private fun runningChecker(){
        if (!runningService(MusicService::class.java)){
            serviceStart()

        }
    }
    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }
    private fun serviceStart(){
        val intent = Intent(this,MusicService::class.java)
        startService(intent)
        bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
    }



private fun moveActivity(){
    when{
        Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU->{
            val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_AUDIO)
            val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO)
            if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                myService?.selfDestruct()
                finish()

            }  else{
               manualStarter()

            }


        }
        Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q->{
            val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
            val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                myService?.selfDestruct()
                finish()
            }  else{
                manualStarter()

            }

        }
        else->{
            val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
            val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED) {
                myService?.selfDestruct()
                finish()
            }  else{
                manualStarter()

            }

        }

    }




}
    private fun manualStarter(){

        val intent = Intent(this,MainActivity::class.java).apply {
            flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()



    }



















}