package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span

import android.text.Spannable

interface DirtySpan {
    fun isDirty(text: Spannable): Boolean
}