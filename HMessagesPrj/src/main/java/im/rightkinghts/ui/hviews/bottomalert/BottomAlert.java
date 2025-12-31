package im.rightkinghts.ui.hviews.bottomalert;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/27 11:55
 * @description:
 */

public class BottomAlert extends LinearLayout implements View.OnClickListener {


    public void build() {
        init();
        invalidate();
    }

    public interface BottomAlertDelegate {
        void onItemClick(int position);
    }

    public BottomAlertDelegate onItemClickListener;

    public void setOnItemClickListener(BottomAlertDelegate onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    // 最底部按钮
    private TextView tvBtmText;

    private LinearLayout llOptionsContainer;

    private CharSequence[] items;
    private int[] itemIcons;

    private Context mContext;


    public BottomAlert(Context context, CharSequence[] items ) {
        super(context);
        mContext = context;
        this.items = items;
        init();
    }

    public BottomAlert(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BottomAlert(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;

    }

    public void setItems(CharSequence[] items) {
        this.items = items;
    }

    public void setItemIcons(int[] itemIcons) {
        this.itemIcons = itemIcons;
    }

    public void setTvBtmTextAttr(String text, int colorId) {
        if (text != null) {
            tvBtmText.setText(text);
        }
        if (colorId > 0) {
            tvBtmText.setTextColor(colorId);
        }
    }

    private void init() {
        llOptionsContainer = new LinearLayout(mContext);


        if (items != null) {
            for (int i = 0; i < items.length; i++) {
                CharSequence content = items[i];
                TextView item = new TextView(mContext);
                llOptionsContainer.addView(item, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(48)));
                item.setGravity(Gravity.CENTER);
                item.setTag(i);
                item.setText(content);
                item.setOnClickListener(this);
                if (i != item.length() - 1) {
                    View view = new View(mContext);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                    llOptionsContainer.addView(view, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0.5f));
                }
            }
        }

        tvBtmText = new TextView(mContext);
        tvBtmText.setGravity(Gravity.CENTER);
        llOptionsContainer.addView(tvBtmText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(48), 0, 25, 0, 0));

    }


    @Override
    public void onClick(View v) {
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick((Integer) v.getTag());
        }
    }
}
