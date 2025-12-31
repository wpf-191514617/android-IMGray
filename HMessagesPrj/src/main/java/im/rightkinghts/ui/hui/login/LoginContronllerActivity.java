package im.rightkinghts.ui.hui.login;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.utils.widget.ImageFilterView;

import com.alibaba.fastjson.JSONObject;
import com.blankj.utilcode.util.ScreenUtils;
import com.blankj.utilcode.util.SpanUtils;
import com.snail.antifake.deviceid.AndroidDeviceIMEIUtil;

import java.util.ArrayList;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.RegexUtils;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.network.NetWorkManager;
import im.rightkinghts.network.NetworkConstant;
import im.rightkinghts.network.OSSChat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.translate.MD5;
import im.rightkinghts.ui.ExternalActionActivity;
import im.rightkinghts.ui.IndexActivity;
import im.rightkinghts.ui.IpChangeActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.WebviewActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.SlideView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.dialogs.AuthorizationCodeCheckDialog;
import im.rightkinghts.ui.dialogs.TwoPasswordCheckDialog;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryCheckBox;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.OpenInstallUitl;
import im.rightkinghts.utils.DeviceUtils;
import im.rightkinghts.utils.VerifyCodeUtils;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/15 09:48
 * @last-modified-date: 2021/7/15 09:48
 * @description: 登录页面，默认进来是使用密码登录，可以在密码登录和短信验证码登录之间进行切换
 */
public class LoginContronllerActivity extends LoginContronllerBaseActivity implements NotificationCenter.NotificationCenterDelegate {

    //actionBar右侧文字按钮
    private ActionBarMenuItem rightMenuItem;

    private VideoView videoView;

    protected boolean mIsLoginSuccess;

    //当前页面类型，支持2种
    private int contronllerType;

    public TextView backupIpAddressLog;

    public LoginContronllerActivity() {
        this(UserConfig.selectedAccount, null);
    }


    public LoginContronllerActivity(int account) {
        this(account, null);
    }

    /**
     * @param account 当前分配的账户下标
     */
    public LoginContronllerActivity(int account, Bundle args) {
        super(account, args);
    }

