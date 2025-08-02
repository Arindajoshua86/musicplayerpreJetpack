package com.example.musict

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.ContentUris
import android.content.ContentValues

import android.content.Context

import android.content.pm.PackageManager
import android.database.Cursor

import android.media.MediaScannerConnection

import android.net.Uri


import android.os.Build

import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore

import android.view.Menu
import android.view.MenuItem

import android.view.View
import android.widget.Button
import android.widget.ProgressBar


import android.widget.TextView


import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback


import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.material.snackbar.Snackbar


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import okio.use
import org.apache.commons.io.IOUtils

import org.mp4parser.muxer.Movie

import org.mp4parser.muxer.builder.DefaultMp4Builder
import org.mp4parser.muxer.container.mp4.MovieCreator
import java.io.File
import java.io.FileOutputStream

import java.nio.channels.FileChannel

import kotlin.math.log10
import kotlin.math.pow



class ConverterActivity : AppCompatActivity() {

    private lateinit var title:TextView
    private lateinit var fileColumn:TextView
    private lateinit var displayName:TextView
    private var titleR:String?=null
    private var fileColumnR:String?=null
    private var displayNameR:String?=null
    private var durationR2:Long?=null
    private lateinit var start:Button
    private lateinit var loading:ProgressBar
    private var audioFileToSave:String?=null
    private lateinit var size:TextView
    private lateinit var durat:TextView
    private lateinit var x:CardView
    private var interstitialAd: InterstitialAd?=null
    private lateinit var fileSize:TextView
    private lateinit var fileDuration:TextView
    private lateinit var to2:TextView
    private lateinit var proCoverter:Button
    private lateinit var supportme:Button
    private var loaded:Boolean=false
    private var toSaveTo:File?=null
    private var uriGot:Uri?=null
    private var gotPath:String?=null
    private lateinit var destination:File


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =400
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_converter)

        setSupportActionBar(findViewById(R.id.convertertoolbar))
        supportActionBar?.title = "Converter"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.READ_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this, arrayOf( android.Manifest.permission.WRITE_EXTERNAL_STORAGE),456
            )
        }else{
            dune()
        }




    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){

            android.R.id.home->{
                titleR = null
                fileColumnR = null
                displayNameR = null
                interstitialAd = null
                finish()



            }
        }
        return true
    }


    override fun onDestroy() {
        super.onDestroy()
        titleR = null
        fileColumnR = null
        displayNameR = null
        interstitialAd = null
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty()&&requestCode==456){
            dune()




        }else{

            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),19)

        }
    }

    private fun dune(){


        proCoverter = findViewById(R.id.proconverter)
        proCoverter.setOnClickListener {
            Snackbar.make(title,"waiting link ",Snackbar.LENGTH_SHORT).show()

        }
        supportme = findViewById(R.id.convertersupport)
        supportme.setOnClickListener {
            checkWhenAdsShow()
        }
        x = findViewById(R.id.x)
        val beforeOperation = intent.getStringExtra("t")
        val fullTitle = "$beforeOperation${System.currentTimeMillis()}"
        titleR = fullTitle
        fileColumnR = intent.getStringExtra("file")
        displayNameR = intent.getStringExtra("display")
        title = findViewById(R.id.convertertitle)
        title.text = beforeOperation
        fileColumn = findViewById(R.id.filecolumn)
        fileColumn.text = fileColumnR
        displayName = findViewById(R.id.displayname)
        displayName.text = displayNameR
        loading = findViewById(R.id.loadingstate)
        start = findViewById(R.id.converterstart)
        start.setOnClickListener {

            GlobalScope.launch (Dispatchers.IO){
                createDirectory()
                withContext(Dispatchers.Main){
                    mainMan(fileColumnR!!)

                }
            }

        }
        durat = findViewById(R.id.converterduration)
        size = findViewById(R.id.convertersize)
        fileSize = findViewById(R.id.filesize)
        fileDuration = findViewById(R.id.fileduration)
        to2 = findViewById(R.id.ifyoudontsave)
        to2.visibility = View.GONE


        MobileAds.initialize(this){}
        MobileAds.setAppMuted(true)

        GlobalScope.launch (Dispatchers.IO){
            uriGot = uriOriginal(fileColumnR!!)

            withContext(Dispatchers.Main){
                firstDuration()
                reloadAd()

            }
        }






    }

    private fun reloadAd(){
        loadInitializer()
    }


    private fun loadInitializer() {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(this
            ,"ca-app-pub-7521058011620436/9659069103",adRequest,object : InterstitialAdLoadCallback(){
                override fun onAdFailedToLoad(p0: LoadAdError) {
                    interstitialAd =null


                }

                @SuppressLint("SetTextI18n")
                override fun onAdLoaded(p0: InterstitialAd) {
                    interstitialAd = p0
                    loaded  = true
                    setUpListeners()
                    supportme.apply {
                        text = "REWARD US"

                    }







                }
            })

    }



   private fun createDirectory(){
       val externalStorage:File?= if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
           getExternalFilesDir(null)
       }else{
           Environment.getExternalStorageDirectory()
       }

       val newDir = File(externalStorage,"MediaProAudio ")

       newDir.mkdirs()
       toSaveTo = newDir


   }



    private fun saveToPrivate(context: Context,uri: Uri):File?{
         destination = File(context.getExternalFilesDir(null),"${titleR}.mp4")
        context.contentResolver.openInputStream(uri)?.use { input->
            destination.outputStream().use { output->
                IOUtils.copy(input,output)
            }
        }
        return destination
    }







    @SuppressLint("SetTextI18n")
    private fun convertToAudio(filePath: String,directory: File?,context: Context){

            try {
                val f = saveToPrivate(context,uriGot!!)
                if (f!=null){
                    try {
                        val movie:Movie = MovieCreator.build(f.absolutePath)
                        val audioTracks = movie.tracks.filter { it.handler=="soun" }
                        movie.tracks = audioTracks

                        val audioMovie = Movie()
                        audioTracks.forEach{track->
                            audioMovie.addTrack(track)

                        }
                        val mp4Builder = DefaultMp4Builder()
                        val container = mp4Builder.build(audioMovie)


                        val rootFolder = directory
                        val audioFileName = "${titleR}.m4a"
                        val audioFile = File(rootFolder,audioFileName)
                        FileOutputStream(audioFile).use { fos->
                            val fc:FileChannel = fos.channel
                            container.writeContainer(fc)
                        }
                        audioFileToSave = audioFile.absolutePath

                    }catch (e:Exception){

                        e.printStackTrace()

                    }

                }



            }catch (e:Exception){


                e.printStackTrace()}












    }
    @SuppressLint("SetTextI18n")
    fun mainMan(videoFilePath: String){
        loading.visibility = View.VISIBLE
        start.visibility = View.GONE
        x.visibility = View.GONE



        GlobalScope.launch(Dispatchers.IO){
            try {

                convertToAudio(videoFilePath,toSaveTo,this@ConverterActivity)
                withContext(Dispatchers.Main){
                    if (loaded){
                        interstitialAd?.show(this@ConverterActivity)

                    }else{
                        Snackbar.make(title,"no internet connections... ",Snackbar.LENGTH_SHORT).show()
                    }

                    saveToMs(audioFileToSave!!,this@ConverterActivity)

                }


            }catch (e:Exception){
                withContext(Dispatchers.Main){
                    Snackbar.make(title,"something went wrong ",Snackbar.LENGTH_SHORT).show()

                }
            }
        }
    }

