package com.example.musict

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import kotlin.math.abs

class SwipeGestureListener(
    context: Context,
    private val listener: OnSwipeListener
) {
    interface OnSwipeListener {
        fun onMoveUp(distance: Float)
        fun onMoveDown(distance: Float)
        fun onMoveLeft(distance: Float)
        fun onMoveRight(distance: Float)
        fun onMoveUpLeft(distanceX: Float, distanceY: Float)
        fun onMoveUpRight(distanceX: Float, distanceY: Float)
        fun onMoveDownLeft(distanceX: Float, distanceY: Float)
        fun onMoveDownRight(distanceX: Float, distanceY: Float)
    }

    private var startX = 0f
    private var startY = 0f

    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                val diffX = event.x - startX
                val diffY = event.y - startY

                if (abs(diffX) > abs(diffY)) {
                    // Horizontal movement
                    if (diffX > 0) listener.onMoveRight(diffX)
                    else listener.onMoveLeft(abs(diffX))
                } else {
                    // Vertical movement
                    if (diffY < 0) listener.onMoveUp(abs(diffY))
                    else listener.onMoveDown(diffY)
                }

                // Diagonal movements
                if (diffX < 0 && diffY < 0) listener.onMoveUpLeft(abs(diffX), abs(diffY))
                if (diffX > 0 && diffY < 0) listener.onMoveUpRight(abs(diffX), abs(diffY))
                if (diffX < 0 && diffY > 0) listener.onMoveDownLeft(abs(diffX), abs(diffY))
                if (diffX > 0 && diffY > 0) listener.onMoveDownRight(abs(diffX), abs(diffY))
            }
        }
        return true
    }
}
