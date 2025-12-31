package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method

import android.text.Spannable
import android.widget.EditText
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.AtUserSpan

class MethodContext: Method {
    var method: Method? = null
    override fun init(editText: EditText) {
        method?.init(editText)
    }

    override fun newSpannable(atUserSpan: AtUserSpan): Spannable {
        return method?.newSpannable(atUserSpan) ?: throw NullPointerException("method: null")
    }

}