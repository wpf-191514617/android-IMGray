package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @version 1.0
 * @create-date 2019/10/21 16:17
 * @description 提示使用的item
 */
public class SectionCell extends FrameLayout {

    private TextView textView;
    private TextView righTextView;

    public SectionCell(Context context) {
        super(context);

        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        textView = new TextView(getContext());
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        textView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        textView.setTextColor(Theme.getColor(Theme.key_graySectionText));
        textView.setGravity((LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT) | Gravity.CENTER_VERTICAL);
        addView(textView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT) | Gravity.TOP, 16, 0, 16, 0));

        righTextView = new TextView(getContext());
        righTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        righTextView.setTextColor(Theme.getColor(Theme.key_graySectionText));
        righTextView.setGravity((LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.CENTER_VERTICAL);
        addView(righTextView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT, (LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.TOP, 16, 0, 16, 0));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(45), MeasureSpec.EXACTLY));
    }

    public void setText(String text) {
        textView.setText(text);
        righTextView.setVisibility(GONE);
    }

    public void setText(String left, String right, OnClickListener onClickListener) {
        textView.setText(left);
        righTextView.setText(right);
        righTextView.setOnClickListener(onClickListener);
        righTextView.setVisibility(VISIBLE);
    }
}
