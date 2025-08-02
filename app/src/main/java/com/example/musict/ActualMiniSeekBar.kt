package com.example.musict

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet


class ActualMiniSeekBar(context: Context, attr: AttributeSet?=null)
    :androidx.appcompat.widget.AppCompatSeekBar(context,attr,0){
        private val paint = Paint()
      private val thumbRadius = 0f
    private val trackColor =  Color.parseColor("#253D7CAE")
    private val progressColor =Color.parseColor("#B8BBBF")
    private val thumbCursor = Color.parseColor("#B8BBBF")
    private val trackHeight = 9f

    init {

        thumb = null
    }

    // progress
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val width = width.toFloat()
        val height = height.toFloat()
        val centerY = height/2
        val progressRatio = progress.toFloat()/max.toFloat()
        // position of thumb
        val thumbX = progressRatio*width
        // bg
        paint.color = trackColor
        paint.strokeWidth = trackHeight
        canvas.drawLine(0f,centerY,width,centerY,paint)
        // progress
        paint.color = progressColor

        canvas.drawLine(0f,centerY,thumbX,centerY,paint)
        //thumb
        paint.color = thumbCursor
        paint.style = Paint.Style.FILL
        canvas.drawCircle(thumbX,centerY,thumbRadius,paint)

        // thumb border
        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(thumbX,centerY,thumbRadius,paint)

    }
}