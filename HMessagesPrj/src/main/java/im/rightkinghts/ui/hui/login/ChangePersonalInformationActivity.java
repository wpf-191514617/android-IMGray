package im.rightkinghts.ui.hui.login;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.app.protect.AppProtectManager;
import com.blankj.utilcode.util.TimeUtils;
import com.snail.antifake.deviceid.AndroidDeviceIMEIUtil;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.Callback;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.network.NetworkConstant;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.translate.MD5;
import im.rightkinghts.ui.ExternalActionActivity;
import im.rightkinghts.ui.IndexActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ImageUpdater;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.filter.MaxByteLengthFilter;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.OptionsWheelPickerDialog;
import im.rightkinghts.ui.dialogs.TimeWheelPickerDialog;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryRoundButtonDrawable;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.OpenInstallUitl;
import im.rightkinghts.utils.DeviceUtils;
import okhttp3.Call;
import okhttp3.Response;

/**
 * Copyright (C), 2020,
 *
 * @author: S
 * @version: 1.0
 * @create-date: 2020/4/22 10:41
 * @last-modify-date: 2020/4/22 10:41
 * @description: 第一次登录后的用户完善用户信息页面
 */
public class ChangePersonalInformationActivity extends BaseFragment implements ImageUpdater.ImageUpdaterDelegate, NotificationCenter.NotificationCenterDelegate {

    @BindView(R.id.containerAvatar)
    View containerAvatar;
    @BindView(R.id.containerCamera)
    View containerCamera;
    @BindView(R.id.ivCamera)
    ImageView ivCamera;
    @BindView(R.id.tvCamera)
    MryTextView tvCamera;
    @BindView(R.id.ivAvatar)
    BackupImageView ivAvatar;
    @BindView(R.id.ivAvatarProgress)
    RadialProgressView ivAvatarProgress;
    @BindView(R.id.etNickName)
    MryEditText etNickName;
    @BindView(R.id.selectDataOfBirthParent)
    View selectDataOfBirthParent;
    @BindView(R.id.containerGenderSelect)
    View containerGenderSelect;

    @BindView(R.id.selectSexParent)
    View selectSexParent;
    @BindView(R.id.containerMale)
    View containerMale;
    @BindView(R.id.ivMale)
    ImageView ivMale;
    @BindView(R.id.tvMale)
    MryTextView tvMale;
    @BindView(R.id.containerFemale)
    View containerFemale;
    @BindView(R.id.ivFemale)
    ImageView ivFemale;
    @BindView(R.id.tvSelectSex)
    MryTextView tvSelectSex;
    @BindView(R.id.tvFemale)
    MryTextView tvFemale;
    @BindView(R.id.tvSelectDateOfBirth)
    MryTextView tvSelectDateOfBirth;

    @BindView(R.id.tvDate)
    TextView tvDate;
    @BindView(R.id.ivMore)
    ImageView ivMore;
    @BindView(R.id.btnDone)
    MryRoundButton btnDone;


    private String ip;
    private String country;
    private String city;


    private int currentAccount;

    private boolean newAccount;

    private boolean isRegisterUser;

    private ImageUpdater mImageUpdater;

    private AvatarDrawable avatarDrawable;
    //用户头像
    private TLRPC.InputFile mAvatarFile;
    private TLRPC.FileLocation avatar;
    private TLRPC.FileLocation avatarBig;
    private AnimatorSet avatarAnimation;
    private String mCurrentSelectPhotoPath;
    private OptionsWheelPickerDialog.Builder<String> mGenderPickerBulder;

    private String accoutName;
    private String pwdHash;
    private String inviteCode;

    //0代表无性别 ，1代表男，2 代表女
    private int mGender;
    //birthday 为1970年1月1日为标准的时间戳 秒级
    private int mBirth;

    private MryRoundButtonDrawable mDrawableMale, mDrawableFemale;

    private TimeWheelPickerDialog.Builder mTimePickerBuilder;
    //是否应该在第一次选择性别的时候进行一旦选定不可更改的提示
    private boolean mShouldShowGenderDialog = true;
    //是否能够返回
    private boolean mCanGoBack;

    private TLRPC.User mUser;

    private boolean mIsLoginSuccess;


    public ChangePersonalInformationActivity(int currentAccount) {
        this.currentAccount = currentAccount;
        mCanGoBack = false;
        isRegisterUser = false;
    }

