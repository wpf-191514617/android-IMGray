package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.SimpleTextView;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/10/14 15:09
 * @description: 带左、右图标和标题的list item 控件
 */
public class IndexTextCell2 extends FrameLayout {

    private SimpleTextView textView;
    private SimpleTextView valueTextView;
    private ImageView imageView;
    private ImageView valueImageView;
    private SimpleTextView countText;
    private int leftPadding;
    private boolean needDivider;

    public IndexTextCell2(Context context) {
        this(context, 23);
    }

    public IndexTextCell2(Context context, int left) {
        super(context);

        leftPadding = left;

        textView = new SimpleTextView(context);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setTextSize(14);
        textView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        addView(textView);

        valueTextView = new SimpleTextView(context);
        valueTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        valueTextView.setTextSize(12);
        valueTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        addView(valueTextView);

        countText = new SimpleTextView(context);
        countText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        countText.setTextSize(12);
        countText.setGravity(Gravity.CENTER);
        addView(countText);

        imageView = new ImageView(context);
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        addView(imageView);

        pointView = LayoutInflater.from(context).inflate(R.layout.view_friends_head_point, null);
        addView(pointView);
        iv_head = pointView.findViewById(R.id.iv_head);
        fc_point_root = pointView.findViewById(R.id.fc_point_root);

        valueImageView = new ImageView(context);
        valueImageView.setScaleType(ImageView.ScaleType.CENTER);
        addView(valueImageView);

        setFocusable(true);
    }

    View fc_point_root;
    BackupImageView iv_head;
    private View pointView;
    AvatarDrawable avatarDrawable;

    public void setShowPointView(TLRPC.User itemUser, boolean isShow) {
        iv_head.setRoundRadius(AndroidUtilities.dp(15));
        if (itemUser != null) {
            avatarDrawable = new AvatarDrawable(itemUser, true);
            iv_head.setImage(ImageLocation.getForUser(itemUser, false), "50_50", avatarDrawable, itemUser);
        }

        fc_point_root.setVisibility(isShow ? View.VISIBLE : View.GONE);

    }

    public SimpleTextView getTextView() {
        return textView;
    }

    public SimpleTextView getValueTextView() {
        return valueTextView;
    }

