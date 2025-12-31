package im.rightkinghts.ui.cells;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/5/22 16:34
 * @last-modify-date: 2020/5/22 16:34
 * @description:
 */
public class UserProfileShareDialogCell extends LinearLayout {

    private BackupImageView ivArrvar;
    private MryTextView tvName;
    private MryTextView tvGroupNumber;

    private Object data;


    public UserProfileShareDialogCell(Context context) {
        this(context, null);
    }

    public UserProfileShareDialogCell(Context context, Object data) {
        this(context, null, data);
    }

    public UserProfileShareDialogCell(Context context, @Nullable AttributeSet attrs, Object data) {
        this(context, attrs, 0, data);
    }

    public UserProfileShareDialogCell(Context context, @Nullable AttributeSet attrs, int defStyleAttr, Object data) {
        super(context, attrs, defStyleAttr);
        this.data = data;
        init(context);
    }

    private void init(Context context) {
        ivArrvar = new BackupImageView(context);
        ivArrvar.setRoundRadius(AndroidUtilities.dp(7.5f));
        addView(ivArrvar, LayoutHelper.createFrame(45, 45, Gravity.CENTER_VERTICAL, 12, 0, 0, 0));

        tvName = new MryTextView(context);
        tvName.setTextSize(14);
        tvName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        addView(tvName, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 72, 0, 12, 0));
    }

    public void setData(Object data) {
        this.data = data;
    }
}
