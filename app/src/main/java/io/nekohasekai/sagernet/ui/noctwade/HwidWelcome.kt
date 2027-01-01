package io.nekohasekai.sagernet.ui.noctwade

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.nekohasekai.sagernet.databinding.NwHwidWelcomeBinding
import io.nekohasekai.sagernet.widget.noctwade.NoctwadeMotion

/** A local choice before subscription intents and system permission prompts. No device ID is read here. */
internal object HwidWelcome {
    private const val ANSWERED = "hwid_answered"
    private fun prefs(context: Context) = context.getSharedPreferences("first_start", Context.MODE_PRIVATE)

    fun pending(context: Context, enabled: Boolean) = !enabled &&
        !prefs(context).getBoolean(ANSWERED, false) &&
        !NoctwadeTheme.prefs(context).getBoolean("hwid_banner_done", false)

    fun show(activity: AppCompatActivity, onChoice: (Boolean) -> Unit, onClosed: () -> Unit) {
        val host = activity.findViewById<ViewGroup>(android.R.id.content)
        val home = host.getChildAt(0)
        val accessibility = home.importantForAccessibility
        home.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val ui = NwHwidWelcomeBinding.inflate(activity.layoutInflater, host, false)
        val root = ui.root
        val dp = activity.resources.displayMetrics.density
        val motion = NoctwadeMotion.enabled(activity)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        root.elevation = 32 * dp
        ViewCompat.setAccessibilityHeading(ui.title, true)
        ViewCompat.setAccessibilityPaneTitle(root, ui.title.text)
        host.addView(root)
        root.requestFocus()
        if (motion) {
            ui.landscape.alpha = 0f
            ui.landscape.animate().alpha(1f).setDuration(450).setInterpolator(NoctwadeMotion.soft).start()
            ui.brand.scaleX = .86f
            ui.brand.scaleY = .86f
            ui.brand.animate().scaleX(1f).scaleY(1f).setDuration(520).setInterpolator(NoctwadeMotion.soft).start()
            ui.decision.translationY = 22 * dp
            ui.decision.alpha = 0f
            ui.decision.animate().translationY(0f).alpha(1f).setStartDelay(65).setDuration(350)
                .setInterpolator(NoctwadeMotion.soft).start()
        }
        var answered = false
        fun answer(allow: Boolean) {
            if (answered) return
            answered = true
            onChoice(allow)
            prefs(activity).edit().putBoolean(ANSWERED, true).apply()
            fun finish() {
                if (activity.isFinishing || activity.isDestroyed || root.parent !== host) return
                host.removeView(root)
                home.importantForAccessibility = accessibility
                onClosed()
            }
            if (!motion) return finish()
            ui.decision.animate().cancel()
            ui.decision.animate().translationY(20 * dp).setStartDelay(0).setDuration(200).start()
            root.animate().alpha(0f).setDuration(240).setInterpolator(NoctwadeMotion.soft).withEndAction(::finish).start()
        }
        val back = activity.onBackPressedDispatcher.addCallback(activity) { answer(false) }
        root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) = back.remove()
        })
        for ((button, allow) in listOf(ui.hwidEnable to true, ui.hwidSkip to false)) {
            val shape = GradientDrawable().apply {
                cornerRadius = 20 * dp
                setColor(if (allow) 0xFFC3F79E.toInt() else 0xFF1D2C28.toInt())
                if (!allow) setStroke(dp.toInt().coerceAtLeast(1), 0xFF486054.toInt())
            }
            button.backgroundTintList = null
            button.background = RippleDrawable(ColorStateList.valueOf(0x3377AA66), shape, null)
            button.setOnClickListener { answer(allow) }
        }
    }
}
