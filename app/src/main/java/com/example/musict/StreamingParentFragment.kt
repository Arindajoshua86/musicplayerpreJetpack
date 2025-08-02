package com.example.musict

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator


class StreamingParentFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_all_recorder, container, false)
        cc(view)

        return  view
    }

    private fun cc(view: View){
        val viewPager = view.findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.recorderviewpager)
        val tabLayout = view.findViewById<TabLayout>(R.id.recordertablayout)
        viewPager.adapter = StreamingAdapter(requireActivity())
        TabLayoutMediator(tabLayout,viewPager){tab,position->

            tab.text = when(position){
                0->"Live Music"
                1->"Radios"
                2->"Tvs"
                3->"Sports"



                else->null
            }


        }.attach()

    }

}