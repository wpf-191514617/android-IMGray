package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.SimpleTextView;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/10/14 15:09
 * @description: 带左、右图标和标题的list item 控件
 */
public class IndexTextCountCell extends FrameLayout {

    private SimpleTextView textView;
    private ImageView imageView;
    private TextView countText;
    private boolean needDivider;


    public IndexTextCountCell(Context context) {
        super(context);

        imageView = new ImageView(context);
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        imageView.setBackgroundResource(R.mipmap.fmt_contacts_icon_bg);
        //imageView.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon), PorterDuff.Mode.MULTIPLY));
        addView(imageView);

        textView = new SimpleTextView(context);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setTextSize(14);
        textView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        addView(textView);

        countText = new TextView(context);
//        countText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        countText.setTextColor(0xffffffff);
        countText.setTextSize(12);
        countText.setGravity(Gravity.CENTER);
        countText.setText("99");
        //countText.setBackground(Theme.createCircleDrawable(AndroidUtilities.dp(18), 0xFF4D3B));
        countText.setBackgroundResource(R.drawable.shape_contacts_unread);
        addView(countText);

        setFocusable(true);
    }

    public SimpleTextView getTextView() {
        return textView;
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = AndroidUtilities.dp(48);

        imageView.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
        textView.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(20), MeasureSpec.EXACTLY));

        if (countText.getVisibility() == VISIBLE) {
            countText.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(18), MeasureSpec.EXACTLY));
        }

        setMeasuredDimension(width, AndroidUtilities.dp(50) + (needDivider ? 1 : 0));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int height = bottom - top;
        int width = right - left;

        int viewTop = (height - AndroidUtilities.dp(36.5f)) / 2;
        int viewLeft = AndroidUtilities.dp(15);
        imageView.layout(viewLeft, viewTop, viewLeft + AndroidUtilities.dp(36.5f), viewTop + AndroidUtilities.dp(36.5f));

        viewLeft = AndroidUtilities.dp(60);
        viewTop = (height - textView.getTextHeight()) / 2;

        textView.layout(viewLeft, viewTop, viewLeft + textView.getMeasuredWidth(), viewTop + textView.getMeasuredHeight());
        if (countText.getVisibility() == VISIBLE) {
            viewTop = (height - countText.getMeasuredHeight()) / 2;
            viewLeft = width - countText.getMeasuredWidth() - AndroidUtilities.dp(36);
            countText.layout(viewLeft, viewTop, viewLeft + countText.getMeasuredWidth(), viewTop + countText.getMeasuredHeight());
        }

    }

    public void setTextColor(int color) {
        textView.setTextColor(color);
    }

    public void setColors(String icon, String text) {
        textView.setTextColor(Theme.getColor(text));
        textView.setTag(text);
        if (icon != null) {
            imageView.setColorFilter(new PorterDuffColorFilter(Theme.getColor(icon), PorterDuff.Mode.MULTIPLY));
            imageView.setTag(icon);
        }
    }


    public void setTextAndIcon(String text, int resId, boolean divider) {
        imageView.setImageResource(resId);
        textView.setText(text);
        needDivider = divider;
    }

    public void setCount(int count) {
        countText.setVisibility(count <= 0 ? GONE : VISIBLE);
        countText.setText(String.valueOf(count));
        invalidate();
    }


    @Override
    protected void onDraw(Canvas canvas) {
        if (needDivider) {
            canvas.drawLine(LocaleController.isRTL ? 0 : AndroidUtilities.dp(imageView.getVisibility() == VISIBLE ? 68 : 20), getMeasuredHeight() - 1, getMeasuredWidth() - (LocaleController.isRTL ? AndroidUtilities.dp(imageView.getVisibility() == VISIBLE ? 68 : 20) : 0), getMeasuredHeight() - 1, Theme.dividerPaint);
        }
    }
}
