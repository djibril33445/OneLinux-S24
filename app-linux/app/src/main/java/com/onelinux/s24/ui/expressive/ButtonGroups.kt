package com.onelinux.s24.ui.expressive

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import com.onelinux.s24.R

/** Connected button group (Material 3 Expressive): pill outer corners, 6dp inner corners, 2dp gaps, spring press. */
object ButtonGroups {

    fun segmentBackground(index: Int, count: Int): Int = when {
        count == 1 -> R.drawable.bg_segment_single
        index == 0 -> R.drawable.bg_segment_start
        index == count - 1 -> R.drawable.bg_segment_end
        else -> R.drawable.bg_segment_mid
    }

    /** Applies connected-group backgrounds, gaps and press springs to the children of [group] (already inflated). */
    fun connect(group: ViewGroup) {
        val n = group.childCount
        val gap = (2 * group.resources.displayMetrics.density).toInt()
        for (i in 0 until n) {
            val child = group.getChildAt(i)
            child.setBackgroundResource(segmentBackground(i, n))
            (child.layoutParams as? ViewGroup.MarginLayoutParams)?.let { lp ->
                lp.marginStart = if (i == 0) 0 else gap
                child.layoutParams = lp
            }
            Springs.attachPress(child, 0.9f)
        }
    }

    /** Builds selectable text segments (single selection) inside [container] and returns them. */
    fun addTextSegments(
        context: Context,
        container: LinearLayout,
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (index: Int) -> Unit,
    ): List<Button> {
        val buttons = ArrayList<Button>(labels.size)
        val gap = (2 * context.resources.displayMetrics.density).toInt()
        labels.forEachIndexed { i, label ->
            val b = Button(context, null, 0, R.style.Widget_Expressive_TextSegment).apply {
                text = label
                isSelected = i == selectedIndex
                setBackgroundResource(segmentBackground(i, labels.size))
                setOnClickListener {
                    buttons.forEachIndexed { j, other -> other.isSelected = j == i }
                    onSelect(i)
                }
            }
            Springs.attachPress(b, 0.92f)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            if (i > 0) lp.marginStart = gap
            container.addView(b, lp)
            buttons.add(b)
        }
        return buttons
    }

    fun visible(v: View, show: Boolean) { v.visibility = if (show) View.VISIBLE else View.GONE }
}
