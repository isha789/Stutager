package cat.ishawaheed.stutager

import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup

/** Evita que les barres del sistema i el teclat tapin el contingut. */
fun AppCompatActivity.applySystemBarInsets() {
    enableEdgeToEdge()
    val root = findViewById<View>(android.R.id.content)
    val left = root.paddingLeft
    val top = root.paddingTop
    val right = root.paddingRight
    val bottom = root.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
        val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
        view.setPadding(left + safe.left, top + safe.top, right + safe.right, bottom + safe.bottom)
        insets
    }
}

/** Permet que les etiquetes dels botons ocupin diverses línies quan s’amplia el text. */
fun MaterialButtonToggleGroup.allowLabelWrapping() {
    for (i in 0 until childCount) {
        (getChildAt(i) as? MaterialButton)?.apply {
            isSingleLine = false
            maxLines = 3
            ellipsize = null
            if (resources.configuration.fontScale >= 1.5f) {
                val inset = (8 * resources.displayMetrics.density).toInt()
                setPaddingRelative(paddingStart.coerceAtMost(inset), paddingTop,
                    paddingEnd.coerceAtMost(inset), paddingBottom)
            }
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        }
    }
}