    public ChangePersonalInformationActivity(boolean newAccount, int currentAccount, String accoutName, String pwdHash, String inviteCode) {
        this.newAccount = newAccount;
        this.currentAccount = currentAccount;
        this.accoutName = accoutName;
        this.pwdHash = pwdHash;
        this.inviteCode = inviteCode;
        isRegisterUser = true;
        mCanGoBack = true;
    }

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.FileDidUpload);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.FileDidFailUpload);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.FileDidUpload);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.FileDidFailUpload);
        if (ivAvatar != null) {
            ivAvatar.setImageDrawable(null);
        }
        mDrawableMale = null;
        mDrawableFemale = null;
        avatarDrawable = null;
        if (mImageUpdater != null) {
            mImageUpdater.clear();
            mImageUpdater = null;
        }
        mAvatarFile = null;
        avatar = null;
        avatarBig = null;
        mTimePickerBuilder = null;
        if (avatarAnimation != null && (avatarAnimation.isRunning() || avatarAnimation.isStarted())) {
            avatarAnimation.cancel();
        }
        avatarAnimation = null;
        if (etNickName != null && etNameWatcher != null) {
            etNickName.removeTextChangedListener(etNameWatcher);
            etNameWatcher = null;
        }
        super.onFragmentDestroy();
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_change_personal_information, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        actionBar.setTitle(LocaleController.getString(R.string.SignUp));
        useButterKnife();
        initActionBar();
        initView();
        return fragmentView;
    }


    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        if (mCanGoBack) {
            actionBar.setBackButtonImage(R.mipmap.ic_back);
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    super.onItemClick(id);
                    if (id == -1) {
                        if (!back()) {
                            finishFragment();
                        }
                    }
                }
            });
        }
    }


    private void initView() {
        tvCamera.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        MryRoundButtonDrawable containerAvatarBg = new MryRoundButtonDrawable();
        containerAvatarBg.setIsRadiusAdjustBounds(false);
        containerAvatarBg.setCornerRadius(AndroidUtilities.dp(90));
        containerAvatarBg.setStrokeData(AndroidUtilities.dp(2), ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine)));
        containerAvatarBg.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundGray)));

        ivMore.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine), PorterDuff.Mode.SRC_IN));

        btnDone.setPrimaryRadiusAdjustBoundsFillStyle();
        containerAvatar.setBackground(containerAvatarBg);
        ivAvatar.setRoundRadius(AndroidUtilities.dp(90f));
        mImageUpdater = new ImageUpdater();
        mImageUpdater.setSearchAvailable(false);
        mImageUpdater.setUploadAfterSelect(false);
        mImageUpdater.parentFragment = ChangePersonalInformationActivity.this;
        mImageUpdater.delegate = this;
        ivAvatarProgress.setSize(AndroidUtilities.dp(30));
        ivAvatarProgress.setProgressColor(Theme.getColor(Theme.key_progressCircle));
//        etNickName.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), Theme.getColor(Theme.key_windowBackgroundGray)));
        etNickName.setFilters(new InputFilter[]{new MaxByteLengthFilter(), (source, start, end, dest, dstart, dend) -> {
            if (dstart == 0 && source != null && source.toString().contains(" ")) {
                return "";
            }
            return null;
        }});
        etNickName.addTextChangedListener(etNameWatcher);
