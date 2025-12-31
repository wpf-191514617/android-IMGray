package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/5 09:47
 * Description: 我的页面头像控件
 */
public class AvatarDelCell extends FrameLayout {

    private BackupImageView avatarImage;
    private AvatarDrawable avatarDrawable;
    private TextView tvName;
    private ImageView ivDelete;


    public interface AvatarDelDelegate {
        void onClickDelete();
    }

    private AvatarDelDelegate delegate;

    public void setDelegate(AvatarDelDelegate delegate) {
        this.delegate = delegate;
    }


    public AvatarDelCell(@NonNull Context context) {
        this(context, null);
    }

    public AvatarDelCell(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AvatarDelCell(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initLayout(context);

    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(65), MeasureSpec.EXACTLY));
    }

    // 初始化头像控件
    private void initLayout(Context context) {

        FrameLayout container = new FrameLayout(context);
        addView(container, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));

        avatarDrawable = new AvatarDrawable();
        avatarDrawable.setTextSize(AndroidUtilities.dp(16));

        avatarImage = new BackupImageView(context);
        avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
        container.addView(avatarImage, LayoutHelper.createFrame(45, 45, AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8)));

        tvName = new TextView(context);
        tvName.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
        tvName.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        //tvName.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvName.setLines(1);
        tvName.setMaxLines(1);
        tvName.setSingleLine(true);
        tvName.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        tvName.setEllipsize(TextUtils.TruncateAt.END);
//        container.addView(tvName, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 70, 0, 0));

        ivDelete = new ImageView(context);
        ivDelete.setImageResource(R.mipmap.icon_create_group_delete);
        ivDelete.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
        container.addView(ivDelete, LayoutHelper.createFrame(32, 32, Gravity.RIGHT, 0, AndroidUtilities.dp(-2), AndroidUtilities.dp(-2), 0));

        ivDelete.setOnClickListener(v -> {
            if (delegate != null) {
                delegate.onClickDelete();
            }
        });

        setWillNotDraw(false);
    }

    public void setUser(TLRPC.User user) {

        if (user == null) {
            return;
        }
        avatarDrawable.setInfo(user);
        tvName.setText(ContactsController.formatName(user.first_name, user.last_name));
        avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
    }

}
