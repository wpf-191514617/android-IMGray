package im.rightkinghts.ui.actionbar;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.components.LayoutHelper;

import static android.view.View.GONE;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/7/22 14:35
 * @description:
 */

public class ChatActionBarMenuPopupWindow extends PopupWindow {
    private Context context;
    private LinearLayout llContent;
    private FrameLayout frameLayout;
    private OnSubItemClickListener mOnSubItemClickListener;

    public interface OnSubItemClickListener {
        void onClick(int id);
    }

    public void setOnSubItemClickListener(OnSubItemClickListener listener) {
        mOnSubItemClickListener = listener;
    }

    public ChatActionBarMenuPopupWindow(Context context) {
        super(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(50));
        this.context = context;
        init();
    }

    private void init() {
        llContent = new LinearLayout(context);
        llContent.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        llContent.setOrientation(LinearLayout.HORIZONTAL);
        llContent.setGravity(Gravity.CENTER_VERTICAL);
        frameLayout = new FrameLayout(context);
        llContent.addView(frameLayout, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f));
        frameLayout.setVisibility(GONE);
        setContentView(llContent);
    }

    public ChatActionBarMenuSubItem addSubItem(int id, int icon, String text) {
        ChatActionBarMenuSubItem chatActionBarMenuSubItem = new ChatActionBarMenuSubItem(context);
        chatActionBarMenuSubItem.setTag(id);
        chatActionBarMenuSubItem.setTextAndIcon(text, icon);
        chatActionBarMenuSubItem.setOnClickListener(v -> {
            if (mOnSubItemClickListener != null) {
                mOnSubItemClickListener.onClick(id);
            }
        });
        llContent.addView(chatActionBarMenuSubItem, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f));
        return chatActionBarMenuSubItem;
    }

    public ChatActionBarMenuSubItem addLiveSubItem(int id, int icon, String text) {
        ChatActionBarMenuSubItem chatActionBarMenuSubItem = new ChatActionBarMenuSubItem(context);
        chatActionBarMenuSubItem.setTag(id);
        chatActionBarMenuSubItem.setTextAndIcon(text, icon);
        chatActionBarMenuSubItem.setOnClickListener(v -> {
            if (mOnSubItemClickListener != null) {
                mOnSubItemClickListener.onClick(id);
            }
        });
        frameLayout.setVisibility(View.VISIBLE);
        frameLayout.addView(chatActionBarMenuSubItem, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        return chatActionBarMenuSubItem;
    }

    public void hideLiveSubItem() {
        frameLayout.setVisibility(GONE);
    }

    public void hideSubItem(int id) {
        View view = llContent.findViewWithTag(id);
        if (view != null && view.getVisibility() != GONE) {
            view.setVisibility(GONE);
        }
    }

    public int getItemCount() {
        return llContent.getChildCount();
    }
}