//        selectDataOfBirthParent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), Theme.getColor(Theme.key_windowBackgroundGray)));
        avatarDrawable = new AvatarDrawable();
        loadCurrentState();
        if (!isRegisterUser) {
            mUser = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
            ivAvatar.setImage(ImageLocation.getForUser(mUser, false), "100_100", avatarDrawable, mUser);
            if (!TextUtils.isEmpty(mUser.first_name)) {
                etNickName.setText(mUser.first_name);
            }
        } else if (mCurrentSelectPhotoPath != null) {
            ivAvatar.setImage(mCurrentSelectPhotoPath, "100_100", avatarDrawable);
        }
        changeGender();

        containerAvatar.setVisibility(BuildVars.ENABLE_SIGN_UP_USER_AVATAR ? View.VISIBLE : View.GONE);
        selectSexParent.setVisibility(BuildVars.ENABLE_SIGN_UP_USER_GENDER ? View.VISIBLE : View.GONE);
        etNickName.setVisibility(BuildVars.ENABLE_SIGN_UP_USER_NICKNAME ? View.VISIBLE : View.GONE);
        selectDataOfBirthParent.setVisibility(BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY ? View.VISIBLE : View.GONE);

    }

    @Override
    public void onResume() {
        super.onResume();
        if (newAccount) {
            ConnectionsManager.getInstance(currentAccount).setAppPaused(false, false);
        }
        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);

    }

    @Override
    public void onPause() {
        super.onPause();
        AndroidUtilities.removeAdjustResize(getParentActivity(), classGuid);
        if (newAccount) {
            ConnectionsManager.getInstance(currentAccount).setAppPaused(true, false);
        }
    }

    @OnClick({R.id.containerAvatar, R.id.containerMale, R.id.containerFemale, R.id.tvDate, R.id.btnDone, R.id.selectSexParent})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.containerAvatar:
                if (mUser != null) {
                    mImageUpdater.openMenu(mUser.photo != null && mUser.photo.photo_big != null && !(mUser.photo instanceof TLRPC.TL_userProfilePhotoEmpty), () -> {
                        MessagesController.getInstance(currentAccount).deleteUserPhoto(null);
                        resetAvatar();
                    });
                } else {
                    mImageUpdater.openMenu(avatar != null, this::resetAvatar);
                }
                break;
            case R.id.containerMale:
                mGender = 1;
                changeGender();
                if (mShouldShowGenderDialog) {
                    mShouldShowGenderDialog = false;
                    needShowAlert(LocaleController.getString(R.string.CannotBeModifiedAfterGenderDetermination), true, null);
                }
                break;
            case R.id.containerFemale:
                mGender = 2;
                changeGender();
                if (mShouldShowGenderDialog) {
                    mShouldShowGenderDialog = false;
                    needShowAlert(LocaleController.getString(R.string.CannotBeModifiedAfterGenderDetermination), true, null);
                }
                break;
            case R.id.tvDate:
                showSelectBirthDialog();
                break;
            case R.id.selectSexParent:
                showSexSelectDialog();
                break;
            case R.id.btnDone:
                check();
                break;
        }
    }

    /**
     * 检测输入信息的完整性
     */
    private void check() {
        if (isRegisterUser) {
            if (accoutName == null) {
                ToastUtils.show(R.string.PleaseEnterAccountName);
                finishFragment();
                return;
            }
            if (pwdHash == null) {
                ToastUtils.show(R.string.PaymentPasswordEnter);
                finishFragment();
                return;
            }
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_AVATAR) {
            if ((isRegisterUser && mAvatarFile == null) || (!isRegisterUser && mUser != null && (mUser.photo == null || mUser.photo.photo_big == null) && mAvatarFile == null)) {
                ToastUtils.show(R.string.PleaseSetYourAvatar);
                return;
            }
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_GENDER) {
            if (mGender == 0) {
                ToastUtils.show(R.string.PleaseSelectGender);
                return;
            }
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_NICKNAME) {
            if (TextUtils.isEmpty(etNickName.getText() + "") || etNickName.getText().toString().trim().replaceAll(" ", "").length() == 0) {
                ToastUtils.show(R.string.PleaseFillInNickName);
                return;
            }
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY) {
            if (mBirth == 0) {
                ToastUtils.show(R.string.PleaseSelectDateOfBirth);
                return;
            }
        }
        if (isRegisterUser) {
            signUp(ip, country, city);
        } else {
            setUserInformation();
        }
    }

    /**
     * 设置用户信息操作
     */
    private void setUserInformation() {
        TLRPCLogin.TL_account_setUserDetail req = new TLRPCLogin.TL_account_setUserDetail();
        req.photo = mAvatarFile;
        req.first_name = clearEndOfStrSpace(etNickName.getText().toString().trim());
        req.sex = mGender;
        req.birthday = mBirth;
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
        int reqId;
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLRPC.UserFull) {
                updateUserData((TLRPC.UserFull) response, progressDialog);
            } else {
                progressDialog.dismiss();
                parseError(error);
            }
        })), classGuid);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, false));
    }

    /**
     * 注册操作
     *
     * @param ip
     * @param country
     * @param city
     */
    private void signUp(String ip, String country, String city) {
        boolean emulator = AndroidDeviceIMEIUtil.isRunOnEmulator(getParentActivity());//特征值判断
        if(BuildVars.DISABLE_EMULATOR_INSTALL&&emulator){
            ToastUtils.show(LocaleController.getString(R.string.OperatingEnvironmentAbnormal));
            return;
        }

        btnDone.setEnabled(false);
        TLRPCLogin.TL_auth_SignUpV1 req = new TLRPCLogin.TL_auth_SignUpV1();
        TLRPC.TL_dataJSON extend = new TLRPC.TL_dataJSON();
        req.extend = extend;
        String uuid = DeviceUtils.getDeviceId(getParentActivity());
        if (NetworkConstant.isA){
            uuid = AppProtectManager.getUniqueID();
        }
        req.phone_uuid = uuid;
        if (BuildVars.ENABLE_SIGN_UP_USER_AVATAR) {
            req.photo = mAvatarFile;
        } else {
            TLRPC.TL_inputFile photo = new TLRPC.TL_inputFile();
            photo.id = 0;
            photo.parts = 0;
            photo.name = "";
            photo.md5_checksum = "";
            req.photo = photo;
        }
        try {
            if (BuildVars.ENABLE_SIGN_UP_USER_NICKNAME) {
                req.first_name = clearEndOfStrSpace(etNickName.getText().toString().trim());
            } else {
                req.first_name = "User_" + MD5.md5(accoutName.substring(0, 3));
            }
        } catch (Exception e) {
            FileLog.e(getClass().getName(), "sn fn error: ", e);
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_GENDER) {
            req.sex = mGender;
        } else {
            req.sex = 0;
        }
        if (BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY) {
            req.birthday = mBirth;
        } else {
            req.birthday = 0;
        }
        req.user_name = accoutName;
        req.password_hash = pwdHash;
        JSONObject extendJson = new JSONObject();
        if (!TextUtils.isEmpty(inviteCode)) {
            extendJson.put("ProxyCode", inviteCode);
        }
        if (!TextUtils.isEmpty(ip)) {
            extendJson.put("ip", ip);
        }
        if (!TextUtils.isEmpty(country)) {
            extendJson.put("country", country);
        }
        if (!TextUtils.isEmpty(city)) {
            extendJson.put("city", city);
        }
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            extendJson.put("Op_channel", OpenInstallUitl.getInstance().getOpenChannel());
        }
        if (NetworkConstant.isA){
            extendJson.put("macAddress", AppProtectManager.getUniqueID());
        }else {
            extendJson.put("macAddress", DeviceUtils.getDeviceId(getParentActivity()));
        }
        extendJson.put("devUuid", DeviceUtils.getDeviceId(getParentActivity()));

        FileLog.d(ChangePersonalInformationActivity.class.getSimpleName(), "extj = " + (extendJson != null ? extendJson.toJSONString() : "null"));
        req.extend = new TLRPC.TL_dataJSON();
        req.extend.data = extendJson.toJSONString();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
        int reqId;
