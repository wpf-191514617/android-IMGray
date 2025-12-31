package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method

import android.text.Spannable
import android.widget.EditText
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.AtUserSpan

interface Method {
    fun init(editText: EditText)
    fun newSpannable(atUserSpan: AtUserSpan): Spannable
}