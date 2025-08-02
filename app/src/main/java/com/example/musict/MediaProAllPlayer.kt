package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager


import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment


import android.os.IBinder
import android.provider.MediaStore

import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File



@Suppress("DEPRECATION")
class MediaProAllPlayer : AppCompatActivity() {
    private lateinit var title:TextView
    private  var x: Intent?=null


    private  var myService: MusicService?=null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()




        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    private val mediaPlayBackReceiver = object : BroadcastReceiver(){
        override fun onReceive(context: Context?, intent: Intent?) {
            when(intent?.getStringExtra("ACTION")){


//

            }
        }

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_intent_out_handler)
        title = findViewById(R.id.urititle)
         x = intent
        fullStart(x!!)



    }
    private fun fullStart(intent: Intent){
        runningChecker()
        GlobalScope.launch (Dispatchers.IO){
            refreshMs(this@MediaProAllPlayer)

            withContext(Dispatchers.Main) {
                startUp(intent)



            }





        }

    }
    // final teller here
    private fun showWhatsNew (intent: Intent){
        if (intent.action==Intent.ACTION_VIEW){
            val f:Uri? = intent.data
            if (f!=null){
                finalTeller(f)


            }else{
                Toast.makeText(this,"error in file ",Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun startUp(intent: Intent){
        when{
            Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_AUDIO)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO)
                val record = ContextCompat.checkSelfPermission(this,android.Manifest.permission.RECORD_AUDIO)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED&&record!=PackageManager.PERMISSION_GRANTED) {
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
                    showWhatsNew(intent)

                }


            }
            Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                val record = ContextCompat.checkSelfPermission(this,android.Manifest.permission.RECORD_AUDIO)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED&&record!=PackageManager.PERMISSION_GRANTED) {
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
                    showWhatsNew(intent)


                }

            }
            else->{
                val read =  ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                val write = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                val record = ContextCompat.checkSelfPermission(this,android.Manifest.permission.RECORD_AUDIO)
                if (read!=PackageManager.PERMISSION_GRANTED&&write!=PackageManager.PERMISSION_GRANTED&&record!=PackageManager.PERMISSION_GRANTED) {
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
                    showWhatsNew(intent)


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
            showWhatsNew(x!!)





        }else{
            Toast.makeText(this,"grant all permissions for this app to work",Toast.LENGTH_SHORT).show()
            if (x!=null){
                startUp(x!!)

            }




        }
    }


    // service
    private fun runningChecker(){
        if (!runningService(MusicService::class.java)){
            serviceStart()

        }else{
            val intent = Intent(this,MusicService::class.java)
            bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(this).registerReceiver(
                mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )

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
    private fun refreshMs(context: Context){
        if (Build.VERSION.SDK_INT<Build.VERSION_CODES.Q){
            val intent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
            val fileUrl = Uri.fromFile(Environment.getExternalStorageDirectory())
            intent.data = fileUrl
            context.sendBroadcast(intent)

        }

    }


    // check type

    @SuppressLint("SetTextI18n")
    private fun finalTeller(uri: Uri){
        GlobalScope.launch (Dispatchers.IO){
            // check for uri in audion
            val verifed = verifyData(uri)

            runningChecker()
            withContext(Dispatchers.Main){
                if (verifed!=null){
                    val f = File(verifed)
                    val n = f.nameWithoutExtension
                    val m = "Unknown"

                    playInService(uri, n, m)

                    val intent = Intent(this@MediaProAllPlayer,MusicPlayerActivity::class.java)
                        intent.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()

                    }else{
                    Toast.makeText(this@MediaProAllPlayer,
                        "file error occurred ",
                        Toast.LENGTH_SHORT).show()

                }








            }
        }


    }
    private fun playInService(uri: Uri, n:String, m:String){
        myService?.playMusicFromUri(uri,n,m)
    }


    override fun onStop() {
        super.onStop()
        x = null

        finish()

    }

    // verify data
    private fun verifyData(uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.DATA)
        val cursor = contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                return text
            }
            it.close()
        }
        return null


    }














}




