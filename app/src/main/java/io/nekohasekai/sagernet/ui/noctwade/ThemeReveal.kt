package io.nekohasekai.sagernet.ui.noctwade

import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Canvas
import android.graphics.Path
import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.core.animation.doOnEnd
import io.nekohasekai.sagernet.widget.noctwade.NoctwadeMotion
import kotlin.math.hypot
import kotlin.math.max

/**
 * A new colour theme or light/dark spreads out from the control that was tapped: before the screen is recreated a
 * picture of the old look is kept; the recreated screen shows it on top and opens a growing circle in it, so the new
 * look appears from that point in all directions.
 *
 * One circle at a time: choices made while it runs never start a second circle over the first. Going back to the
 * look the circle is leaving runs it backwards (it closes again); any other choice waits and is shown, with its own
 * circle, as soon as this one has finished ([onSettled]).
 */
internal object ThemeReveal {
    private var snapshot: Bitmap? = null
    private var centreX = 0f
    private var centreY = 0f
    /** The circle starts as large as the tapped control, so the change shows on the very first frame. */
    private var startRadius = 0f

    /** The look in the picture (the one being left), as the settings screen describes it. */
    private var snapshotKey: String? = null
    private var leaving: String? = null
    private var capturing = false
    private var running: ValueAnimator? = null
    private var overlay: Overlay? = null
    private var reversing = false
    private var remembered: Pair<Float, Float>? = null

    /** Called on the main thread when a circle has fully opened, so a choice made meanwhile can be shown. */
    var onSettled: (() -> Unit)? = null

    /** A circle is being prepared, opening or closing: a new choice must not start another one. */
    val busy: Boolean
        get() = capturing || running != null || reversing

    /** The look the running circle is leaving, or null. */
    val leavingKey: String?
        get() = if (running != null && !reversing) leaving else null

    /** Where the next circle should start from when its control is gone by then (the screen was recreated). */
    fun remember(origin: View?) {
        if (origin == null || !origin.isAttachedToWindow) return
        val root = origin.rootView
        val rootAt = IntArray(2).also { root.getLocationInWindow(it) }
        val at = IntArray(2).also { origin.getLocationInWindow(it) }
        remembered = (at[0] - rootAt[0] + origin.width / 2f) to (at[1] - rootAt[1] + origin.height / 2f)
    }

    /**
     * The old look with a round hole in it. Drawn as one anti-aliased path filled with the old picture (a clip has a
     * jagged edge), with a thin glowing ring in the new accent colour at the edge so the eye follows the change.
     */
    private class Overlay(context: android.content.Context, val old: Bitmap, val cx: Float, val cy: Float, accent: Int) : View(context) {
        var radius = 0f
        /** 0..1 along the circle's way: the ring fades out as it reaches the edges of the screen. */
        var progress = 0f
        private val hole = Path().apply { fillType = Path.FillType.EVEN_ODD }
        private val picture =
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                shader = BitmapShader(old, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            }
        private val density = context.resources.displayMetrics.density
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
        }