////  todo  service  check ouut
    private fun checkWhenAdsShow(){
        val prefs = getSharedPreferences("receivers",Context.MODE_PRIVATE)
        val f = prefs.getInt("on",0)

        when(f){
            1->{
                Snackbar.make(title,"connections ON click support us to reward us",Snackbar.LENGTH_SHORT).show()
                interstitialAd?.show(this@ConverterActivity)

            }
            2->{
                Snackbar.make(title,"connections are OFF click again please",Snackbar.LENGTH_SHORT).show()


            }
            else->{
                Snackbar.make(title,"connections are OFF click again please",Snackbar.LENGTH_SHORT).show()
            }
        }

    }
    @SuppressLint("SuspiciousIndentation", "SetTextI18n")
    private fun saveToMs(audio:String, context: Context){
        loading.visibility = View.VISIBLE
        val audioFile = File(audio)

        GlobalScope.launch (Dispatchers.IO){

            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.TITLE, titleR)
                put(MediaStore.Audio.Media.ALBUM,"MediaPro Converter")
                put(MediaStore.Audio.Media.DISPLAY_NAME, audioFile.name)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
                put(MediaStore.Audio.Media.IS_MUSIC,true)
                put(MediaStore.Audio.Media.DURATION,durationR2)
                put(MediaStore.Audio.Media.SIZE,audioFile.length())

                if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){

                    put(MediaStore.Audio.Media.RELATIVE_PATH,Environment.DIRECTORY_MUSIC)
                }else{
                    put(MediaStore.Audio.Media.DATA,audioFile.absolutePath)
                }
            }
            gotPath = audioFile.absolutePath
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,values)

            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                val outPut = resolver.openOutputStream(uri!!)
                val inPut = audioFile.inputStream()
                IOUtils.copy(inPut,outPut)

            }

            MediaScannerConnection.scanFile(context,
                arrayOf(audioFile.absolutePath),
                arrayOf("audio/mp4")){path,url->
                if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                    if (toSaveTo?.exists() == true){
                        toSaveTo?.delete()
                    }
                }




            }
            if (destination.exists()){
                destination.delete()
            }


            withContext(Dispatchers.Main){
                loading.visibility = View.GONE
                start.visibility = View.GONE
                to2.visibility = View.VISIBLE
                x.visibility = View.VISIBLE
                to2.text = "Audio saved successfully"
                loading.visibility = View.GONE
                if (gotPath!=null){
                    txtDuration2(durat, size,audio)

                }else{
                    Snackbar.make(title,"error mode ",Snackbar.LENGTH_SHORT).show()

                }




            }

        }








    }


    @SuppressLint("SetTextI18n")
    private fun firstDuration() {
       val size =  showSize(uriGot!!,this@ConverterActivity)
        val duration = showDurationMan(uriGot!!,this@ConverterActivity)
        durationR2 = duration
        if (size!=null&&duration!=null){
            fileDuration.text = "Duration:${formatString(duration)}"

            fileSize.text = "Size:${formatFileSize(size)}"

        }
    }
    @SuppressLint("SetTextI18n")
    private fun txtDuration2(textView: TextView, r: TextView,f:String){
        GlobalScope.launch (Dispatchers.IO){
            val toSaveUri:File = File(f)
            withContext(Dispatchers.Main){
               val size = toSaveUri.length()
                r.text = "Saved File is :${formatFileSize(size)}"
                textView.text = "Saved File is :${formatString(durationR2!!)}"


            }

        }




    }


    private fun formatString(s:Long):String{
        val h = s/3600000
        val m = (s%3600000)/60000
        val ss = ((s%3600000)%60000)/1000
        return if (h>0){
            String.format("%02d:%02d:%02d",h,m,ss)

        }else{
            String.format("%02d:%02d",m,ss)
        }



    }


    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }

    private fun setUpListeners(){
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback(){
            @SuppressLint("SetTextI18n")
            override fun onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent()
                interstitialAd =null
               Snackbar.make(title,"thanks for watching the add if you didn't click on support",Snackbar.LENGTH_SHORT).show()
                loadInitializer()
            }

        }
    }


    private fun showDurationMan(uri: Uri,context: Context):Long?{
        val projection = arrayOf(MediaStore.Video.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
            }
            it.close()
        }
        return null


    }

    private fun showSize(uri: Uri,context: Context):Long?{
        val projection = arrayOf(MediaStore.Video.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
            }
            it.close()
        }
        return null


    }
    private fun uriOriginal(filePath: String):Uri?{

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
           projection,selection,selectionArgs,null
        )
        cursor?.let{
            if (it.moveToFirst()){
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id)

           }
            cursor.close()

       }

        return  null
    }
}