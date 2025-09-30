package com.wellnest.app

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0f
    private var progressColor = Color.BLUE
    private var progressBackgroundColor = Color.LTGRAY
    private var progressWidth = 8f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()

    init {
        // Load attributes
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CircularProgressView, defStyleAttr, 0)
        
        try {
            progress = typedArray.getFloat(R.styleable.CircularProgressView_progress, 0f)
            progressWidth = typedArray.getDimension(R.styleable.CircularProgressView_progressWidth, 8f)
            progressColor = typedArray.getColor(R.styleable.CircularProgressView_progressColor, 
                ContextCompat.getColor(context, R.color.primary_color))
            progressBackgroundColor = typedArray.getColor(R.styleable.CircularProgressView_progressBackgroundColor, 
                ContextCompat.getColor(context, R.color.light_gray))
        } finally {
            typedArray.recycle()
        }
    }

    fun setProgress(progress: Float) {
        this.progress = progress.coerceIn(0f, 100f)
        invalidate()
    }

    fun setProgressColor(color: Int) {
        progressColor = color
        invalidate()
    }

    fun setProgressBackgroundColor(color: Int) {
        progressBackgroundColor = color
        invalidate()
    }

    fun setProgressWidth(width: Float) {
        progressWidth = width
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (minOf(width, height) - progressWidth) / 2f

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // Draw background circle
        backgroundPaint.color = progressBackgroundColor
        backgroundPaint.style = Paint.Style.STROKE
        backgroundPaint.strokeWidth = progressWidth
        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)

        // Draw progress arc
        paint.color = progressColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = progressWidth
        paint.strokeCap = Paint.Cap.ROUND

        val sweepAngle = (progress / 100f) * 360f
        canvas.drawArc(rectF, -90f, sweepAngle, false, paint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = minOf(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec)
        )
        setMeasuredDimension(size, size)
    }
}
