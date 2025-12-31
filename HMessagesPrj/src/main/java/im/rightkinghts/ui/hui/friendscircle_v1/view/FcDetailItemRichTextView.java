package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;


/**
 * 朋友圈item内容文本
 */
public class FcDetailItemRichTextView extends RichTextView {
    public FcDetailItemRichTextView(Context context) {
        this(context, null);
    }

    public FcDetailItemRichTextView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FcDetailItemRichTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

    }
}
