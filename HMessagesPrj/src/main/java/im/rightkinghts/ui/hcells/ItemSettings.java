package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/11/18 13:53
 * @description: 用于替换列表item
 */
public class ItemSettings extends FrameLayout {

    private TextView titleTextView;
    private TextView subTitleTextView;
    private TextView descTextView;
    private ImageView leftImageView;
    private ImageView rightImageView;

    private Context mContext;

    private Drawable leftDrawable;
    private Drawable rightDrawable;
    private String title;
    private String subTitle;
    private String desc;


    private boolean showLeftIamge;
    private boolean showRightIamge;
    private boolean showSubTitle;
    private boolean showDesc;

    private boolean leftImageRender;
    private boolean rightImageRender;

    private boolean divider;


    public ItemSettings(@NonNull Context context) {
        this(context, null);
    }

    public ItemSettings(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ItemSettings(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.ItemSettings);
            leftDrawable = ta.getDrawable(R.styleable.ItemSettings_leftImage);
            rightDrawable = ta.getDrawable(R.styleable.ItemSettings_rightImage);
            title = ta.getString(R.styleable.ItemSettings_title);
            subTitle = ta.getString(R.styleable.ItemSettings_subTitle);
            desc = ta.getString(R.styleable.ItemSettings_desc);

            showLeftIamge = ta.getBoolean(R.styleable.ItemSettings_showSubTitle, true);
            showRightIamge = ta.getBoolean(R.styleable.ItemSettings_showRightImage, true);
            showSubTitle = ta.getBoolean(R.styleable.ItemSettings_showSubTitle, true);
            showDesc = ta.getBoolean(R.styleable.ItemSettings_showDesc, true);

            leftImageRender = ta.getBoolean(R.styleable.ItemSettings_leftImgRender, false);
            rightImageRender = ta.getBoolean(R.styleable.ItemSettings_rightImgRender, false);

            divider = ta.getBoolean(R.styleable.ItemSettings_itemDivider, false);
        }
        initView(attrs != null);
    }


    @NonNull
    private void initView(boolean attrs) {

        View view = View.inflate(mContext, R.layout.item_setting_layout, null);

        leftImageView = view.findViewById(R.id.ivLimage);
        rightImageView = view.findViewById(R.id.ivRimage);
        titleTextView = view.findViewById(R.id.tvTitleText);
        subTitleTextView = view.findViewById(R.id.tvSubTitleText);
        descTextView = view.findViewById(R.id.tvDescText);

        titleTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        titleTextView.setTextSize(14);

        subTitleTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        subTitleTextView.setTextSize(13);

        descTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteValueText));
        descTextView.setTextSize(12);

        if (attrs) {
            leftImageView.setVisibility(showLeftIamge ? VISIBLE : GONE);
            rightImageView.setVisibility(showRightIamge ? VISIBLE : GONE);
            subTitleTextView.setVisibility(showSubTitle ? VISIBLE : GONE);
            descTextView.setVisibility(showDesc ? VISIBLE : GONE);

            if (title != null) {
                titleTextView.setText(title);
            }
            if (subTitle != null) {
                subTitleTextView.setText(subTitle);
            }
            if (desc != null) {
                descTextView.setText(desc);
            }

            if (leftDrawable != null) {
                if (leftImageRender) {
                    leftImageView.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon), PorterDuff.Mode.MULTIPLY));
                }
                leftImageView.setImageDrawable(leftDrawable);
            }
            if (rightDrawable != null) {
                if (rightImageRender) {
                    rightImageView.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon), PorterDuff.Mode.MULTIPLY));
                }
                rightImageView.setImageDrawable(rightDrawable);
            }
        }


    }

    public void setTitleTextView(CharSequence title) {
        titleTextView.setText(title);
    }


}