    public ImageView getValueImageView() {
        return valueImageView;
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = AndroidUtilities.dp(50);

        valueTextView.measure(MeasureSpec.makeMeasureSpec(width - AndroidUtilities.dp(leftPadding), MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(20), MeasureSpec.EXACTLY));

        if (imageView.getVisibility() == VISIBLE) {
            imageView.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
            textView.measure(
                    MeasureSpec.makeMeasureSpec(width - AndroidUtilities.dp(71 + leftPadding) - valueTextView.getTextWidth(), MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(20), MeasureSpec.EXACTLY));
        } else {
            textView.measure(MeasureSpec.makeMeasureSpec(width - AndroidUtilities.dp(leftPadding) - valueTextView.getTextWidth(), MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(20), MeasureSpec.EXACTLY));
        }
        if (valueImageView.getVisibility() == VISIBLE) {
            valueImageView.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
        }

        if (pointView.getVisibility() == VISIBLE) {
            pointView.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
        }

        if (countText.getVisibility() == VISIBLE) {
            countText.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
        }

        setMeasuredDimension(width, AndroidUtilities.dp(50) + (needDivider ? 1 : 0));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int height = bottom - top;
        int width = right - left;

        int viewTop = (height - textView.getTextHeight()) / 2;
        int viewLeft = 0;

        if (valueTextView.getVisibility() == VISIBLE) {
            viewTop = (height / 2 - textView.getTextHeight()) / 2;
        }
        viewLeft = AndroidUtilities.dp(imageView.getVisibility() == VISIBLE ? 50 : leftPadding);
        textView.layout(viewLeft, viewTop, viewLeft + textView.getMeasuredWidth(), viewTop + textView.getMeasuredHeight());

        int valueTop = (3 * height / 2 - valueTextView.getTextHeight()) / 2;
        valueTextView.layout(viewLeft, valueTop, viewLeft + valueTextView.getMeasuredWidth(), valueTop + valueTextView.getMeasuredHeight());

        if (imageView.getVisibility() == VISIBLE) {
            viewTop = (height - AndroidUtilities.dp(27)) / 2;
            viewLeft = AndroidUtilities.dp(12);
            imageView.layout(
                    viewLeft,
                    viewTop,
                    viewLeft + AndroidUtilities.dp(27),
                    viewTop + AndroidUtilities.dp(27));
        }

        if (pointView.getVisibility() == VISIBLE) {
            viewTop = (height - pointView.getMeasuredHeight()) / 2;
            viewLeft = LocaleController.isRTL ? AndroidUtilities.dp(16) : width - pointView.getMeasuredWidth() - AndroidUtilities.dp(32) - valueImageView.getMeasuredWidth();
            pointView.layout(viewLeft, viewTop, viewLeft + pointView.getMeasuredWidth(), viewTop + pointView.getMeasuredHeight());
        }

        if (valueImageView.getVisibility() == VISIBLE) {
            viewTop = (height - valueImageView.getMeasuredHeight()) / 2;
            viewLeft = LocaleController.isRTL ? AndroidUtilities.dp(16) : width - valueImageView.getMeasuredWidth() - AndroidUtilities.dp(16);
            valueImageView.layout(viewLeft, viewTop, viewLeft + valueImageView.getMeasuredWidth(), viewTop + valueImageView.getMeasuredHeight());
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

    public void setText(String text, boolean divider) {
        textView.setText(text);
        valueTextView.setText(null);
        imageView.setVisibility(GONE);
        valueTextView.setVisibility(GONE);
        valueImageView.setVisibility(GONE);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        check(0, null, 0);
    }

    public void setTextAndIcon(String text, int resId, boolean divider) {
        setTextAndIcon(text, resId, false, divider);
    }

    public void setTextAndIcon(String text, int resId, boolean arrow, boolean divider) {
        textView.setText(text);
        valueTextView.setText(null);
        imageView.setVisibility(VISIBLE);
        imageView.setImageResource(resId);
        imageView.setBackgroundResource(R.mipmap.fmt_contacts_icon_bg);
        valueTextView.setVisibility(GONE);
        valueImageView.setVisibility(arrow ? VISIBLE : GONE);
        if (arrow) {
            valueImageView.setImageResource(R.mipmap.icon_arrow_right);
        }
        needDivider = divider;
        setWillNotDraw(!needDivider);
        check(resId, null, arrow ? R.mipmap.icon_arrow_right : 0);
    }

    public void setTextAndIcon(String text, int resId, int rightId, boolean divider) {
        textView.setText(text);
        valueTextView.setText(null);
        imageView.setImageResource(resId);
        imageView.setVisibility(VISIBLE);
        valueTextView.setVisibility(GONE);
        valueImageView.setVisibility(VISIBLE);
        valueImageView.setImageResource(rightId);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        check(resId, null, rightId);
    }

    public void setTextAndValue(String text, String value, boolean divider) {
        textView.setText(text);
        valueTextView.setText(value);
        valueTextView.setVisibility(VISIBLE);
        imageView.setVisibility(GONE);
        valueImageView.setVisibility(GONE);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        check(0, value, 0);
    }


    public void setTextAndValueAndIcon(String text, String value, int resId, int valueId, boolean divider) {
        textView.setText(text);
        valueTextView.setText(value);
        valueTextView.setVisibility(VISIBLE);
        valueImageView.setVisibility(VISIBLE);
        valueImageView.setImageResource(valueId);
        imageView.setVisibility(VISIBLE);
        imageView.setImageResource(resId);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        check(resId, value, valueId);
    }

    private void check(int resId, String value, int valueId) {
        if (resId <= 0) {
            imageView.setVisibility(GONE);
        } else {
            imageView.setVisibility(VISIBLE);
        }
        if (valueId <= 0) {
            valueImageView.setVisibility(GONE);
        } else {
            valueImageView.setVisibility(VISIBLE);
        }
        if (!TextUtils.isEmpty(value)) {
            valueTextView.setVisibility(VISIBLE);
        } else {
            valueTextView.setVisibility(GONE);
        }
    }


    @Override
    protected void onDraw(Canvas canvas) {
        if (needDivider) {
            canvas.drawLine(
                    LocaleController.isRTL ? 0 : AndroidUtilities.dp(imageView.getVisibility() == VISIBLE ? 50 : 20),
                    getMeasuredHeight() - AndroidUtilities.dp(0.25f),
                    getMeasuredWidth() - (LocaleController.isRTL ? AndroidUtilities.dp(imageView.getVisibility() == VISIBLE ? 68 : 20) : 0),
                    getMeasuredHeight() - AndroidUtilities.dp(0.25f), Theme.dividerPaint);
        }
    }
}
