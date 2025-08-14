package com.aichat.chabot.aiassistant.commonclass

import android.content.Context
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader

import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import android.graphics.Canvas
import drama.shortseries.novelshort.moviesapp.R

class GradientTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private val gradientStartColor = ContextCompat.getColor(context, R.color.gradient_end)
    private val gradientEndColor = ContextCompat.getColor(context, R.color.gradient_start)
    private val strokePaint = Paint()

    override fun onDraw(canvas: Canvas) {
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = 5f
        val paint = paint
        val textWidth = paint.measureText(text.toString())
        val x = (width - textWidth) / 2
        val y = height / 2

        val shader = LinearGradient(
            0f, 0f, textWidth, 0f,
            intArrayOf(gradientStartColor, gradientEndColor),
            null,
            Shader.TileMode.CLAMP
        )

        paint.shader = shader
        super.onDraw(canvas)
    }
}
