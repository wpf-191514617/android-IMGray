package im.rightkinghts.ui.cell;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/14 15:29
 * @description: 用于显示待左侧图标，标题、子标题、描述文字，右侧图标的视图
 */
public class SettingsItem extends FrameLayout {

    private Context mContext;

    private Drawable leftDrawable;
    private Drawable rightDrawable;
    private String title;
    private String subTitle;
    private String desc;
    private boolean divider;
    private int paddingLeft;

    private ImageView leftImageView;
    private ImageView rightImageView;

    private TextView tvItemTitle;
    private TextView tvItemSubTitle;
    private TextView tvItemDescText;

    private View divLine;


    public SettingsItem(@NonNull Context context) {
        this(context, null);
    }

    public SettingsItem(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SettingsItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
        initAttrs(attrs);
        init();
    }

    private void initAttrs(AttributeSet attrs) {
        TypedArray ta = mContext.obtainStyledAttributes(attrs, R.styleable.SettingsItem);
        leftDrawable = ta.getDrawable(R.styleable.SettingsItem_mry_item_left_icon);
        rightDrawable = ta.getDrawable(R.styleable.SettingsItem_mry_item_right_icon);

        title = ta.getString(R.styleable.SettingsItem_mry_item_title);
        subTitle = ta.getString(R.styleable.SettingsItem_mry_item_sub_title);
        desc = ta.getString(R.styleable.SettingsItem_mry_item_desc_text);
        divider = ta.getBoolean(R.styleable.SettingsItem_mry_item_divider, true);
        paddingLeft = ta.getDimensionPixelSize(R.styleable.SettingsItem_mry_item_div_line_padding_left, 0);
        ta.recycle();
    }

    private View initInflate() {
        View view = View.inflate(mContext, R.layout.item_settings_layout, null);
        leftImageView = view.findViewById(R.id.ivLeftIcon);
        rightImageView = view.findViewById(R.id.ivRightIcon);

        tvItemTitle = view.findViewById(R.id.tvItemTitle);
        tvItemSubTitle = view.findViewById(R.id.tvItemSubTitle);
        tvItemDescText = view.findViewById(R.id.tvItemDescText);
        tvItemDescText = view.findViewById(R.id.tvItemDescText);
        divLine = view.findViewById(R.id.divLine);

        return view;
    }

    private void init() {
        View view = initInflate();
        addView(view);
        setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(24), Color.parseColor("#FF268CFF"), Color.parseColor("#FF1E69BD")));

        boolean flag = leftDrawable != null;
        if (flag) {
            leftImageView.setImageDrawable(leftDrawable);
        }
        leftImageView.setVisibility(flag ? VISIBLE : GONE);

        flag = title != null;
        if (flag) {
            tvItemTitle.setText(title);
        }
        tvItemTitle.setVisibility(flag ? VISIBLE : GONE);

        flag = subTitle != null;
        if (flag) {
            tvItemSubTitle.setText(subTitle);
        }
        tvItemSubTitle.setVisibility(flag ? VISIBLE : GONE);

        if (subTitle != null) {
            tvItemSubTitle.setText(subTitle);
        }
        if (desc != null) {
            tvItemDescText.setText(desc);
        }

        flag = desc != null;
        if (flag) {
            tvItemDescText.setText(desc);
        }
        tvItemDescText.setVisibility(flag ? VISIBLE : GONE);


        flag = rightDrawable != null;
        if (flag) {
            rightImageView.setImageDrawable(rightDrawable);
        }
        rightImageView.setVisibility(flag ? VISIBLE : GONE);

        divLine.setVisibility(divider ? VISIBLE : GONE);

        if (paddingLeft != 0) {
            FrameLayout.LayoutParams layoutParams = (LayoutParams) divLine.getLayoutParams();
            layoutParams.setMargins(paddingLeft, 0, 0, 0);
            divLine.setLayoutParams(layoutParams);
        }

    }



    private void setData(int ltResId, String title, String subTitle, boolean arrow, boolean divider) {
        setData(ltResId, title, subTitle, null, arrow ? R.mipmap.icon_arrow_right:0, divider);
    }

    private void setData(int ltResId, String title, boolean arrow, boolean divier) {
        setData(ltResId, title, subTitle, null, arrow ? R.mipmap.icon_arrow_right:0, divider);
    }

    private void setData(int ltResId, @NonNull String title, String subTitle, String desc, int gtResId, boolean divider) {
        boolean flag = ltResId > 0;
        leftImageView.setVisibility(flag ? VISIBLE : GONE);
        if (flag) {
            leftImageView.setImageResource(ltResId);
        }

        tvItemTitle.setVisibility(VISIBLE);
        tvItemTitle.setText(title);

        flag = subTitle != null;
        tvItemSubTitle.setVisibility(flag ? VISIBLE : GONE);
        if (flag) {
            tvItemSubTitle.setText(subTitle);
        }

        flag = desc != null;
        tvItemDescText.setVisibility(flag ? VISIBLE : GONE);
        if (flag) {
            tvItemDescText.setText(desc);
        }

        flag = gtResId > 0;
        rightImageView.setVisibility(flag ? VISIBLE : GONE);
        if (flag) {
            rightImageView.setImageResource(ltResId);
        }

        divLine.setVisibility(divider ? VISIBLE : GONE);
        if (divider && paddingLeft > 0) {
            FrameLayout.LayoutParams layoutParams = (LayoutParams) divLine.getLayoutParams();
            layoutParams.setMargins(paddingLeft, 0, 0, 0);
            divLine.setLayoutParams(layoutParams);
        }
        invalidate();
    }


}
