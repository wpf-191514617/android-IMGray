package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method

import android.text.Spannable
import android.view.KeyEvent
import android.widget.EditText
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.KeyCodeDeleteHelper
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.NoCopySpanEditableFactory
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.SpanFactory
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.AtUserSpan
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.DataBindingSpan
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.watcher.SelectionSpanWatcher

object AtUserMethod: Method {
    override fun init(editText: EditText) {
        editText.text = null
        editText.setEditableFactory(NoCopySpanEditableFactory(
                SelectionSpanWatcher(
                        DataBindingSpan::class)))
        editText.setOnKeyListener { v, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                return@setOnKeyListener KeyCodeDeleteHelper.onDelDown(
                        (v as EditText).text)
            }
            return@setOnKeyListener false
        }
    }

    override fun newSpannable(atUserSpan: AtUserSpan): Spannable {
        return SpanFactory.newSpannable(atUserSpan.getSpannedName(), atUserSpan)
    }

}