package im.rightkinghts.ui.components.mentionspan;

import android.text.Selection;
import android.text.Spannable;
import android.text.style.ForegroundColorSpan;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.watcher.SpanWatcherAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.watcher.SpanWatcherAdapter;


public class MentionSpanWatcher extends SpanWatcherAdapter {

    private int selectStart = 0;
    private int selectEnd = 0;

    @Override
    public void onSpanChanged(Spannable text, Object what, int ostart, int oend, int nstart, int nend) {

        if (what == Selection.SELECTION_END && selectEnd != nstart) {
            selectEnd = nstart;
            ForegroundColorSpan spans[] = text.getSpans(nstart, nend, ForegroundColorSpan.class);
            if (spans != null && spans.length > 0) {
                ForegroundColorSpan span = spans[0];
                if (span != null) {
                    final int spanStart = text.getSpanStart(span);
                    final int spanEnd = text.getSpanEnd(span);
                    int index = Math.abs(selectEnd - spanEnd) > Math.abs(selectEnd - spanStart) ? spanStart : spanEnd;
                    Selection.setSelection(text, Selection.getSelectionStart(text), index);
                }
            }
        }

        if (what == Selection.SELECTION_START && selectStart != nstart) {
            selectStart = nstart;
            ForegroundColorSpan spans[] = text.getSpans(nstart, nend, ForegroundColorSpan.class);
            if (spans != null && spans.length > 0) {
                ForegroundColorSpan span = spans[0];
                if (span != null) {
                    final int spanStart = text.getSpanStart(span);
                    final int spanEnd = text.getSpanEnd(span);
                    int index = Math.abs(selectStart - spanEnd) > Math.abs(selectStart - spanStart) ? spanStart : spanEnd;
                    Selection.setSelection(text, index, Selection.getSelectionEnd(text));
                }
            }
        }
    }
}