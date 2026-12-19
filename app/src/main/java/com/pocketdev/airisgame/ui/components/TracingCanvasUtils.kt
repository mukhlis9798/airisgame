package com.pocketdev.airisgame.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Builds a silky-smooth Path through normalized [0..1] control points mapped
 * onto a square canvas of size (w, h) using quadratic midpoint smoothing.
 */
fun buildSmoothStrokePath(
    points: List<Offset>,
    w: Float,
    h: Float
): Path {
    val path = Path()
    if (points.isEmpty()) return path
    val p0 = Offset(points[0].x * w, points[0].y * h)
    path.moveTo(p0.x, p0.y)
    if (points.size == 1) return path
    if (points.size == 2) {
        path.lineTo(points[1].x * w, points[1].y * h)
        return path
    }
    for (i in 1 until points.size - 1) {
        val curr = Offset(points[i].x * w, points[i].y * h)
        val next = Offset(points[i + 1].x * w, points[i + 1].y * h)
        val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
        path.quadraticBezierTo(curr.x, curr.y, mid.x, mid.y)
    }
    val last = Offset(points.last().x * w, points.last().y * h)
    path.lineTo(last.x, last.y)
    return path
}

/**
 * Builds a silky-smooth screen-space Path for live toddler finger strokes.
 */
fun buildSmoothLivePath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    if (points.size == 2) {
        path.lineTo(points[1].x, points[1].y)
        return path
    }
    for (i in 1 until points.size - 1) {
        val curr = points[i]
        val next = points[i + 1]
        val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
        path.quadraticBezierTo(curr.x, curr.y, mid.x, mid.y)
    }
    path.lineTo(points.last().x, points.last().y)
    return path
}

/**
 * Builds a small chevron arrow path pointing along the direction (from -> to).
 */
fun buildArrowPath(from: Offset, to: Offset, size: Float): Path {
    val angle = atan2(to.y - from.y, to.x - from.x)
    val leftAngle = angle + (PI * 0.78).toFloat()
    val rightAngle = angle - (PI * 0.78).toFloat()
    return Path().apply {
        moveTo(to.x + cos(leftAngle) * size, to.y + sin(leftAngle) * size)
        lineTo(to.x, to.y)
        lineTo(to.x + cos(rightAngle) * size, to.y + sin(rightAngle) * size)
    }
}

/**
 * Resamples a list of points uniformly into [targetCount] points for super smooth
 * sequential progress tracking along any curve.
 */
fun sampleEllipse(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    startDeg: Float = -90f,
    sweepDeg: Float = 360f,
    steps: Int = 24
): List<Offset> {
    return (0..steps).map { i ->
        val t = i.toFloat() / steps
        val rad = Math.toRadians((startDeg + sweepDeg * t).toDouble())
        Offset(
            x = (cx + cos(rad) * rx).toFloat(),
            y = (cy + sin(rad) * ry).toFloat()
        )
    }
}

fun sampleSegment(from: Offset, to: Offset, steps: Int = 10): List<Offset> {
    return (0..steps).map { i ->
        val t = i.toFloat() / steps
        Offset(
            x = from.x + (to.x - from.x) * t,
            y = from.y + (to.y - from.y) * t
        )
    }
}

fun sampleCubic(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    steps: Int = 14
): List<Offset> {
    return (0..steps).map { i ->
        val t = i.toFloat() / steps
        val mt = 1f - t
        Offset(
            x = mt * mt * mt * p0.x + 3 * mt * mt * t * p1.x + 3 * mt * t * t * p2.x + t * t * t * p3.x,
            y = mt * mt * mt * p0.y + 3 * mt * mt * t * p1.y + 3 * mt * t * t * p2.y + t * t * t * p3.y
        )
    }
}

/**
 * Subdivides a sparse polyline so touch progress fills smoothly segment by segment.
 */
fun densifyStroke(raw: List<Offset>, minStepsPerSeg: Int = 4): List<Offset> {
    if (raw.size <= 1) return raw
    val out = ArrayList<Offset>()
    for (i in 0 until raw.lastIndex) {
        val a = raw[i]
        val b = raw[i + 1]
        for (s in 0 until minStepsPerSeg) {
            val t = s.toFloat() / minStepsPerSeg
            out.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
        }
    }
    out.add(raw.last())
    return out
}
