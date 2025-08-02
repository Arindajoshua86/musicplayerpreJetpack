package com.example.musict

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.content.ContextCompat
import kotlin.random.Random

class MyvisualizerTwo(context: Context, attrs: AttributeSet?=null):View(context,attrs) {
    private var barDrawables :List<Drawable> = emptyList()
    private var barHeights:List<Int> = emptyList()

    init {
        val drawablesId = listOf(
            R.drawable.bar_gradient1,
            R.drawable.bar_gradient20,
            R.drawable.bar_gradient88,
            R.drawable.bar_gradient89,
            R.drawable.bar_gradient36,
            R.drawable.bar_gradient16,
            R.drawable.bar_gradient3,
            R.drawable.bar_gradient15,
            R.drawable.bar_gradient34,
            R.drawable.bar_gradient50,
            R.drawable.bar_gradient01,
            R.drawable.bar_gradient51,
            R.drawable.bar_gradient2,
            R.drawable.bar_rounded,
            R.drawable.bar_gradient101,
            R.drawable.bar_gradient102,
            R.drawable.bar_gradient103,

            R.drawable.bar_gradient
        )
        barDrawables = drawablesId.map { id->
            ContextCompat.getDrawable(context,id)!!
        }
    }

    fun updateVisualizer(byteArray: ByteArray){
        // calculate based on data
        barHeights = byteArray.map { byte->
            // convert a bye drawable
            (byte.toInt()+128)*height/256

        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val barWidth = width/barDrawables.size
        for (i in barDrawables.indices){
            val drawable = barDrawables[i]
            val barHeight = barHeights.getOrElse(i){0}
            drawable.setBounds(i*barWidth,// letft
                height-barHeight, //top
                (i+1)*barWidth, //right
                height // bottom

            )
            drawable.draw(canvas)
        }
    }
}