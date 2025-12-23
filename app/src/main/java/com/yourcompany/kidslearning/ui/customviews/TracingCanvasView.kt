package com.yourcompany.kidslearning.ui.customviews

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.sqrt

class TracingCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // --- Paint and Paths ---
    private val drawPath = Path()
    private val targetPath = Path()
    private val targetPathMeasure = PathMeasure()

    // Define Feedback Colors
    private val COLOR_DRAWING_VALID = Color.BLUE
    private val COLOR_DRAWING_ERROR = Color.RED
    private val COLOR_DRAWING_COMPLETE = Color.parseColor("#4CAF50") // Green

    private val userPaint = Paint().apply {
        color = COLOR_DRAWING_VALID // Start with valid color
        isAntiAlias = true
        strokeWidth = 20f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val targetPaint = Paint().apply {
        color = Color.GRAY
        isAntiAlias = true
        strokeWidth = 30f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    // --- Tracing State ---
    private var totalDrawnPoints = 0
    private var totalTargetPathLength = 0f
    private val TOUCH_TOLERANCE = 80f
    private val drawnPaths = mutableListOf<Path>()
    private val undoPaths = mutableListOf<Path>()

    private var pathPoints: List<FloatArray> = emptyList()
    private val PATH_STEPS = 50

    var onLetterCompleted: (() -> Unit)? = null

    private val pos = floatArrayOf(0f, 0f)
    private val tan = floatArrayOf(0f, 0f)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawPath(targetPath, targetPaint)
        
        // Draw all paths
        for (path in drawnPaths) {
            canvas.drawPath(path, userPaint)
        }
        canvas.drawPath(drawPath, userPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                drawPath.moveTo(x, y)
                userPaint.color = COLOR_DRAWING_VALID
                if (isNearTargetPath(x, y)) {
                    totalDrawnPoints++
                }
            }
            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(x, y)
                if (isNearTargetPath(x, y)) {
                    totalDrawnPoints++
                }
            }
            MotionEvent.ACTION_UP -> {
                // Save current path and start new one
                if (!drawPath.isEmpty) {
                    drawnPaths.add(Path(drawPath))
                    undoPaths.clear() // Clear redo stack when new stroke is added
                    drawPath.reset()
                }
                
                // Check if enough drawing is done
                if (checkCompletion()) {
                    userPaint.color = COLOR_DRAWING_COMPLETE
                    onLetterCompleted?.invoke()
                }
            }
            else -> return false
        }
        invalidate()
        return true
    }

    // --- Public Methods ---

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
    }

    fun setLetterToTrace(tracingPoints: List<List<Float>>) {
        clearCanvas()
        targetPath.reset()

        val scaleX = width / 100f
        val scaleY = height / 100f

        if (tracingPoints.isNotEmpty()) {
            val startPoint = tracingPoints.first()
            targetPath.moveTo(startPoint[0] * scaleX, startPoint[1] * scaleY)

            tracingPoints.drop(1).forEach { point ->
                targetPath.lineTo(point[0] * scaleX, point[1] * scaleY)
            }
        }

        targetPathMeasure.setPath(targetPath, false)

        totalTargetPathLength = targetPathMeasure.length

        val pathLength = totalTargetPathLength
        val newPathPoints = mutableListOf<FloatArray>()

        if (pathLength > 0) {
            val stepSize = pathLength / PATH_STEPS
            for (i in 0..PATH_STEPS) {
                val distance = stepSize * i.toFloat()
                targetPathMeasure.getPosTan(distance, pos, tan)
                newPathPoints.add(pos.clone())
            }
        }
        pathPoints = newPathPoints

        invalidate()
    }

    fun setLetter(letter: com.yourcompany.kidslearning.data.model.Letter) {
        setLetterToTrace(letter.tracingPoints)
    }

    fun clearCanvas() {
        drawPath.reset()
        drawnPaths.clear()
        undoPaths.clear()
        totalDrawnPoints = 0
        totalTargetPathLength = 0f
        userPaint.color = COLOR_DRAWING_VALID
        invalidate()
    }
    
    fun clear() {
        clearCanvas()
    }
    
    fun undo() {
        if (drawnPaths.isNotEmpty()) {
            val lastPath = drawnPaths.removeLastOrNull()
            lastPath?.let {
                undoPaths.add(it)
                invalidate()
            }
        }
    }
    
    fun redo() {
        if (undoPaths.isNotEmpty()) {
            val pathToRestore = undoPaths.removeLastOrNull()
            pathToRestore?.let {
                drawnPaths.add(it)
                invalidate()
            }
        }
    }

    // --- Validation Logic Implementation ---

    private fun isNearTargetPath(x: Float, y: Float): Boolean {
        if (pathPoints.isEmpty()) return true

        var minDistance = Float.MAX_VALUE

        for (point in pathPoints) {
            val dx = x - point[0]
            val dy = y - point[1]
            val currentDistance = sqrt(dx * dx + dy * dy)

            if (currentDistance < minDistance) {
                minDistance = currentDistance
            }
        }

        return minDistance < TOUCH_TOLERANCE
    }

    private fun checkCompletion(): Boolean {
        val coverageThreshold = PATH_STEPS * 0.40f
        return totalDrawnPoints > coverageThreshold
    }
}