package com.example.musict

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import androidx.core.content.res.ResourcesCompat

class MyTextviewDrawable(
    private val context: Context,
    private val text:String,
    private val textSize:Float,
    private val textColor:Int,
    private val bg:Int
):Drawable() {

    private val paint = Paint().apply {
        color = textColor
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
        typeface = ResourcesCompat.getFont(context,R.font.nerk)
        this.textSize = this@MyTextviewDrawable.textSize
    }

    override fun draw(canvas: Canvas) {
       val bounds = bounds
        val centerX = bounds.centerX().toFloat()
        val centerY = bounds.centerY().toFloat()

        // bg
        val bgPaint = Paint().apply {
            color = bg
            style = Paint.Style.FILL

        }
        canvas.drawRect(bounds,bgPaint)


        // text
        val yPos = centerY-(paint.descent()+paint.ascent())/2
        canvas.drawText(text,centerX,yPos,paint)


    }

    override fun setAlpha(alpha: Int) {
       paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
       paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java",
        ReplaceWith("PixelFormat.TRANSLUCENT", "android.graphics.PixelFormat")
    )
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}