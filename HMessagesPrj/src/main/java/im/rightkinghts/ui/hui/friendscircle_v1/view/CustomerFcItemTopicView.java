package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import im.rightkinghts.ui.components.ColorTextView;

/**
 * 朋友圈item话题内容
 */
public class CustomerFcItemTopicView extends ColorTextView {
    public CustomerFcItemTopicView(Context context) {
        this(context, null);
    }

    public CustomerFcItemTopicView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CustomerFcItemTopicView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

    }
}
