package io.nekohasekai.sagernet.widget.noctwade

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout

/** AndroidX propagates dependency changes via setEnabled on every bind, including recycled rows. */
class PreferenceRow(context: Context, attrs: AttributeSet) : LinearLayout(context, attrs) {
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        // The row's own alpha belongs to RecyclerView. Dim each content block once, not every nested label.
        val opacity = if (enabled) 1f else .56f
        for (i in 0 until childCount) getChildAt(i).alpha = opacity
    }
}
