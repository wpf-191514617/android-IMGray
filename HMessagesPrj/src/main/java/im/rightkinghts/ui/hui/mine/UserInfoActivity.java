package im.rightkinghts.ui.hui.mine;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.TimeUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.ImageLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.phoneformat.PhoneFormat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.ui.ChangeBioActivity;
import im.rightkinghts.ui.ChangeNameActivity;
import im.rightkinghts.ui.ChangeUsernameActivity;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ImageUpdater;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.TimeWheelPickerDialog;
import im.rightkinghts.ui.hui.discovery.ActionIntroActivity;
import im.rightkinghts.ui.hui.login.ChangePersonalInformationActivity;
import im.rightkinghts.ui.hui.login.LoginContronllerActivity;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/11/1 10:37
 * Description: 已弃用，新版请使用{@link NewUserInfoActivity}
 */
@Deprecated
public class UserInfoActivity extends BaseFragment implements View.OnClickListener, NotificationCenter.NotificationCenterDelegate, ImageUpdater.ImageUpdaterDelegate, View.OnLongClickListener {

    private Context mContext;

    private LinearLayout llUserInfoLayout;
    private BackupImageView avatarImage;
    private ImageView avatarOverly;
    private TextView tvName;
    private TextView tvAvatarAndNameDesc;
    private TextView tvBioText;
    private TextView tvBioDesc;

    private LinearLayout llChangeNumber;
    private TextView tvChangeNumber;
    private TextView tvUserphone;

    private LinearLayout llUsername;
    private TextView tvChangeUsername;
    private TextView tvUsername;

    private FrameLayout flQRCode;
    private TextView tvQRCode;

    private TextView tvAddAccount;
    private TextView tvLogout;
    private TLRPC.UserFull userInfo;

    private final static int DONE_BUTTON = 1;
    private AvatarDrawable avatarDrawable;

    private ImageUpdater imageUpdater;
    private boolean mblnUpdateFromInit = true;

    private AnimatorSet avatarAnimation;
    private RadialProgressView avatarProgressView;
    private TLRPC.FileLocation avatar;
    private TLRPC.FileLocation avatarBig;
    private LinearLayout llChangeBirthday;
    private TextView tvChangeBirthday;
    private TextView tvBirthday;
    private LinearLayout llChangeGender;
    private TextView tvChangeGender;
    private TextView tvGender;
    private ImageView ivCamera;
    private TLRPCContacts.CL_userFull_v1 mUserFull;
    private boolean requesting;

    private TimeWheelPickerDialog.Builder mTimePickerBuilder;


    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();

