package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.watcher

import android.text.Spannable
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.DirtySpan

class DirtySpanWatcher(private val removePredicate: (Any) -> Boolean) : SpanWatcherAdapter() {

    override fun onSpanChanged(text: Spannable, what: Any, ostart: Int, oend: Int, nstart: Int,
                               nend: Int) {
        if (what is DirtySpan && what.isDirty(text)) {
            val spanStart = text.getSpanStart(what)
            val spanEnd = text.getSpanEnd(what)
            text.getSpans(spanStart, spanEnd, Any::class.java).filter {
                removePredicate.invoke(it)
            }.forEach {
                text.removeSpan(it)
            }
        }
    }
}