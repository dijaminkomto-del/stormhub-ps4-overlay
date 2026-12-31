package com.stormhub.ps4

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.min

class AnalogStickView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var onMove: ((x: Float, y: Float) -> Unit)? = null

    private var knobX = 0f
    private var knobY = 0f
    private var isTouching = false

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 25, 30, 42)
        style = Paint.Style.FILL
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 120, 180, 255)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(225, 58, 123, 213)
        style = Paint.Style.FILL
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (!isTouching) {
            knobX = w / 2f
            knobY = h / 2f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val outerRadius = min(cx, cy) * 0.88f
        val knobRadius = outerRadius * 0.36f

        canvas.drawCircle(cx, cy, outerRadius, basePaint)
        canvas.drawCircle(cx, cy, outerRadius, ringPaint)
        canvas.drawCircle(knobX, knobY, knobRadius, knobPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val cx = width / 2f
        val cy = height / 2f
        val maxOffset = min(cx, cy) * 0.54f

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                isTouching = true
                val dx = event.x - cx
                val dy = event.y - cy
                val dist = hypot(dx, dy)

                if (dist > maxOffset && dist > 0f) {
                    val ratio = maxOffset / dist
                    knobX = cx + dx * ratio
                    knobY = cy + dy * ratio
                } else {
                    knobX = event.x
                    knobY = event.y
                }

                val normX = ((knobX - cx) / maxOffset).coerceIn(-1f, 1f)
                val normY = ((knobY - cy) / maxOffset).coerceIn(-1f, 1f)
                onMove?.invoke(normX, normY)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isTouching = false
                knobX = cx
                knobY = cy
                onMove?.invoke(0f, 0f)
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
