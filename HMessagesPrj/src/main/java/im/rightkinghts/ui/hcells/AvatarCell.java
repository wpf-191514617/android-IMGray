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
import im.rightkinghts.messenger.UserConfig;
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
public class AvatarCell extends FrameLayout {

    private BackupImageView avatarImage;
    private AvatarDrawable avatarDrawable;
    private TextView tvName;
    private TextView tvId;
    private ImageView ivQrCode;
    private ImageView ivArrow;
    private ImageView ivFlag;


    public AvatarCell(@NonNull Context context) {
        this(context, null);
    }

    public AvatarCell(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AvatarCell(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initLayout(context);

        initDefault();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(176), MeasureSpec.EXACTLY));
    }

    // 初始化头像控件
    private void initLayout(Context context) {

        avatarDrawable = new AvatarDrawable();
        avatarDrawable.setTextSize(AndroidUtilities.dp(16));

        avatarImage = new BackupImageView(context);
        avatarImage.setRoundRadius(AndroidUtilities.dp(32));
        addView(avatarImage, LayoutHelper.createFrame(64, 64, Gravity.LEFT | Gravity.TOP, 30, 70, 0, 0));

        tvName = new TextView(context);
        tvName.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
        tvName.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        tvName.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvName.setLines(1);
        tvName.setMaxLines(1);
        tvName.setSingleLine(true);
        tvName.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        tvName.setEllipsize(TextUtils.TruncateAt.END);
        addView(tvName, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP, 108, 80, 16, 0));

        tvId = new TextView(context);
        tvId.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
        tvId.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        tvId.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvId.setLines(1);
        tvId.setMaxLines(1);
        tvId.setSingleLine(true);
        tvId.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        tvId.setEllipsize(TextUtils.TruncateAt.END);
        addView(tvId, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP, 108, 113, 16, 0));

        ivFlag = new ImageView(context);
        ivFlag.setImageResource(R.mipmap.fmt_me_vip_icon);
        addView(ivFlag, LayoutHelper.createFrame(16, 16, Gravity.LEFT | Gravity.TOP, 75, 118, 0, 0));

        ivQrCode = new ImageView(context);
        ivQrCode.setImageResource(R.mipmap.fmt_me_qr_code_icon);
        addView(ivQrCode, LayoutHelper.createFrame(12, 12, Gravity.LEFT | Gravity.TOP, 224, 113, 0, 0));


        ivArrow = new ImageView(context);
        ivArrow.setImageResource(R.mipmap.icon_arrow_right);
        addView(ivArrow, LayoutHelper.createFrame(12, 12, Gravity.RIGHT | Gravity.TOP, 0, 100, 20, 0));

        setWillNotDraw(false);
    }

    private void initDefault() {
        setAccount(UserConfig.selectedAccount);
    }


    private int accountNumber;

    public void setAccount(int account) {
        accountNumber = account;
        TLRPC.User user = UserConfig.getInstance(accountNumber).getCurrentUser();
        if (user == null) {
            return;
        }
        avatarDrawable.setInfo(user);
        tvName.setText(ContactsController.formatName(user.first_name, user.last_name));
        tvId.setText("ID: " + user.id);
        avatarImage.getImageReceiver().setCurrentAccount(account);
        avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
    }




}
