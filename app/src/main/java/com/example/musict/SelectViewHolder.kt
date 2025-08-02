package com.example.musict

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SelectViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val countryName = item.findViewById<TextView>(R.id.selectname)!!
    val parent = item.findViewById<LinearLayout>(R.id.selectparent)!!
}