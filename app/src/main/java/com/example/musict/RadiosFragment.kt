package com.example.musict

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup



class RadiosFragment : Fragment() {
    private var ugandaDJs = "https://stream.zeno.fm/muzrp86994zuv"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {


        val view =  inflater.inflate(R.layout.fragment_radios, container, false)


        return view
    }

}












