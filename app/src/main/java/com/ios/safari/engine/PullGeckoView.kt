package com.ios.safari.engine

import android.content.Context
import android.view.MotionEvent
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.PanZoomController

/** Knows whether the current touch may pull the page down to reload it. */
class PullGeckoView(context: Context, private val atTop: () -> Boolean) : GeckoView(context) {
    var canPull = false
        private set

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return super.onTouchEvent(event)
        // Assumed from the scroll position until the page answers, so the pull sees this touch start
        canPull = atTop()
        onTouchEventForDetailResult(event).accept { detail ->
            if (detail != null) canPull = canPull &&
                detail.handledResult() != PanZoomController.INPUT_RESULT_HANDLED_CONTENT &&
                detail.scrollableDirections() and PanZoomController.SCROLLABLE_FLAG_TOP == 0 &&
                detail.overscrollDirections() and PanZoomController.OVERSCROLL_FLAG_VERTICAL != 0
        }
        return true
    }
}
