package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span

import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan

data class AtUserSpan(val userID: Int, var nickName: String, var userName: String?, var showName: String, var accessHash: Long) : DataBindingSpan, DirtySpan {

    fun getSpannedName(): Spannable {
        return SpannableString(showName).apply {
            setSpan(ForegroundColorSpan(Color.parseColor("#5080B5")), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    override fun isDirty(text: Spannable): Boolean {
        val spanStart = text.getSpanStart(this)
        val spanEnd = text.getSpanEnd(this)
        return spanStart >= 0 && spanEnd >= 0 && text.substring(spanStart, spanEnd) != showName
    }

    override fun toString(): String {
        return "User(userID=$userID, nickName='$nickName', userName='$userName', showName='$showName', accessHash=$accessHash)"
    }


}