        override fun onDraw(canvas: Canvas) {
            hole.rewind()
            hole.addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
            if (radius > 0f) hole.addCircle(cx, cy, radius, Path.Direction.CW)
            canvas.drawPath(hole, picture)
            if (radius <= 0f) return
            val fade = (1f - progress).coerceIn(0f, 1f)
            // A soft halo, then the crisp line.
            ring.strokeWidth = 10 * density
            ring.alpha = (46 * fade).toInt()
            canvas.drawCircle(cx, cy, radius + 3 * density, ring)
            ring.strokeWidth = 2 * density
            ring.alpha = (210 * fade).toInt()
            canvas.drawCircle(cx, cy, radius, ring)
        }
    }

    /** Quick off the mark, gentle at the end: the new look is there at once and settles softly. */
    private val opening = android.view.animation.PathInterpolator(.2f, 0f, 0f, 1f)

    /**
     * Closes the running circle again, back to the look it was leaving, then runs [then] (which recreates the screen
     * in that look under the closed picture). False when there is no circle to close.
     */
    fun reverse(then: () -> Unit): Boolean {
        val anim = running ?: return false
        val view = overlay ?: return false
        if (reversing) return true
        reversing = true
        anim.removeAllListeners()
        anim.cancel()
        running = null
        val from = view.radius
        val full = (view.parent as? View)?.let { hypot(it.width.toFloat(), it.height.toFloat()) } ?: from
        ValueAnimator.ofFloat(from, 0f).apply {
            duration = (160 + 280 * (from / maxOf(1f, full))).toLong()
            interpolator = NoctwadeMotion.soft
            addUpdateListener {
                view.radius = it.animatedValue as Float
                view.progress = 1f - view.radius / maxOf(1f, full)
                view.invalidate()
            }
            doOnEnd {
                reversing = false
                leaving = null
                then()
            }
            start()
        }
        return true
    }

    /**
     * Remembers the current look, then runs [then] (the recreate); [origin] is where the change starts (the screen
     * centre when null). The picture is copied from the screen by the GPU (PixelCopy, about one frame): drawing the
     * whole window again in software used to hold the switch up noticeably.
     */
    fun capture(activity: Activity, origin: View?, key: String, proceed: () -> Unit) {
        snapshot?.recycle()
        snapshot = null
        snapshotKey = key
        val root = activity.window?.decorView
        if (!NoctwadeMotion.enabled(activity) || root == null || root.width <= 0 || root.height <= 0) return proceed()
        centre(root, origin)
        val bitmap = runCatching { Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888) }.getOrNull() ?: return proceed()
        capturing = true
        val then = {
            capturing = false
            proceed()
        }
        fun software() {
            snapshot = runCatching { bitmap.also { root.draw(Canvas(it)) } }.getOrNull()
            then()
        }
        if (Build.VERSION.SDK_INT < 26) return software()
        var done = false
        val result =
            runCatching {
                android.view.PixelCopy.request(
                    activity.window,
                    bitmap,
                    { code ->
                        if (done) return@request
                        done = true
                        if (code == android.view.PixelCopy.SUCCESS) {
                            snapshot = bitmap
                            then()
                        } else software()
                    },
                    android.os.Handler(android.os.Looper.getMainLooper()),
                )
            }
        if (result.isFailure && !done) {
            done = true
            software()
            return
        }
        // Never wait on the copy for long: the switch itself matters more than the animation.
        root.postDelayed(
            {
                if (!done) {
                    done = true
                    software()
                }
            },
            250,
        )
    }

    private fun centre(root: View, origin: View?) {
        val rootAt = IntArray(2).also { root.getLocationInWindow(it) }
        val kept = remembered
        remembered = null
        startRadius = 24 * root.resources.displayMetrics.density
        if (origin != null && origin.isAttachedToWindow) {
            val at = IntArray(2).also { origin.getLocationInWindow(it) }
            centreX = (at[0] - rootAt[0] + origin.width / 2f)
            centreY = (at[1] - rootAt[1] + origin.height / 2f)
            startRadius = maxOf(startRadius, minOf(origin.width, origin.height) / 2f)
        } else if (kept != null) {
            centreX = kept.first
            centreY = kept.second
        } else {
            centreX = root.width / 2f
            centreY = root.height / 2f
        }
    }

    /** Called by the recreated activity: plays the reveal over its new content, once. */
    fun play(activity: Activity) {
        val old = snapshot ?: return
        snapshot = null
        val decor = activity.window?.decorView as? ViewGroup ?: return old.recycle()
        val view = Overlay(activity, old, centreX, centreY, NoctwadeTheme.accent(activity))
        view.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        decor.addView(view, ViewGroup.LayoutParams(-1, -1))
        overlay = view
        leaving = snapshotKey
        reversing = false
        fun far(): Float {
            val cx = view.cx
            val cy = view.cy
            return max(hypot(cx, cy), max(hypot(decor.width - cx, cy), max(hypot(cx, decor.height - cy), hypot(decor.width - cx, decor.height - cy))))
        }
        // Taken at once, so a choice made before the first frame already sees a circle running.
        val anim =
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 520
                interpolator = opening
                val from = startRadius
                addUpdateListener {
                    val t = it.animatedValue as Float
                    view.progress = t
                    view.radius = from + t * (far() - from)
                    view.invalidate()
                }
                doOnEnd {
                    decor.removeView(view)
                    old.recycle()
                    if (overlay === view) overlay = null
                    running = null
                    leaving = null
                    onSettled?.invoke()
                }
            }
        running = anim
        // The overlay already covers the first frame with the old picture, so nothing blinks; the circle starts on the
        // frame after it, when the new screen has been laid out and drawn once (no jump in the first steps).
        view.radius = startRadius
        view.post { if (running === anim) anim.start() }
        // Never stay "busy" when the screen went away before the circle could start.
        decor.postDelayed(
            {
                if (running === anim && !anim.isStarted) {
                    decor.removeView(view)
                    if (overlay === view) overlay = null
                    running = null
                    leaving = null
                }
            },
            1500,
        )
    }
}