        imageUpdater = new ImageUpdater();
        imageUpdater.parentFragment = this;
        imageUpdater.delegate = this;

        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);

        userInfo = MessagesController.getInstance(currentAccount).getUserFull(UserConfig.getInstance(currentAccount).getClientUserId());
        MessagesController.getInstance(currentAccount).loadUserInfo(UserConfig.getInstance(currentAccount).getCurrentUser(), true, classGuid);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (avatarImage != null) {
            avatarImage.setImageDrawable(null);
        }
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);

        imageUpdater.clear();
        mTimePickerBuilder = null;
        mUserFull = null;
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_user_info_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initUserInfo();
        initUsername();
        initPhoneNumber();
        initQRCode();
        initBirthday();
        initGender();
        initOther();
        initData();
        updateUserData();
        return fragmentView;
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        imageUpdater.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void saveSelfArgs(Bundle args) {
        if (imageUpdater != null && imageUpdater.currentPicturePath != null) {
            args.putString("path", imageUpdater.currentPicturePath);
        }
    }

    @Override
    public void restoreSelfArgs(Bundle args) {
        if (imageUpdater != null) {
            imageUpdater.currentPicturePath = args.getString("path");
        }
    }

    private void initActionBar() {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("PersonalResource", R.string.PersonalResource));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == DONE_BUTTON) {

                }
            }
        });
    }

    private void initUserInfo() {
        llUserInfoLayout = fragmentView.findViewById(R.id.llInfoLayout);
        llUserInfoLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        avatarImage = fragmentView.findViewById(R.id.avatarImage);
        avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
        avatarImage.setContentDescription(LocaleController.getString("AccDescrProfilePicture", R.string.AccDescrProfilePicture));
        avatarOverly = fragmentView.findViewById(R.id.avatarOverly);
        avatarProgressView = fragmentView.findViewById(R.id.rpvAvatar);
        avatarProgressView.setVisibility(View.INVISIBLE);
        ivCamera = fragmentView.findViewById(R.id.iv_camera);

        tvName = fragmentView.findViewById(R.id.tvName);
        tvBioText = fragmentView.findViewById(R.id.tvBioText);
        tvAvatarAndNameDesc = fragmentView.findViewById(R.id.tvAvatarAndNameDesc);
        tvBioDesc = fragmentView.findViewById(R.id.tvBioDesc);

        tvName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvName.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));

        tvBioText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvBioText.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

        tvAvatarAndNameDesc.setText(LocaleController.getString("NameAndAvatar", R.string.NameAndAvatar));
        tvBioDesc.setText(LocaleController.getString("NameAndAvatar", R.string.BioText));

        llUserInfoLayout.setOnClickListener(this);
        avatarImage.setOnClickListener(this);
        tvBioText.setOnClickListener(this);

        LinearLayout llUserInfoLayout = fragmentView.findViewById(R.id.llUserInfoLayout);
        llUserInfoLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
    }

    private void initPhoneNumber() {
        llChangeNumber = fragmentView.findViewById(R.id.llChangeNumber);
        tvChangeNumber = fragmentView.findViewById(R.id.tvChangeNumber);
        tvUserphone = fragmentView.findViewById(R.id.tvPhoneNumber);

        tvChangeNumber.setText(LocaleController.getString("ChangeNumber", R.string.ChangeNumber));
        tvChangeNumber.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));

        llChangeNumber.setOnClickListener(this);
    }

    private void initUsername() {
        tvChangeUsername = fragmentView.findViewById(R.id.tvChangeUsername);
        tvUsername = fragmentView.findViewById(R.id.tvUsername);

        llUsername = fragmentView.findViewById(R.id.llUsername);
        tvChangeUsername.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvChangeUsername.setText(LocaleController.getString("AppNameCode2", R.string.AppNameCode2));
        llUsername.setOnClickListener(this);
        llUsername.setOnLongClickListener(this);
    }

    private void initQRCode() {
        flQRCode = fragmentView.findViewById(R.id.flQRCode);
        tvQRCode = fragmentView.findViewById(R.id.tvQRCode);

        tvQRCode.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvQRCode.setText(LocaleController.getString("MyQRCode", R.string.MyQRCode));
        flQRCode.setOnClickListener(this);
    }

    private void initBirthday() {
        llChangeBirthday = fragmentView.findViewById(R.id.llChangeBirthday);
        tvChangeBirthday = fragmentView.findViewById(R.id.tvChangeBirthday);
        tvBirthday = fragmentView.findViewById(R.id.tvBirthday);

        tvChangeBirthday.setText(LocaleController.getString("Birthday", R.string.Birthday));
        tvChangeBirthday.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));

        llChangeBirthday.setOnClickListener(this);
    }

    private void initGender() {
        llChangeGender = fragmentView.findViewById(R.id.llChangeGender);
        tvChangeGender = fragmentView.findViewById(R.id.tvChangeGender);
        tvGender = fragmentView.findViewById(R.id.tvGender);

        tvChangeGender.setText(LocaleController.getString("PassportGender", R.string.PassportGender));
        tvChangeGender.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
    }

    @Override
    public void onResume() {
        super.onResume();
        initData();
    }

    private void initData() {
        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        String value = "";
        if (user != null && user.phone != null && user.phone.length() != 0) {
            value = PhoneFormat.getInstance().format("+" + user.phone);
        } else {
            value = LocaleController.getString("NumberUnknown", R.string.NumberUnknown);
        }
        tvUserphone.setText(value);

        if (user != null && !TextUtils.isEmpty(user.username)) {
            value = user.username;
        } else {
            value = LocaleController.getString("UsernameEmpty", R.string.UsernameEmpty);
        }
        tvUsername.setText(value);

        if (userInfo == null || !TextUtils.isEmpty(userInfo.about)) {
            value = userInfo == null ? LocaleController.getString("Loading", R.string.Loading) : userInfo.about;
            tvBioText.setText(value);
        } else {
            tvBioText.setText(LocaleController.getString("UserBio", R.string.UserBio));
        }
        getFullUser();
    }

    private void initExtraUserInfoData(TLRPCContacts.CL_userFull_v1_Bean extend) {
        if (extend.sex == 1) {
            tvGender.setText(LocaleController.getString("PassportMale", R.string.PassportMale));
        } else if (extend.sex == 2) {
            tvGender.setText(LocaleController.getString("PassportMale", R.string.PassportFemale));
        }
        if (extend.birthday != 0) {
            tvBirthday.setText(TimeUtils.millis2String((long) extend.birthday * 1000, "yyyy-MM-dd"));
        }
    }

    private void initOther() {
        tvAddAccount = fragmentView.findViewById(R.id.tvAddAccount);
        tvLogout = fragmentView.findViewById(R.id.tvLogout);

        tvAddAccount.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvAddAccount.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvAddAccount.setText(LocaleController.getString("AddAccount", R.string.AddAccount));

        tvLogout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvLogout.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText5));
        tvLogout.setText(LocaleController.getString("LogOut", R.string.LogOut));

        tvLogout.setOnClickListener(this);
        tvAddAccount.setOnClickListener(this);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.updateInterfaces) {
            int mask = (Integer) args[0];
            if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0 || (mask & MessagesController.UPDATE_MASK_NAME) != 0) {
                updateUserData();
            }
        } else if (id == NotificationCenter.userFullInfoDidLoad) {
            Integer uid = (Integer) args[0];
            if (uid == UserConfig.getInstance(currentAccount).getClientUserId()) {
                userInfo = (TLRPC.UserFull) args[1];
                String value;
                if (userInfo == null || !TextUtils.isEmpty(userInfo.about)) {
                    value = userInfo == null ? LocaleController.getString("Loading", R.string.Loading) : userInfo.about;
                    tvBioText.setText(value);
                } else {
                    tvBioText.setText(LocaleController.getString("UserBio", R.string.UserBio));
                }
            }
        }
    }

    private void updateUserData() {
        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
        if (user == null) {
            return;
        }

        TLRPC.FileLocation photoBig = null;
        if (user.photo != null) {
            photoBig = user.photo.photo_big;
        }
        avatarDrawable = new AvatarDrawable(user, true);

        avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
        if (avatarImage != null) {
            avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
            avatarImage.getImageReceiver().setVisible(!PhotoViewer.isShowingImage(photoBig), false);

            tvName.setText(user.first_name);
            avatarImage.getImageReceiver().setVisible(!PhotoViewer.isShowingImage(photoBig), false);
            if ((user.photo instanceof TLRPC.TL_userProfilePhoto) && !mblnUpdateFromInit)
                saveImage();
            mblnUpdateFromInit = false;
        }
    }

    private void saveImage() {
        new Thread(() -> {
            Bitmap bitmap = null;
            try {
                while (avatarImage.getImageReceiver().getBitmap() == null) {
                    Thread.sleep(10);
                }
                bitmap = avatarImage.getImageReceiver().getBitmap();
                File file = new File(AndroidUtilities.getCacheDir().getPath() + File.separator + "user_avatar.jpg");
                if (file.exists())
                    file.delete();
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                out.flush();
                out.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tvAddAccount:
                //                presentFragment()
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    int freeAccount = -1;
                    for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                        if (!UserConfig.getInstance(a).isClientActivated()) {
                            freeAccount = a;
                            break;
                        }
                    }
                    if (freeAccount >= 0) {
//                        presentFragment(new LoginActivity(freeAccount));
                        presentFragment(new LoginContronllerActivity(freeAccount));
                    }
                } else {
                    ToastUtils.show(LocaleController.getString(R.string.visual_call_stop_add_account));
                }
                break;
            case R.id.tvLogout:
                if (getParentActivity() == null) {
                    return;
                }
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                    builder.setMessage(LocaleController.getString("AreYouSureLogout", R.string.AreYouSureLogout));
                    builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                    builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> MessagesController.getInstance(currentAccount).performLogout(1));
                    builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                    showDialog(builder.create());
                } else {
                    ToastUtils.show(LocaleController.getString(R.string.visual_call_stop_login_out));
                }
                break;
            case R.id.flQRCode:
                QrCodeActivity qrCodeActivity = new QrCodeActivity(getUserConfig().getClientUserId());
                presentFragment(qrCodeActivity);
                break;
            case R.id.llInfoLayout:
                presentFragment(new ChangeNameActivity());
                break;
            case R.id.llUsername:
                AlertDialog.Builder ub = new AlertDialog.Builder(getParentActivity());
                ub.setTitle(LocaleController.getString(R.string.AppName));
                ub.setMessage(LocaleController.getString(R.string.ChangeAppNameCodeTips));
                ub.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                ub.setPositiveButton(LocaleController.getString(R.string.Modify), (dialog, which) -> presentFragment(new ChangeUsernameActivity()));
                showDialog(ub.create());
                break;
            case R.id.tvBioText:
                if (userInfo != null) {
                    presentFragment(new ChangeBioActivity());
                }
                break;
            case R.id.llChangeNumber:
                presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_CHANGE_PHONE_NUMBER));
                break;
            case R.id.avatarImage:
                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
                if (user == null) {
                    user = UserConfig.getInstance(currentAccount).getCurrentUser();
                }
                if (user == null) {
                    return;
                }
                imageUpdater.openMenu(user.photo != null && user.photo.photo_big != null && !(user.photo instanceof TLRPC.TL_userProfilePhotoEmpty), () -> MessagesController.getInstance(currentAccount).deleteUserPhoto(null));
                break;
            case R.id.llChangeBirthday:
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString(R.string.AppName));
                builder.setMessage(LocaleController.getString(R.string.UserBirthOnlyCanModifyOnceContuine));
                builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                builder.setPositiveButton(LocaleController.getString(R.string.Confirm), (dialog, which) -> showSelectBirthDialog());
                showDialog(builder.create());
                break;
        }
    }

    @Override
    public boolean onLongClick(View v) {
        if (v.getId() == R.id.llUsername) {
            if (userInfo != null && userInfo.user != null && !TextUtils.isEmpty(userInfo.user.username)) {
                AndroidUtilities.addToClipboard("@" + userInfo.user.username);
                ToastUtils.show(R.string.TextCopied);
                return true;
            }
        }
        return false;
    }

    private void showAvatarProgress(boolean show, boolean animated) {
        if (avatarOverly == null) {
            return;
        }
        if (avatarAnimation != null) {
            avatarAnimation.cancel();
            avatarAnimation = null;
        }
        if (animated) {
            avatarAnimation = new AnimatorSet();
            if (show) {
                avatarProgressView.setVisibility(View.VISIBLE);
                ivCamera.setVisibility(View.GONE);
                //avatarAnimation.playTogether(ObjectAnimator.ofFloat(avatarEditor, View.ALPHA, 0.0f), ObjectAnimator.ofFloat(avatarProgressView, View.ALPHA, 1.0f));
            } else {
                //avatarEditor.setVisibility(View.VISIBLE);
                //avatarAnimation.playTogether(ObjectAnimator.ofFloat(avatarEditor, View.ALPHA, 1.0f), ObjectAnimator.ofFloat(avatarProgressView, View.ALPHA, 0.0f));
            }
            avatarAnimation.setDuration(180);
            avatarAnimation.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (avatarAnimation == null) {
                        return;
                    }
                    if (!show) {
                        avatarProgressView.setVisibility(View.INVISIBLE);
                        ivCamera.setVisibility(View.VISIBLE);
                    }
                    avatarAnimation = null;
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    avatarAnimation = null;
                }
            });
            avatarAnimation.start();
        } else {
            if (show) {
                avatarProgressView.setAlpha(1.0f);
                avatarProgressView.setVisibility(View.VISIBLE);
                ivCamera.setVisibility(View.GONE);
            } else {
                avatarProgressView.setAlpha(0.0f);
                avatarProgressView.setVisibility(View.INVISIBLE);
                ivCamera.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void didUploadPhoto(TLRPC.InputFile file, TLRPC.PhotoSize bigSize, TLRPC.PhotoSize smallSize) {
        AndroidUtilities.runOnUIThread(() -> {
            if (file != null) {
                TLRPC.TL_photos_uploadProfilePhoto req = new TLRPC.TL_photos_uploadProfilePhoto();
                req.file = file;
                ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                    if (error == null) {
                        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
                        if (user == null) {
                            user = UserConfig.getInstance(currentAccount).getCurrentUser();
                            if (user == null) {
                                return;
                            }
                            MessagesController.getInstance(currentAccount).putUser(user, false);
                        } else {
                            UserConfig.getInstance(currentAccount).setCurrentUser(user);
                        }
                        TLRPC.TL_photos_photo photo = (TLRPC.TL_photos_photo) response;
                        ArrayList<TLRPC.PhotoSize> sizes = photo.photo.sizes;
                        TLRPC.PhotoSize small = FileLoader.getClosestPhotoSizeWithSize(sizes, 150);
                        TLRPC.PhotoSize big = FileLoader.getClosestPhotoSizeWithSize(sizes, 800);
                        user.photo = new TLRPC.TL_userProfilePhoto();
                        user.photo.photo_id = photo.photo.id;
                        if (small != null) {
                            user.photo.photo_small = small.location;
                        }
                        if (big != null) {
                            user.photo.photo_big = big.location;
                        } else if (small != null) {
                            user.photo.photo_small = small.location;
                        }

                        if (photo != null) {
                            if (small != null && avatar != null) {
                                File destFile = FileLoader.getPathToAttach(small, true);
                                File src = FileLoader.getPathToAttach(avatar, true);
                                src.renameTo(destFile);
                                String oldKey = avatar.volume_id + "_" + avatar.local_id + "@50_50";
                                String newKey = small.location.volume_id + "_" + small.location.local_id + "@50_50";
                                ImageLoader.getInstance().replaceImageInCache(oldKey, newKey, ImageLocation.getForUser(user, false), true);
                            }
                            if (big != null && avatarBig != null) {
                                File destFile = FileLoader.getPathToAttach(big, true);
                                File src = FileLoader.getPathToAttach(avatarBig, true);
                                src.renameTo(destFile);
                            }
                        }

                        MessagesStorage.getInstance(currentAccount).clearUserPhotos(user.id);
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(user);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, false, true);
                    }
                    AndroidUtilities.runOnUIThread(() -> {
                        avatar = null;
                        avatarBig = null;
                        updateUserData();
                        showAvatarProgress(false, true);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                        UserConfig.getInstance(currentAccount).saveConfig(true);
                    });
                });
            } else {
                avatar = smallSize.location;
                avatarBig = bigSize.location;
                avatarImage.setImage(ImageLocation.getForLocal(avatar), "50_50", avatarDrawable, null);
                showAvatarProgress(true, false);
            }
        });
    }

    /**
     * 获取user的完整内容
     */
    private void getFullUser() {
        if (requesting) {
            return;
        }
        requesting = true;
        TLRPCContacts.CL_user_getFulluser req = new TLRPCContacts.CL_user_getFulluser();
        req.inputUser = getMessagesController().getInputUser(UserConfig.getInstance(currentAccount).getCurrentUser());
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, ((response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (!isFinishing() && error == null && response instanceof TLRPCContacts.CL_userFull_v1) {
                mUserFull = (TLRPCContacts.CL_userFull_v1) response;
                if (mUserFull.getExtendBean() != null) {
                    initExtraUserInfoData(mUserFull.getExtendBean());
                    if (mUserFull.getExtendBean().needCompletedUserInfor()) {
                        presentFragment(new ChangePersonalInformationActivity(currentAccount));
                    }
                }
            }
            requesting = false;
        }))), classGuid);
    }

    /**
     * 更新用户的出生，性别等信息
     */
    private void updateUserExtraInformation() {
        TLRPCLogin.TL_account_updateUserDetail req = new TLRPCLogin.TL_account_updateUserDetail();
        long mills = TimeUtils.string2Millis(tvBirthday.getText().toString(), "yyyy-MM-dd");
        req.birthday = (int) (mills / 1000);
        if (req.birthday == 0) return;
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                if (tvBirthday != null && mUserFull != null && mUserFull.getExtendBean() != null) {
                    tvBirthday.setText(TimeUtils.millis2String((long) mUserFull.getExtendBean().birthday * 1000, "yyyy-MM-dd"));
                }
                if (error.text != null) {
                    if (error.text.contains("ALREDY_CHANGE")) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                        builder.setTitle(LocaleController.getString(R.string.AppName));
                        builder.setMessage(LocaleController.getString(R.string.YouHadModifiedOnceCannotModifyAgain));
                        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
                        showDialog(builder.create());
//                        WalletDialogUtil.showSingleBtnWalletDialog(UserInfoActivity.this, LocaleController.getString(R.string.YouHadModifiedOnceCannotModifyAgain), false, null);
                    } else if (error.code == 400 || error.text.contains("rpcerror")) {
                        ToastUtils.show(R.string.SetupFail);
                    } else {
                        ToastUtils.show(LocaleController.getString(R.string.OperationFailedPleaseTryAgain));
                    }
                }
            } else if (response instanceof TLRPC.UserFull) {
                if (tvBirthday != null && mUserFull != null && mUserFull.getExtendBean() != null) {
                    mUserFull.getExtendBean().birthday = (int) (TimeUtils.string2Millis(tvBirthday.getText().toString().trim(), "yyyy-MM-dd") / 1000);
                }
            }
        })), classGuid);
    }

    /**
     * 显示选择出生日期的对话框
     */
    private void showSelectBirthDialog() {
        if (mTimePickerBuilder == null) {
            mTimePickerBuilder = TimeWheelPickerDialog.getDefaultBuilder(getParentActivity(), (date, v) -> {
                String dateStr = TimeUtils.date2String(date, "yyyy-MM-dd");
                tvBirthday.setText(dateStr);
                updateUserExtraInformation();
            });
        }
        if (!TextUtils.isEmpty(tvBirthday.getText() + "")) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(TimeUtils.string2Date(tvBirthday.getText().toString().trim(), "yyyy-MM-dd"));
            mTimePickerBuilder.setDate(calendar);
        } else {
            mTimePickerBuilder.setDate(Calendar.getInstance());
        }
        showDialog(mTimePickerBuilder.build());
    }
}
