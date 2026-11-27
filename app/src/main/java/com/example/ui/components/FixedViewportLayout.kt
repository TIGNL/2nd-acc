package com.example.ui.components

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.WindowManager
import android.webkit.WebView
import android.widget.FrameLayout
import kotlin.math.roundToInt

/**
 * Keeps a WebView's CSS viewport at a fixed width regardless of the system display
 * density (Settings > Display > Display size / DPI).
 *
 * Chromium reads the device scale factor from the real display metrics
 * (Display.getRealMetrics), not from the Activity's resources, so overriding the
 * Activity density has no effect on web pages. Instead, this container measures the
 * WebView at `cssWidth * realDensity` pixels and scales it back to the available
 * size. The CSS layout width stays constant while the page still fills the screen.
 */
class FixedViewportLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    /** CSS pixels to lock the viewport to, or null to follow the system. */
    var lockedCssWidth: Float? = null
        set(value) {
            if (field != value) {
                field = value
                requestLayout()
            }
        }

    private var contentScale = 1f

    val webView: WebView? get() = getChildAt(0) as? WebView

    @Suppress("DEPRECATION")
    private fun displayDensity(): Float {
        val metrics = DisplayMetrics()
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display
        } else {
            (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        }
        display?.getRealMetrics(metrics)
        return if (metrics.density > 0f) metrics.density else resources.displayMetrics.density
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val child = getChildAt(0)

        if (child == null) {
            setMeasuredDimension(width, height)
            return
        }

        val cssWidth = lockedCssWidth
        if (cssWidth == null || width <= 0 || height <= 0) {
            contentScale = 1f
            child.measure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
            )
        } else {
            val childWidth = (cssWidth * displayDensity()).roundToInt().coerceAtLeast(1)
            contentScale = width.toFloat() / childWidth
            val childHeight = (height / contentScale).roundToInt().coerceAtLeast(1)
            child.measure(
                MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY)
            )
        }

        setMeasuredDimension(width, height)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val child = getChildAt(0) ?: return
        child.layout(0, 0, child.measuredWidth, child.measuredHeight)
        child.pivotX = 0f
        child.pivotY = 0f
        child.scaleX = contentScale
        child.scaleY = contentScale
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Density may have changed without a size change; recompute the scale.
        requestLayout()
    }
}
