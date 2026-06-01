package com.example.wheelspinner

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.animation.doOnEnd
import kotlin.math.min
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class WheelView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var items = mutableListOf<String>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private var rotationAngle = 0f

    fun setItems(newItems: MutableList<String>) {
        items = newItems
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (items.isEmpty()) return

        val size = min(width, height)
        val radius = size / 2f
        val sweepAngle = 360f / items.size

        val rect = RectF(
            width / 2f - radius,
            height / 2f - radius,
            width / 2f + radius,
            height / 2f + radius
        )

        canvas.save()
        canvas.rotate(rotationAngle, width / 2f, height / 2f)

        for (i in items.indices) {

            // kolor
            paint.color = if (i % 2 == 0)
                Color.parseColor("#690d0b")
            else
                Color.parseColor("#e91815")

            // the slice thing
            canvas.drawArc(rect, i * sweepAngle, sweepAngle, true, paint)

            // outlien
            canvas.drawArc(rect, i * sweepAngle, sweepAngle, true, outlinePaint)

            // text angel
            val angleDeg = i * sweepAngle + sweepAngle / 2
            val angleRad = Math.toRadians(angleDeg.toDouble())

            val textX = (width / 2 + radius / 1.5 * cos(angleRad)).toFloat()
            val textY = (height / 2 + radius / 1.5 * sin(angleRad)).toFloat()

            val text = items[i]

            // text size
            val maxTextWidth = radius / 1.8f

            var textSize = radius / 6f  // size relative to wheel
            textPaint.textSize = textSize

            while (textPaint.measureText(text) > maxTextWidth && textSize > 10f) {
                textSize -= 2f
                textPaint.textSize = textSize
            }

            // vert centeting
            val bounds = Rect()
            textPaint.getTextBounds(text, 0, text.length, bounds)
            val textYAdjusted = textY + bounds.height() / 2

            // text ro-ta-te
            canvas.save()
            canvas.rotate(angleDeg.toFloat(), textX, textY)

            canvas.drawText(text, textX, textYAdjusted, textPaint)

            canvas.restore()
        }

        canvas.restore()
    }

    fun spin(onFinished: (selectedIndex: Int) -> Unit) {

        if (items.size < 2) return

        val randomIndex = Random.nextInt(items.size)
        val sweepAngle = 360f / items.size

        val targetAngle =
            360 * 5 + (360 - (randomIndex * sweepAngle + sweepAngle / 2))

        val animator =
            ValueAnimator.ofFloat(rotationAngle, rotationAngle + targetAngle)

        animator.duration = 3000

        animator.addUpdateListener {
            rotationAngle = it.animatedValue as Float
            invalidate()
        }

        animator.doOnEnd {
            onFinished(randomIndex)
        }

        animator.start()
    }
}