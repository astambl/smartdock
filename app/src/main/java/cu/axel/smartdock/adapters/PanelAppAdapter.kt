package cu.axel.smartdock.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cu.axel.smartdock.models.DockApp
import cu.axel.smartdock.utils.OnSwipeListener.Direction
import cu.axel.smartdock.utils.Utils
import kotlin.math.abs

/**
 * Apps shown in a folder or the » overflow panel: icon with name. Tap, long-press and
 * the same swipes as dock icons.
 */
class PanelAppAdapter(
    private val context: Context,
    private val apps: List<DockApp>,
    private val textColor: Int,
    private val downSwipeDp: Int,
    private val listener: Listener
) : RecyclerView.Adapter<PanelAppAdapter.Holder>() {

    interface Listener {
        fun onPanelAppClicked(app: DockApp, view: View)
        fun onPanelAppLongClicked(app: DockApp, view: View)
        fun onPanelAppSwiped(app: DockApp, direction: Direction): Boolean
    }

    class Holder(view: View, val icon: ImageView, val label: TextView, val indicator: View) :
        RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val pad = Utils.dpToPx(context, 6)
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad, pad, pad, pad)
            layoutParams = ViewGroup.LayoutParams(Utils.dpToPx(context, 76), ViewGroup.LayoutParams.WRAP_CONTENT)
            isClickable = true
            isLongClickable = true
        }
        val size = Utils.dpToPx(context, 44)
        val icon = ImageView(context).apply { layoutParams = LinearLayout.LayoutParams(size, size) }
        val label = TextView(context).apply {
            textSize = 11f
            setTextColor(textColor)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = Utils.dpToPx(context, 4) }
        }
        val indicator = View(context).apply {
            setBackgroundColor(textColor)
            layoutParams = LinearLayout.LayoutParams(Utils.dpToPx(context, 8), Utils.dpToPx(context, 3))
                .apply { topMargin = Utils.dpToPx(context, 2) }
        }
        layout.addView(icon)
        layout.addView(label)
        layout.addView(indicator)
        return Holder(layout, icon, label, indicator)
    }

    override fun getItemCount() = apps.size

    @SuppressLint("ClickableViewAccessibility")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = apps[position]
        holder.icon.setImageDrawable(app.icon)
        holder.label.text = app.name
        holder.indicator.alpha = if (app.tasks.isNotEmpty()) 1f else 0f
        val view = holder.itemView
        view.setOnClickListener { listener.onPanelAppClicked(app, it) }
        view.setOnLongClickListener {
            listener.onPanelAppLongClicked(app, it)
            true
        }
        val threshold = Utils.dpToPx(context, 30)
        val downThreshold = Utils.dpToPx(context, downSwipeDp)
        var downX = 0f
        var downY = 0f
        var swiped = false
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    swiped = false
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                }

                MotionEvent.ACTION_MOVE -> {
                    if (swiped) return@setOnTouchListener true
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    val direction = if (abs(dx) > abs(dy)) {
                        if (abs(dx) > threshold) (if (dx > 0) Direction.RIGHT else Direction.LEFT) else null
                    } else if (dy < 0 && -dy > threshold) Direction.UP
                    else if (dy > 0 && dy > downThreshold) Direction.DOWN
                    else null
                    if (direction != null) {
                        swiped = true
                        v.cancelLongPress()
                        v.isPressed = false
                        listener.onPanelAppSwiped(app, direction)
                        return@setOnTouchListener true
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (swiped) {
                    swiped = false
                    return@setOnTouchListener true
                }
            }
            false
        }
    }
}