    @Override
    public boolean onFragmentCreate() {
        boolean tag = super.onFragmentCreate();
        if (tag) {
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.appDidLogIn);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.getBackupIpStatus);
        }

        return tag;
    }

    @SuppressLint("RtlHardcoded")
    @Override
    protected void initActionBar() {
        rightMenuItem = null;
        actionBar.setAddToContainer(false);
        actionBar.setBackgroundColor(0);
//        actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSelector), false);
        actionBar.setItemsBackgroundColor(0, false);
        actionBar.setItemsColor(0xffffffff, false);
        actionBar.setCastShadows(false);
        actionBarContainer = new FrameLayout(getParentActivity());
        actionBarContainer.setBackgroundColor(0);
        rootView.addView(actionBarContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
        actionBarContainer.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));

        if (BuildVars.ENABLE_ME_ONLINE_SERVICE) {
            ActionBarMenu menu = actionBar.createMenu();
            menu.addItem(1, LocaleController.getString("OnlineService", R.string.OnlineService));
        }
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                super.onItemClick(id);
                if (id == -1) {
                    if (actionBar.getBackButton() != null && actionBar.getBackButton().getVisibility() == View.VISIBLE) {
                        if (onBackPressed()) {
                            finishFragment();
                        }
                    }
                } else if (id == 1) {
                    getServerUrl();
                }
            }
        });
        // 显示获取备用ip日志
        backupIpAddressLog = new TextView(getParentActivity());
        backupIpAddressLog.setTextColor(getParentActivity().getResources().getColor(R.color.black));
        backupIpAddressLog.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        ((FrameLayout) fragmentView).addView(backupIpAddressLog, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 16, 160, 16, 16));

    }

    private void getServerUrl() {
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
        OSSChat.getInstance().sendOSSRequest(new OSSChat.OSSChatCallback() {
            @Override
            public void onSuccess(String url) {
                progressDialog.dismiss();
                Log.d("bond", "客服链接 = " + url);
//                presentFragment(DiscoveryJumpToPage.toPage("联系客服", url));
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.putExtra(android.provider.Browser.EXTRA_CREATE_NEW_TAB, true);
                intent.putExtra(android.provider.Browser.EXTRA_APPLICATION_ID, getParentActivity().getPackageName());
                getParentActivity().startActivity(intent);
            }

            @Override
            public void onFail() {
                progressDialog.dismiss();
                ToastUtils.show("获取客服链接失败");
            }
        });
    }

    @Override
    protected void initView() {
        initVideoView();
        pages = new ThisView[2];
        toPage(0, false, getArguments(), false);
    }

    @Override
    protected void initPages(int newPageIndex) {
        if (pages[newPageIndex] == null) {
            if (BuildVars.ENABLE_SIGN_UP_PAGE_IS_FIRST) {
                if (newPageIndex == 0) {
                    pages[newPageIndex] = new RegisterView(getParentActivity());
                } else {
                    pages[newPageIndex] = new PasswordView(getParentActivity());
                }
            } else {
                if (newPageIndex == 0) {
                    pages[newPageIndex] = new PasswordView(getParentActivity());
                } else {
                    pages[newPageIndex] = new RegisterView(getParentActivity());
                }
            }
        }
    }

    @Override
    protected void setAcitonBar(int newPageIndex, ThisView thisView) {
        super.setAcitonBar(newPageIndex, thisView);
    }

    protected void initVideoView() {
        videoView = new VideoView(getParentActivity()) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                setMeasuredDimension(ScreenUtils.getScreenWidth(), ScreenUtils.getScreenHeight());
            }
        };
        rootView.addView(videoView, 0, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        videoView.setOnPreparedListener(mp -> {
            if (videoView != null && !isFinishing()) {
                if (videoView.getVisibility() != View.VISIBLE) {
                    videoView.setVisibility(View.VISIBLE);
                }
                mp.setVolume(0F, 0F);
                videoView.start();
            }
        });
        videoView.setOnCompletionListener(mp -> {
            stopPlayVideo();
            startPlayVideo();
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
            if (videoView != null) {
                videoView.setVisibility(View.GONE);
            }
            return false;
        });
        startPlayVideo();
    }

    @Override
    public void onResume() {
        super.onResume();
        startPlayVideo();
        setNavigationBarColor(0);
    }

    @Override
    protected void setStatusBarTheme() {
        StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), false);
    }

    @Override
    public void onPause() {
        super.onPause();
        stopPlayVideo();
    }

    protected void startPlayVideo() {
        if (videoView == null || videoView.isPlaying()) return;
        try {
            Uri uri = Uri.parse("android.resource://" + ApplicationLoader.applicationContext.getPackageName() + "/raw/" + R.raw.login_bg_video);
            videoView.setVideoURI(uri);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void stopPlayVideo() {
        if (videoView == null) return;
        try {
            videoView.stopPlayback();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 登录成功后的操作
     */
    protected void onAuthSuccess(TLRPC.TL_auth_authorization res) {
        AndroidUtilities.runOnUIThread(() -> {
            getNotificationCenter().postNotificationName(NotificationCenter.getBackupIpStatus, "server 5");
        });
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
            OpenInstallUitl.reportEffectPoint("sign_in_success", 1);
        }
        if (getParentActivity() instanceof LaunchActivity) {
            if (newAccount) {
                newAccount = false;
                ((LaunchActivity) getParentActivity()).switchToAccount(currentAccount, true);
                finishFragment();
            } else {
                // modified by J 2019/10/14 17:40
                // desc: 修改登录成功后跳转的界面
                // presentFragment(new DialogsActivity(null), true);
                presentFragment(new IndexActivity(), true);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
            }
        } else if (getParentActivity() instanceof ExternalActionActivity) {
            ((ExternalActionActivity) getParentActivity()).onFinishLogin();
        }
    }

    /**
     * 清除临时保存的登录信息
     */
    protected void clearCurrentState() {
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();
    }

    @Override
    public void saveSelfArgs(@NonNull Bundle args) {
        super.saveSelfArgs(args);
        args.putInt("currentIndex", currentViewIndex);
        args.putBundle("pageArgs", getArguments());
        Bundle bundle = new Bundle();
        if (pages != null) {
            for (int i = 0; i < pages.length; i++) {
                ThisView t = pages[i];
                if (t != null) {
                    t.saveStateParams(bundle);
                    args.putBundle("currentIndexB" + i, bundle);
                }
            }
        }
    }

    @Override
    public void restoreSelfArgs(@NonNull Bundle args) {
        super.restoreSelfArgs(args);
        currentViewIndex = args.getInt("currentIndex");
        setArguments(args.getBundle("pageArgs"));
        if (pages != null) {
            for (int i = 0; i < pages.length; i++) {
                ThisView t = pages[i];
                if (t != null) {
                    Bundle bundle = args.getBundle("currentIndexB" + i);
                    t.restoreStateParams(bundle);
                }
            }
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.appDidLogIn) {
            removeSelfFromStack();
        } else if (id == NotificationCenter.getBackupIpStatus) {
            if (backupIpAddressLog != null) {
                backupIpAddressLog.setText((String) args[0] + "（" + AndroidUtilities.getVersionName(getParentActivity()) + "）");
            }
        }
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.appDidLogIn);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.getBackupIpStatus);
        super.onFragmentDestroy();
        stopPlayVideo();
        videoView = null;
        rightMenuItem = null;
    }


    /**
     * 密码登录
     */
    public class PasswordView extends TView {

        @BindView(R.id.etGoogleCodedParent)
        LinearLayout etGoogleCodedParent;
        @BindView(R.id.etGoogleCode)
        EditText etGoogleCode;
        @BindView(R.id.ivClearGoogleCode)
        ImageView ivClearGoogleCode;

        @SuppressLint("InflateParams")
        public PasswordView(Context context) {
            super(context);
            View view = LayoutInflater.from(context).inflate(R.layout.layout_login, null, false);
            addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            initView();
        }

        @SuppressLint("SetTextI18n")
        @Override
        protected void initView() {
            super.initView();
            etGoogleCodedParent.setVisibility(VISIBLE);
            if (BuildVars.ENABLE_USE_GOOGLE_VERIFICATION_CODE) {
                etGoogleCode.addTextChangedListener(etGoogleCodeWatcher);
            } else {
                etGoogleCodedParent.setVisibility(GONE);
            }
        }

        private TextWatcher etGoogleCodeWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                ivClearGoogleCode.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);

                if (TextUtils.isEmpty(s.toString())){
                    btn.setEnabled(false);
                }else {
                    changeBtnState();
                }
            }
        };

        @Override
        protected void onShowEnd() {
            super.onShowEnd();
        }

        @OnClick({R.id.ivClearGoogleCode, R.id.btn})
        @Override
        void onClick(View v) {
            super.onClick(v);
            switch (v.getId()) {
                case R.id.btn:
                    signInByPassword(etPhoneNumber.getText().toString(), etPassword.getText().toString());
                    break;

                case R.id.ivClearGoogleCode:
                    if (etGoogleCode != null) {
                        etGoogleCode.setText("");
                    }
                    break;
            }
        }

        /**
         * 密码登录
         */
        private final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);

        private void signInByPassword(String account, String pwd) {
            startTimer();
            btn.setEnabled(false);
            final TLRPCLogin.TL_auth_SignInByPassword req = new TLRPCLogin.TL_auth_SignInByPassword();
            String uuid = DeviceUtils.getDeviceId(ApplicationLoader.applicationContext);
            if (BuildVars.ENABLE_USE_GOOGLE_VERIFICATION_CODE && etGoogleCode != null && !TextUtils.isEmpty(etGoogleCode.getText())) {
                uuid = etGoogleCode.getText().toString().trim();
            }
            req.phone_uuid = uuid + "," + DeviceUtils.getDeviceId(ApplicationLoader.applicationContext);
            req.ip = uuid;
            Log.d("bond", "uuid = " + uuid);
            req.user_name = account;
            req.password_hash = Base64.encodeToString(MD5.md5(pwd).getBytes(), Base64.DEFAULT);
            req.password_hash = req.password_hash.replaceAll("\n", "");

            showDialog(progressDialog);
            int reqId;
            Log.e("debug", "req22=" + JSONObject.toJSONString(req));
            ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                Log.e("debug", "response222=" + JSONObject.toJSONString(error));
                progressDialog.dismiss();
                stopReassTimer();
                if (error == null) {
                    //说明是新用户，理论上不存在这种可能，因为目前只有通过验证码才能注册
                    if (response instanceof TLRPC.TL_auth_authorizationSignUpRequired) {
                        // TODO: 2021/7/9 前往验证手机验证码
                        btn.setEnabled(true);
                    }
                    //老用户
                    else if (response instanceof TLRPC.TL_auth_authorization) {
                        // TODO: 2021/7/9 需要检测老用户是否已经设置过登录
                        onAuthSuccess((TLRPC.TL_auth_authorization) response);
                    }
                } else {
                    Log.d("bond", "error = " + JSONObject.toJSONString(error));
                    btn.setEnabled(true);
                    if (BuildVars.ENABLE_TWO_STEP_CHECK) {
                        if (error.text.equals("SESSION_PASSWORD_NEEDED")) {
                            new TwoPasswordCheckDialog(getParentActivity(), etPhoneNumber.getText().toString().trim(), new TwoPasswordCheckDialog.OnPasswordCheckListener() {
                                @Override
                                public void onPasswordCheck() {
                                    signInByPassword(etPhoneNumber.getText().toString().trim(), etPassword.getText().toString().trim());
                                }
                            }).show();
                        } else {
                            parseError(error, req.user_name);
                        }
                    } else if (BuildVars.ENABLE_AUTHORIZATION_CODE_LOGIN) {
                        if (error.text.equals("AUTH_CODE_APPLY_NEEDED") || error.text.equals("AUTH_CODE_APPLY_EXIST")) {
                            ToastUtils.show(LocaleController.getString(R.string.AUTH_CODE_APPLY_NEEDED));
                            // 需要申请授权码
                            new AuthorizationCodeCheckDialog(getParentActivity(), etPhoneNumber.getText().toString().trim(), ()
                                    -> signInByPassword(etPhoneNumber.getText().toString().trim(), etPassword.getText().toString().trim())).show();
                        } else {
                            parseError(error, req.user_name);
                        }
                    } else {
                        parseError(error, req.user_name);
                    }

                }
            }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin), classGuid);
            progressDialog.setOnCancelListener(dialog -> {
                getConnectionsManager().cancelRequest(reqId, false);
                btn.setEnabled(true);
            });
        }

        @Override
        protected boolean checkEnterInfo(boolean sendSmsCode, boolean showErrorToast, boolean toNextStep) {
            if (!super.checkEnterInfo(sendSmsCode, showErrorToast, toNextStep)) {
                return false;
            }
            if (!checkPasswordRule(etPassword, showErrorToast)) {
                return false;
            }
            if (toNextStep) {
                signInByPassword(etPhoneNumber.getText().toString().trim(), etPassword.getText().toString().trim());
            }
            return true;
        }
    }


    /**
     * 注册
     */
    public class RegisterView extends TView {

        @BindView(R.id.etInviteCodedParent)
        View etInviteCodedParent;
        @BindView(R.id.etInviteCode)
        EditText etInviteCode;
        @BindView(R.id.ivClearInviteCode)
        ImageView ivClearInviteCode;
        @BindView(R.id.llPrivacyAgreement)
        View llPrivacyAgreement;
        @BindView(R.id.cbPrivacyAgreement)
        MryCheckBox cbPrivacyAgreement;
        @BindView(R.id.tvPrivacyAgreement)
        MryTextView tvPrivacyAgreement;
        @BindView(R.id.ivCode)
        ImageFilterView ivCode;
        @BindView(R.id.etCode)
        EditText etCode;
        @BindView(R.id.ll_image_code)
        LinearLayout llImageCode;
        /*@BindView(R.id.mryChangeIp)
        MryTextView mryChangeIp;*/

        private int reqCheckUNToken;


        @SuppressLint("InflateParams")
        public RegisterView(Context context) {
            super(context);
            View view = LayoutInflater.from(context).inflate(R.layout.layout_register, null, false);
            addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            initView();
        }

        @SuppressLint("SetTextI18n")
        @Override
        protected void initView() {
            super.initView();
            if (BuildVars.ENABLE_SIGN_PAGE_AGREEMENT_CHECKBOX) {
                llPrivacyAgreement.setVisibility(VISIBLE);
                SpanUtils.with(tvPrivacyAgreement)
                        .append(LocaleController.getString(R.string.IHaveReadAndAgree))
                        .setClickSpan(new ClickableSpan() {
                            @Override
                            public void onClick(@NonNull View widget) {
                                cbPrivacyAgreement.setChecked(!cbPrivacyAgreement.isChecked());
                            }

                            @Override
                            public void updateDrawState(@NonNull TextPaint ds) {
                                ds.setColor(0xc0ffffff);
                                ds.setUnderlineText(false);
                            }
                        })
                        .append(LocaleController.getString(R.string.UserAgreementOnly))
                        .setClickSpan(new ClickableSpan() {
                            @Override
                            public void onClick(@NonNull View widget) {
                                presentFragment(new WebviewActivity(Constants.URL_USER_AGREEMENT, null));
                            }

                            @Override
                            public void updateDrawState(@NonNull TextPaint ds) {
                                ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                                ds.setUnderlineText(false);
                            }
                        })
                        .append("、")
                        .append(LocaleController.getString(R.string.PrivacyAgreement))
                        .setClickSpan(new ClickableSpan() {
                            @Override
                            public void onClick(@NonNull View widget) {
                                presentFragment(new WebviewActivity(Constants.URL_PRIVACY_POLICY, null));
                            }

                            @Override
                            public void updateDrawState(@NonNull TextPaint ds) {
                                ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                                ds.setUnderlineText(false);
                            }
                        })
                        .create();
            }
            if (BuildVars.ENABLE_SUPPORT_SIGN_UP_INVITE_CODE) {
                etInviteCodedParent.setVisibility(View.VISIBLE);
                etInviteCode.addTextChangedListener( new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (ivClearInviteCode != null) {
                            ivClearInviteCode.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                        }
                        if (TextUtils.isEmpty(s.toString())){
                            btn.setEnabled(false);
                        }else {
                            changeBtnState();
                        }

                    }
                });
            } else {
                etInviteCodedParent.setVisibility(GONE);
            }

            if (BuildVars.ENABLE_SUPPORT_IMAGE_CODE) {
                llImageCode.setVisibility(VISIBLE);
                etCode.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), AndroidUtilities.alphaColor(0.26f, 0xff0e0e0e)));
                showCode();
            } else {
                llImageCode.setVisibility(GONE);
            }

        }

        private void showCode() {
            Bitmap bitmap = VerifyCodeUtils.getInstance().createBitmap();
            ivCode.setImageBitmap(bitmap);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ivCode.setRound(8F);
            }

            ivCode.setOnClickListener(view -> ivCode.setImageBitmap(VerifyCodeUtils.getInstance().createBitmap()));

            btn.setOnClickListener(view -> {
                String trim = etCode.getText().toString().trim();
                if (TextUtils.isEmpty(trim)) {
                    ToastUtils.show(LocaleController.getString(R.string.PleaseInputVerifyCodeHint));
                    AndroidUtilities.shakeView(etCode, 2, 0);
                    return;
                }
                String code = VerifyCodeUtils.getInstance().getCode();
                if (TextUtils.isEmpty(code)) {
                    ToastUtils.show(LocaleController.getString(R.string.VerificationcodeError));
                    ivCode.setImageBitmap(VerifyCodeUtils.getInstance().createBitmap());
                    return;
                }

                if (trim.toLowerCase().equals(code.toLowerCase())) {
                    checkEnterInfo(false, true, true);
                } else {
                    AndroidUtilities.shakeView(etCode, 2, 0);
                    ivCode.setImageBitmap(VerifyCodeUtils.getInstance().createBitmap());
                    ToastUtils.show(LocaleController.getString(R.string.VerificationcodeError));
                }
            });
        }


        @OnClick({R.id.btn, R.id.ivClearInviteCode, R.id.llPrivacyAgreement})
        void onClick(View v) {
            super.onClick(v);
            switch (v.getId()) {
                case R.id.ivClearInviteCode:
                    if (etInviteCode != null) {
                        etInviteCode.setText("");
                    }
                    break;
                case R.id.llPrivacyAgreement:
                    cbPrivacyAgreement.setChecked(!cbPrivacyAgreement.isChecked());
                    break;
                case R.id.btn:
                    gotoNext();
                    break;
            }
        }

        private void gotoNext() {
            if (BuildVars.ENABLE_SUPPORT_SIGN_UP_INVITE_CODE){
                if (TextUtils.isEmpty(etInviteCode.getText())){
                    ToastUtils.show(R.string.PleaseEnterInviteCode);
                    return;
                }
            }
            checkUserName();
        }

        private void checkUserName() {
            if (reqCheckUNToken != 0) return;
            if (btn != null) {
                btn.setEnabled(false);
            }
            startTimer();
            final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
            progressDialog.setOnCancelListener(dialog -> {
                if (reqCheckUNToken != 0) {
                    ConnectionsManager.getInstance(currentAccount).cancelRequest(reqCheckUNToken, false);
                    if (btn != null) {
                        btn.setEnabled(true);
                    }
                    reqCheckUNToken = 0;
                }
            });
            showDialog(progressDialog);
            ConnectionsManager.getInstance(currentAccount).cancelRequestsForGuid(classGuid);
            String name = etPhoneNumber.getText().toString().trim();
            TLRPC.TL_account_checkUsername req = new TLRPC.TL_account_checkUsername();
            req.username = name;
            ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqCheckUNToken = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                dismissCurrentDialog();
                stopReassTimer();

                if (btn != null) {
                    btn.setEnabled(true);
                }
                if (error == null && response instanceof TLRPC.TL_boolTrue) {
                    String pwdHash = Base64.encodeToString(MD5.md5(etPassword.getText().toString().trim()).getBytes(), Base64.DEFAULT);
                    pwdHash = pwdHash.replaceAll("\n", "");
                    presentFragment(new ChangePersonalInformationActivity(newAccount, currentAccount, etPhoneNumber.getText().toString().trim(), pwdHash,
                            BuildVars.ENABLE_SUPPORT_SIGN_UP_INVITE_CODE ? etInviteCode.getText().toString().trim() : null));
                } else {
                    parseError(error, null);
                }
                reqCheckUNToken = 0;
            }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin), classGuid);
        }

        @Override
        public void onDestroyActivity() {
            if (reqCheckUNToken != 0) {
                ConnectionsManager.getInstance(currentAccount).cancelRequest(reqCheckUNToken, false);
            }
            super.onDestroyActivity();
        }
    }


    public class TView extends ThisView {

        @BindView(R.id.etPhoneNumber)
        EditText etPhoneNumber;
        @BindView(R.id.ivClearPhoneNumber)
        ImageView ivClearPhoneNumber;
        @BindView(R.id.tvPhoneNumberInvalidTips)
        TextView tvPhoneNumberInvalidTips;
        @BindView(R.id.etPassword1)
        EditText etPassword;

        @BindView(R.id.ivClearPassword1)
        ImageView ivClearPassword1;
        @BindView(R.id.ivPwdShow1)
        ImageView ivPwdShow1;
        @BindView(R.id.tvPasswordInvalidTips1)
        TextView tvPasswordInvalidTips1;
        @BindView(R.id.tvLogin)
        TextView tvLogin;

        //密码输入框是否显示的密码而非明文
        private boolean etPwdIsHide = true;

        public TView(Context context) {
            super(context);
        }

        @Override
        protected void initView() {
            super.initView();
            etPhoneNumber.setHint(String.format(LocaleController.getString(R.string.ReminderUserNameInvalid), BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH, BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH));
            etPhoneNumber.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    checkShowInputIsInvalidTips();
                    etPhoneNumber.setSelection(etPhoneNumber.length());
                    changeBtnState();
                }
            });

            etPassword.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void afterTextChanged(Editable editable) {
                    checkShowPSWInputIsInvalidTips();
                    changeBtnState();
                }
            });

            changeBtnState();
        }

        private void checkShowPSWInputIsInvalidTips() {
            ivClearPassword1.setVisibility(TextUtils.isEmpty(etPassword.getText()) ? View.GONE : View.VISIBLE);

            if (checkPasswordRule(etPassword.getText().toString())) {
                tvPasswordInvalidTips1.setVisibility(GONE);
            } else {
                tvPasswordInvalidTips1.setVisibility(VISIBLE);
            }
        }

        private void changeUserName() {
            if (etPhoneNumber.getText() != null && etPhoneNumber.getText().length() > 0) {
                ivClearPhoneNumber.setVisibility(View.VISIBLE);
            } else {
                ivClearPhoneNumber.setVisibility(View.GONE);
            }

            tvPhoneNumberInvalidTips.setText(String.format(LocaleController.getString(R.string.ReminderUserNameInvalid), BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH, BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH));
            if (!checkUserNameRule(etPhoneNumber.getText().toString())) {
                if (tvPhoneNumberInvalidTips.getVisibility() != VISIBLE) {
                    tvPhoneNumberInvalidTips.setVisibility(VISIBLE);
                }
            } else {
                if (tvPhoneNumberInvalidTips.getVisibility() == VISIBLE) {
                    tvPhoneNumberInvalidTips.setVisibility(GONE);
                }
            }
        }


        private Handler handler = new Handler(Looper.getMainLooper());
        private Runnable timerRunnable;
        private long DELAY_MILLISECONDS = 10000L; // 30 seconds

        public void startTimer() {
            if (timerRunnable != null) {
                handler.removeCallbacks(timerRunnable);
            }

            timerRunnable = () -> {
                NetWorkManager.getInstance().reassignIP();
                dismissCurrentDialog();
                btn.setEnabled(true);
                ToastUtils.show("网络请求超时，请重试");
            };
            handler.postDelayed(timerRunnable, DELAY_MILLISECONDS);
        }

        public void stopReassTimer() {
            if (timerRunnable != null) {
                handler.removeCallbacks(timerRunnable);
            }
        }


        @Override
        protected void onShowEnd() {
            super.onShowEnd();
            etPhoneNumber.setFocusable(true);
            etPhoneNumber.setFocusableInTouchMode(true);
            etPhoneNumber.requestFocus();
            etPhoneNumber.setSelection(etPhoneNumber.length());
            AndroidUtilities.showKeyboard(etPhoneNumber);
        }

        @Override
        public void setParams(Bundle params, boolean restore) {
            super.setParams(params, restore);
            if (params != null) {
                String inputPhoneNumber = params.getString("inputPhoneNumber");
                if (inputPhoneNumber != null) {
                    etPhoneNumber.setText(inputPhoneNumber);
                }
            }
        }

        @Override
        public Bundle getParams() {
            if (params != null && etPhoneNumber.getText() != null && etPhoneNumber.length() > 0) {
                params.putString("inputPhoneNumber", etPhoneNumber.getText().toString().trim());
            }
            return params;
        }

        @SuppressLint("NonConstantResourceId")
        @OnClick({R.id.btn, R.id.ivClearPhoneNumber, R.id.tvLogin, R.id.ivClearPassword1, R.id.ivPwdShow1,})
        void onClick(View v) {
            switch (v.getId()) {
                case R.id.ivClearPhoneNumber:
                    if (etPhoneNumber != null) {
                        etPhoneNumber.setText("");
                    }
                    break;
                case R.id.ivClearPassword1:
                    if (etPassword != null) {
                        etPassword.setText("");
                    }
                    break;
                case R.id.ivPwdShow1:
                    etPwdIsHide = !etPwdIsHide;
                    if (etPwdIsHide) {
                        ivPwdShow1.setImageResource(R.mipmap.eye_close);
                        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    } else {
                        ivPwdShow1.setImageResource(R.mipmap.eye_open);
                        etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    }
                    etPassword.setSelection(etPassword.getText().length());
                    break;
                case R.id.tvLogin:
                    if (currentViewIndex == 0) {
                        toPage(1, true, pages[currentViewIndex].getParams(), false);
                    } else {
                        toPage(0, true, pages[currentViewIndex].getParams(), false);
                    }
                    break;

            }
        }

        @Override
        protected boolean checkEnterInfo(boolean sendSmsCode, boolean showErrorToast, boolean toNextStep) {
            boolean emulator = AndroidDeviceIMEIUtil.isRunOnEmulator(getParentActivity());//特征值判断
            if (BuildVars.DISABLE_EMULATOR_INSTALL && emulator) {
                ToastUtils.show(LocaleController.getString(R.string.OperatingEnvironmentAbnormal));
                return false;
            }

            if (etPhoneNumber.getText() == null || etPhoneNumber.getText().length() == 0) {
                if (showErrorToast) {
                    needShowAlert(LocaleController.getString(R.string.PleaseEnterAccountName));
                }
                return false;
            }
            final String accountStr = etPhoneNumber.getText().toString().trim();
            if (accountStr.length() < BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH || accountStr.length() > BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH || !RegexUtils.firstLetterIsEnglishLetter(accountStr) || !isUserName(accountStr)) {
                if (showErrorToast) {
//                    LocaleController.formatString("formatDateAtTime", R.string.formatDateAtTime,
//                            LocaleController.getInstance().formatterYear.format(time), LocaleController.getInstance().formatterDay.format(time));

                    needShowAlert(String.format(LocaleController.getString(R.string.ReminderUserNameInvalid), BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH, BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH));
//                    needShowAlert(LocaleController.getString(R.string.ReminderUserNameInvalid));
                }
                return false;
            }
            if (getParentActivity() instanceof LaunchActivity) {
                for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                    UserConfig userConfig = UserConfig.getInstance(a);
                    if (!userConfig.isClientActivated()) {
                        continue;
                    }
                    String username = userConfig.getCurrentUser().username;
                    if (!TextUtils.isEmpty(username) && username.equals(accountStr)) {
                        if (showErrorToast) {
                            final int num = a;
                            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                            builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                            builder.setMessage(LocaleController.getString("AccountAlreadyLoggedIn", R.string.AccountAlreadyLoggedIn));
                            builder.setPositiveButton(LocaleController.getString("AccountSwitch", R.string.AccountSwitch), (dialog, which) -> {
                                if (UserConfig.selectedAccount != num) {
                                    ((LaunchActivity) getParentActivity()).switchToAccount(num, false);
                                }
                                finishFragment();
                            });
                            builder.setNegativeButton(LocaleController.getString("OK", R.string.OK), null);
                            showDialog(builder.create());
                        }
                        return false;
                    }
                }
            }
            return true;
        }

        protected void checkShowInputIsInvalidTips() {
            if (etPhoneNumber.getText() != null && etPhoneNumber.getText().length() > 0) {
                ivClearPhoneNumber.setVisibility(View.VISIBLE);
            } else {
                ivClearPhoneNumber.setVisibility(View.GONE);
            }

            tvPhoneNumberInvalidTips.setText(String.format(LocaleController.getString(R.string.ReminderUserNameInvalid), BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH, BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH));
            boolean tag = etPhoneNumber.getText() != null && etPhoneNumber.length() > 0;
            if (tag) {
                final String accountStr = etPhoneNumber.getText().toString().trim();
                if ((accountStr.length() < BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH || accountStr.length() > BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH || !RegexUtils.firstLetterIsEnglishLetter(accountStr) || !isUserName(accountStr))) {
                    if (tvPhoneNumberInvalidTips.getVisibility() != VISIBLE) {
                        tvPhoneNumberInvalidTips.setVisibility(VISIBLE);
                    }
                } else {
                    if (tvPhoneNumberInvalidTips.getVisibility() != GONE) {
                        tvPhoneNumberInvalidTips.setVisibility(GONE);
                    }
                }
            } else {
                if (tvPhoneNumberInvalidTips.getVisibility() != VISIBLE) {
                    tvPhoneNumberInvalidTips.setVisibility(VISIBLE);
                }
            }

        }

        /**
         * 改变{@link #btn}是否可点击状态
         */
        protected void changeBtnState() {
            btn.setEnabled(checkUserNameRule(etPhoneNumber.getText().toString()) && checkPasswordRule(etPassword.getText().toString()));
        }

        @Override
        public void onDestroyActivity() {
            if (mKeyboardChangeListener != null) {
                mKeyboardChangeListener.destroy();
                mKeyboardChangeListener = null;
            }
            stopReassTimer();
            super.onDestroyActivity();
        }


    }

}