//        Log.e("debug", "req==" + JSONObject.toJSONString(req));
        long time = System.currentTimeMillis();
        Log.e("debug", "start==" + JSONObject.toJSONString(req));
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            progressDialog.dismiss();
            Log.e("debug", "end==" + (System.currentTimeMillis() - time));
            Log.e("debug", "error==" + error);
            if (error == null && response instanceof TLRPC.TL_auth_authorization) {
                onAuthSuccess((TLRPC.TL_auth_authorization) response);
            } else {
                parseError(error);
                btnDone.setEnabled(true);
            }
        }), ConnectionsManager.RequestFlagWithoutLogin | ConnectionsManager.RequestFlagFailOnServerErrors), classGuid);
        progressDialog.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequest(reqId, false);
            btnDone.setEnabled(true);
        });
    }

    /**
     * 修改性别的勾选效果
     */
    private void changeGender() {
        if (mDrawableMale == null) {
            mDrawableMale = new MryRoundButtonDrawable();
        }
        if (mDrawableFemale == null) {
            mDrawableFemale = new MryRoundButtonDrawable();
        }
        if (mGender == 1) {
            mDrawableMale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
            mDrawableMale.setIsRadiusAdjustBounds(true);
            mDrawableMale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_actionBarTabUnactiveText)));
            containerMale.setBackground(mDrawableMale);
            ivMale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN));
            tvMale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));

            mDrawableFemale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine)));
            mDrawableFemale.setIsRadiusAdjustBounds(true);
            mDrawableFemale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
            containerFemale.setBackground(mDrawableFemale);
            ivFemale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6), PorterDuff.Mode.SRC_IN));
            tvFemale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6));
        } else if (mGender == 2) {
            mDrawableMale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine)));
            mDrawableMale.setIsRadiusAdjustBounds(true);
            mDrawableMale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
            containerMale.setBackground(mDrawableMale);
            ivMale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6), PorterDuff.Mode.SRC_IN));
            tvMale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6));

            mDrawableFemale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
            mDrawableFemale.setIsRadiusAdjustBounds(true);
            mDrawableFemale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_actionBarTabUnactiveText)));
            containerFemale.setBackground(mDrawableFemale);
            ivFemale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN));
            tvFemale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        } else {
            mDrawableMale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine)));
            mDrawableMale.setIsRadiusAdjustBounds(true);
            mDrawableMale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
            containerMale.setBackground(mDrawableMale);
            ivMale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6), PorterDuff.Mode.SRC_IN));
            tvMale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6));

            mDrawableFemale.setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine)));
            mDrawableFemale.setIsRadiusAdjustBounds(true);
            mDrawableFemale.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
            containerFemale.setBackground(mDrawableFemale);
            ivFemale.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6), PorterDuff.Mode.SRC_IN));
            tvFemale.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6));
        }
        changeBtnEnbale();
    }

    /**
     * 开始上传头像
     */
    private void startUploadAvatarPhoto() {
        if (avatarBig != null) {
            MessagesController.getInstance(currentAccount).uploadAvatar(avatarBig);
            showAvatarProgress(true, true);
        }
    }

    @Override
    public void didSelectPhotos(ArrayList<SendMessagesHelper.SendingMediaInfo> photos, boolean notify, int scheduleDate) {
        if (photos != null) {
            mCurrentSelectPhotoPath = photos.get(0).path;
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
                        updateUserData(null, null);
                        showAvatarProgress(false, true);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                        UserConfig.getInstance(currentAccount).saveConfig(true);
                    });
                });
            } else {
                avatar = smallSize.location;
                avatarBig = bigSize.location;
                ivAvatar.setImage(ImageLocation.getForLocal(avatar), "87_87", avatarDrawable, null);
                startUploadAvatarPhoto();
            }
        });
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.FileDidUpload) {
            if (args != null && args.length >= 2) {
                mAvatarFile = (TLRPC.InputFile) args[1];
                showAvatarProgress(false, true);
                changeBtnEnbale();
                if (!isRegisterUser && mUser != null) {

                }
            }
        } else if (id == NotificationCenter.FileDidFailUpload) {
            showAvatarProgress(false, false);
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setTitle(LocaleController.getString(R.string.AppName));
            builder.setMessage(LocaleController.getString(R.string.TipsFailedToUploadAvatarTryAgain));
            builder.setPositiveButton(LocaleController.getString(R.string.Retry), (dialog, which) -> startUploadAvatarPhoto());
            builder.setNegativeButton(LocaleController.getString(R.string.Cancel), (dialog, which) -> resetAvatar());
            builder.setOnDismissListener(dialog -> resetAvatar());
            showDialog(builder.create());
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (mImageUpdater != null) {
            mImageUpdater.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResultFragment(requestCode, permissions, grantResults);
        if (grantResults != null && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 19) {
                mImageUpdater.openCamera();
            } else if (requestCode == 4) {
                mImageUpdater.openGallery();
            }
        }
    }

    /**
     * 重置头像
     */
    private void resetAvatar() {
        mAvatarFile = null;
        avatar = null;
        avatarBig = null;
        showAvatarProgress(false, true);
        ivAvatar.setImage(null, null, avatarDrawable, null);
        containerCamera.setVisibility(View.VISIBLE);
        changeBtnEnbale();
    }

    /**
     * 显示正在上传头像的圆形进度条
     */
    private void showAvatarProgress(boolean show, boolean animated) {
        if (containerCamera == null) {
            return;
        }
        if (avatarAnimation != null) {
            avatarAnimation.cancel();
            avatarAnimation = null;
        }
        if (animated) {
            avatarAnimation = new AnimatorSet();
            if (show) {
                ivAvatarProgress.setVisibility(View.VISIBLE);

                avatarAnimation.playTogether(ObjectAnimator.ofFloat(containerCamera, View.ALPHA, 0.0f), ObjectAnimator.ofFloat(ivAvatarProgress, View.ALPHA, 1.0f));
            } else {
                containerCamera.setVisibility(View.VISIBLE);

                avatarAnimation.playTogether(ObjectAnimator.ofFloat(containerCamera, View.ALPHA, 1.0f), ObjectAnimator.ofFloat(ivAvatarProgress, View.ALPHA, 0.0f));
            }
            avatarAnimation.setDuration(180);
            avatarAnimation.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (avatarAnimation == null || containerCamera == null) {
                        return;
                    }
                    if (show) {
                        containerCamera.setVisibility(View.INVISIBLE);
                    } else {
                        ivAvatarProgress.setVisibility(View.INVISIBLE);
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
                containerCamera.setAlpha(1.0f);
                containerCamera.setVisibility(View.INVISIBLE);
                ivAvatarProgress.setAlpha(1.0f);
                ivAvatarProgress.setVisibility(View.VISIBLE);
            } else {
                containerCamera.setAlpha(1.0f);
                containerCamera.setVisibility(View.VISIBLE);
                ivAvatarProgress.setAlpha(0.0f);
                ivAvatarProgress.setVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * 登录成功后的操作
     */
    @SuppressLint("ApplySharedPref")
    private void onAuthSuccess(TLRPC.TL_auth_authorization res) {
        mIsLoginSuccess = true;
        ConnectionsManager.getInstance(currentAccount).setUserId(res.user.id);
        UserConfig.getInstance(currentAccount).clearConfig();
        MessagesController.getInstance(currentAccount).cleanup();
        UserConfig.getInstance(currentAccount).syncContacts = false;
        UserConfig.getInstance(currentAccount).setCurrentUser(res.user);
        UserConfig.getInstance(currentAccount).saveConfig(true);
        MessagesStorage.getInstance(currentAccount).cleanup(true);
        ArrayList<TLRPC.User> users = new ArrayList<>();
        users.add(res.user);
        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, true, true);
        MessagesController.getInstance(currentAccount).putUser(res.user, false);
        ContactsController.getInstance(currentAccount).checkAppAccount();
        MessagesController.getInstance(currentAccount).checkProxyInfo(true);
        ConnectionsManager.getInstance(currentAccount).updateDcSettings();
//        AndroidUtilities.runOnUIThread(() -> GcmPushListenerService.sendUPushRegistrationToServer(ApplicationLoader.strDeviceKey));
        clearCurrentState();
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstallUitl.reportRegister();
            OpenInstallUitl.reportEffectPoint("sign_up_success", 1);
        }
        if (getParentActivity() instanceof LaunchActivity) {
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.appDidLogIn);
            if (newAccount) {
                newAccount = false;
                ((LaunchActivity) getParentActivity()).switchToAccount(currentAccount, true);
                finishFragment();
            } else {
                // modified by J 2019/10/14 17:40
                // desc: 修改登录成功后跳转的界面
                //presentFragment(new DialogsActivity(null), true);
                presentFragment(new IndexActivity(), true);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
            }
        } else if (getParentActivity() instanceof ExternalActionActivity) {
            ((ExternalActionActivity) getParentActivity()).onFinishLogin();
        }
    }

    private void updateUserData(TLRPC.UserFull userFull, AlertDialog progressDialog) {
        if (userFull == null) return;
        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
        if (user == null) {
            return;
        }
        TLRPC.User newUser = userFull.user;
        if (newUser == null) return;
        if (user != null) {
            user.first_name = newUser.first_name;
            user.last_name = newUser.last_name;
            user.photo = newUser.photo;
            if (user.photo != null) {
                if (user.photo.photo_small != null && avatar != null) {
                    File destFile = FileLoader.getPathToAttach(user.photo.photo_small, true);
                    File src = FileLoader.getPathToAttach(avatar, true);
                    src.renameTo(destFile);
                    String oldKey = avatar.volume_id + "_" + avatar.local_id + "@50_50";
                    String newKey = user.photo.photo_small.volume_id + "_" + user.photo.photo_small.local_id + "@50_50";
                    ImageLoader.getInstance().replaceImageInCache(oldKey, newKey, ImageLocation.getForUser(user, false), true);
                }
                if (user.photo.photo_big != null && avatarBig != null) {
                    File destFile = FileLoader.getPathToAttach(user.photo.photo_big, true);
                    File src = FileLoader.getPathToAttach(avatarBig, true);
                    src.renameTo(destFile);
                }
            }
            MessagesStorage.getInstance(currentAccount).clearUserPhotos(user.id);
            ArrayList<TLRPC.User> users = new ArrayList<>();
            users.add(user);
            MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, false, true);
        }
        if (user != null && user.photo instanceof TLRPC.TL_userProfilePhoto) {
            saveImage(progressDialog);
        } else {
            ToastUtils.show(R.string.SetupSuccess);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
            UserConfig.getInstance(currentAccount).saveConfig(true);
            finishFragment();
        }
    }

    @SuppressLint("CheckResult")
    private void saveImage(AlertDialog progressDialog) {
        Utilities.stageQueue.postRunnable(() -> {
            Bitmap bitmap = null;
            try {
                while (ivAvatar.getImageReceiver().getBitmap() == null) {
                    Thread.sleep(10);
                }
                bitmap = ivAvatar.getImageReceiver().getBitmap();
                File file = new File(AndroidUtilities.getCacheDir().getPath() + File.separator + "user_avatar.jpg");
                if (file.exists()) file.delete();
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                out.flush();
                out.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            AndroidUtilities.runOnUIThread(() -> {
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
                ToastUtils.show(R.string.SetupSuccess);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                UserConfig.getInstance(currentAccount).saveConfig(true);
                finishFragment();
            });
        });
    }

    /**
     * 去掉文字末尾的空格
     */
    private String clearEndOfStrSpace(String str) {
        if (str != null && str.length() > 0) {
            if (str.charAt(str.length() - 1) == ' ') {
                str = str.substring(0, str.length() - 1);
                return clearEndOfStrSpace(str);
            }
        }
        return str;
    }

    /**
     * 解析并弹窗提示错误信息
     *
     * @param error 错误信息
     */
    private void parseError(TLRPC.TL_error error) {
        if (error.text.contains("PHONE_NUMBER_INVALID")) {
            needShowAlert(LocaleController.getString(R.string.InvalidPhoneNumber), true, null);
        } else if (error.text.contains("PHONE_CODE_EMPTY") || error.text.contains("PHONE_CODE_INVALID")) {
            needShowAlert(LocaleController.getString(R.string.InvalidCode), true, null);
            finishFragment();
        }
        /*else if (error.text.contains("PHONE_CODE_EXPIRED")) {
            needShowAlert(LocaleController.getString(R.string.LeaveTooLongPleaseReGetVerifyCode), false, (dialog, which) -> finishFragment());
        }*/
        else if (error.text.contains("FIRSTNAME_INVALID")) {
            needShowAlert(LocaleController.getString(R.string.InvalidName), true, null);
        } else if (error.text.contains("LASTNAME_INVALID")) {
            needShowAlert(LocaleController.getString(R.string.InvalidNickname), true, null);
        } else if (error.text.contains("FIRSTNAME_LASTNAME_EMPTY")) {
            needShowAlert(LocaleController.getString(R.string.EmptyNameTips), true, null);
        } else if (error.text.contains("PHOTO_CHECK_FEAILED")) {
            needShowAlert(LocaleController.getString(R.string.FailedToSetAvatarVerification), true, null);
        } else if (error.text.contains("ALREDY_CHANGE")) {
            needShowAlert(LocaleController.getString(R.string.InformationModified), true, null);
        } else if (error.text.contains("NAME_TOO_LONG")) {
            needShowAlert(LocaleController.getString(R.string.NickNameIsTooLongAndPleaseTryAgainAfterModified), true, null);
        } else if (error.text.contains("PHONE_NUMBER_OCCUPIED")) {
            needShowAlert(LocaleController.formatString("ChangePhoneNumberOccupied", R.string.ChangePhoneNumberOccupied, accoutName), true, null);
        } else if (error.text.contains("PROXYCODE_INVALID")) {
            needShowAlert(LocaleController.getString("ProxyCodeInvalid", R.string.ProxyCodeInvalid), true, null);
        } else if (error.text.contains("IPORDE_LIMIT")) {
            needShowAlert(LocaleController.getString("IpOrDeLimit", R.string.IpOrDeLimit), true, null);
        } else if (error.text.equals("INTERNAL")) {
            needShowAlert(LocaleController.getString("InternalError", R.string.InternalError), true, null);
        } else if (error.text.contains("FLOOD_WAIT")) {
            needShowAlert(LocaleController.getString(R.string.FloodWait), true, null);
        } else if (error.text.contains("UUID_REG_ERROR")) {
            needShowAlert(LocaleController.getString(R.string.NonRegisteredDeviceLogin), true, null);
        } else {
            needShowAlert(LocaleController.getString(R.string.OperationFailedPleaseTryAgain), true, null);
        }
    }

    /**
     * 显示弹窗
     *
     * @param text 提示文字信息
     */
    private void needShowAlert(String text, boolean canCancel, DialogInterface.OnClickListener onClickListener) {
        if (text == null || getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setMessage(text);
        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), onClickListener);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(canCancel);
        dialog.setCanceledOnTouchOutside(canCancel);
        showDialog(dialog);
    }

    /**
     * 读取保存的临时登录信息
     */
    @SuppressLint("SetTextI18n")
    private void loadCurrentState() {
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
        String nickName = preferences.getString(getCurrentSpKey("user_name"), null);
        if (nickName != null && etNickName != null) {
            etNickName.setText(nickName);
        }
        mBirth = preferences.getInt(getCurrentSpKey("user_birth"), 0);
        if (tvSelectDateOfBirth != null && mBirth != 0) {
            tvSelectDateOfBirth.setText(TimeUtils.millis2String((long) mBirth * 1000, "yyyy-MM-dd") + "");
        }
        mGender = preferences.getInt(getCurrentSpKey("user_gender"), 0);
        long user_avatar_id = preferences.getLong(getCurrentSpKey("user_avatar_id"), -1);
        int user_avatar_parts = preferences.getInt(getCurrentSpKey("user_avatar_parts"), -1);
        String user_avatar_name = preferences.getString(getCurrentSpKey("user_avatar_name"), null);
        String user_avatar_md5_checksum = preferences.getString(getCurrentSpKey("user_avatar_md5_checksum"), null);
        mCurrentSelectPhotoPath = preferences.getString(getCurrentSpKey("current_select_photo_path"), null);
        if (user_avatar_id != -1 && user_avatar_parts != -1 && user_avatar_name != null && user_avatar_md5_checksum != null && mCurrentSelectPhotoPath != null) {
            if (mAvatarFile == null) {
                mAvatarFile = new TLRPC.TL_inputFile();
            }
            mAvatarFile.id = user_avatar_id;
            mAvatarFile.parts = user_avatar_parts;
            mAvatarFile.name = user_avatar_name;
            mAvatarFile.md5_checksum = user_avatar_md5_checksum;
        }
    }

    /**
     * 保存临时数据
     */
    private void saveCurrentState() {
        if (mIsLoginSuccess || pwdHash == null) return;
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        if (etNickName != null && !TextUtils.isEmpty(etNickName.getText() + "")) {
            editor.putString(getCurrentSpKey("user_name"), etNickName.getText().toString().trim());
        }
        if (mBirth != 0) {
            editor.putInt(getCurrentSpKey("user_birth"), mBirth);
        }
        if (mGender != 0) {
            editor.putInt(getCurrentSpKey("user_gender"), mGender);
        }
        if (mAvatarFile != null && mCurrentSelectPhotoPath != null) {
            editor.putLong(getCurrentSpKey("user_avatar_id"), mAvatarFile.id);
            editor.putInt(getCurrentSpKey("user_avatar_parts"), mAvatarFile.parts);
            editor.putString(getCurrentSpKey("user_avatar_name"), mAvatarFile.name);
            editor.putString(getCurrentSpKey("user_avatar_md5_checksum"), mAvatarFile.md5_checksum);
            editor.putString(getCurrentSpKey("current_select_photo_path"), mCurrentSelectPhotoPath);
        }
        editor.apply();
    }

    /**
     * 清除临时保存的登录信息
     */
    private void clearCurrentState() {
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();
    }

    private String getCurrentSpKey(String key) {
        if (accoutName == null) {
            return key;
        }
        return accoutName + key;
    }

    /**
     * 显示选择出生日期的对话框
     */
    private void showSelectBirthDialog() {
        if (mTimePickerBuilder == null) {
            mTimePickerBuilder = TimeWheelPickerDialog.getDefaultBuilder(getParentActivity(), (date, v) -> {
                String dateStr = TimeUtils.date2String(date, "yyyy-MM-dd");
                tvSelectDateOfBirth.setText(dateStr);
                long mills = TimeUtils.string2Millis(dateStr, "yyyy-MM-dd");
                mBirth = (int) (mills / 1000);
                dismissCurrentDialog();
                changeBtnEnbale();
            });
        }
        if (!TextUtils.isEmpty(tvSelectDateOfBirth.getText() + "")) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(TimeUtils.string2Date(tvSelectDateOfBirth.getText().toString().trim(), LocaleController.getString(R.string.formatterStandardYearMonthDay)));
            mTimePickerBuilder.setDate(calendar);
        } else {
            mTimePickerBuilder.setDate(Calendar.getInstance());
        }
        showDialog(mTimePickerBuilder.build());
    }


    public void showSexSelectDialog() {
        if (mGenderPickerBulder == null) {
            final List<String> data = new ArrayList<>(Arrays.asList(LocaleController.getString(R.string.PassportFemale), LocaleController.getString(R.string.PassportMale)));
            mGenderPickerBulder = OptionsWheelPickerDialog.getDefaultBuilder(getParentActivity(), (options1, options2, options3, v) -> {
                mGender = options1 == 0 ? 2 : 1;
                tvSelectSex.setText(mGender == 2 ? LocaleController.getString(R.string.PassportFemale) : LocaleController.getString(R.string.PassportMale));
                changeBtnEnbale();
            });
            mGenderPickerBulder.setPicker(data);
        }
        showDialog(mGenderPickerBulder.build());
    }

    /**
     * 改变按钮状态
     */
    private void changeBtnEnbale() {
        if (btnDone == null || etNickName == null) return;
        boolean tag = true;
        if (isRegisterUser) {
            if (accoutName != null) {
                if (pwdHash != null) {
                    if (BuildVars.ENABLE_SIGN_UP_USER_AVATAR && mAvatarFile == null) {
                        tag = false;
                    } else if (BuildVars.ENABLE_SIGN_UP_USER_NICKNAME && (etNickName == null || etNickName.getText() == null || etNickName.length() == 0)) {
                        tag = false;
                    } else if (BuildVars.ENABLE_SIGN_UP_USER_GENDER && mGender == 0) {
                        tag = false;
                    } else if (BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY && mBirth == 0) {
                        tag = false;
                    }
                }
            }
        } else {
            if (mUser != null) {
                if (BuildVars.ENABLE_SIGN_UP_USER_AVATAR && ((mUser.photo == null || mUser.photo.photo_big == null) && mAvatarFile == null)) {
                    tag = false;
                } else if (BuildVars.ENABLE_SIGN_UP_USER_NICKNAME && (etNickName == null || etNickName.getText() == null || etNickName.length() == 0)) {
                    tag = false;
                } else if (BuildVars.ENABLE_SIGN_UP_USER_GENDER && mGender == 0) {
                    tag = false;
                } else if (BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY && mBirth == 0) {
                    tag = false;
                }
            }
        }
        btnDone.setEnabled(tag);
    }

    /**
     * 返回的拦截
     */
    private boolean back() {
        if (mCanGoBack) {
            if (mAvatarFile != null || mBirth != 0 || mGender != 0 || !(TextUtils.isEmpty(etNickName.getText() + ""))) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                builder.setMessage(LocaleController.getString("AreYouSureRegistration", R.string.AreYouSureRegistration));
                builder.setNegativeButton(LocaleController.getString("Stop", R.string.Stop), (dialogInterface, i) -> {
                    saveCurrentState();
                    finishFragment();
                });
                builder.setPositiveButton(LocaleController.getString("Continue", R.string.Continue), null);
                showDialog(builder.create());
                return true;
            }
        }
        //老用户必须完善资料
        else {
            return true;
        }
        return false;
    }

    @Override
    protected AnimatorSet onCustomTransitionAnimation(boolean isOpen, Runnable callback) {
//        if (newAccount) {
        AnimatorSet set = new AnimatorSet();
        int parentHeight = getParentLayout().getHeight();
        int actionBarHeight = actionBar.getHeight();
        if (isOpen) {
            set.playTogether(ObjectAnimator.ofFloat(actionBar, View.TRANSLATION_Y, parentHeight, 0), ObjectAnimator.ofFloat(actionBar, View.ALPHA, 0f, 1f), ObjectAnimator.ofFloat(fragmentView, View.TRANSLATION_Y, parentHeight + actionBarHeight, 0), ObjectAnimator.ofFloat(fragmentView, View.ALPHA, 0f, 1f));
        } else {
            set.playTogether(ObjectAnimator.ofFloat(actionBar, View.TRANSLATION_Y, 0, parentHeight), ObjectAnimator.ofFloat(actionBar, View.ALPHA, 1f, 0f), ObjectAnimator.ofFloat(fragmentView, View.TRANSLATION_Y, 0, parentHeight + actionBarHeight), ObjectAnimator.ofFloat(fragmentView, View.ALPHA, 1f, 0f));
        }
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
            }

            @Override
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                if (isOpen) {
                    actionBar.setTranslationY(parentHeight);
                    fragmentView.setTranslationY(parentHeight + actionBarHeight);
                }
            }
        });
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.setDuration(300);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (callback != null) {
                    callback.run();
                }
            }
        });
        set.start();
        return set;
//        return null;
//        }
//        return super.onCustomTransitionAnimation(isOpen, callback);
    }

    @Override
    public boolean onBackPressed() {
        if (back()) {
            return false;
        }
        return super.onBackPressed();
    }

    @Override
    public void saveSelfArgs(Bundle args) {
        if (mImageUpdater != null && mImageUpdater.currentPicturePath != null) {
            args.putString("path", mImageUpdater.currentPicturePath);
        }
    }

    @Override
    public void restoreSelfArgs(Bundle args) {
        if (mImageUpdater != null) {
            mImageUpdater.currentPicturePath = args.getString("path");
        }
    }

    @Override
    public boolean canBeginSlide() {
        return false;
    }

    private TextWatcher etNameWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {

        }

        @Override
        public void afterTextChanged(Editable s) {
            changeBtnEnbale();
        }
    };
}