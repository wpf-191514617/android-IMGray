package im.rightkinghts.ui.hui.login;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.translate.MD5;
import im.rightkinghts.ui.IndexActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryEditText;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/12 10:51
 * @last-modified-date: 2021/7/12 10:51
 * @description: 忘记密码页面，其中包含3个步骤的页面
 */
public class LoginPasswordContronllerActivity extends LoginContronllerBaseActivity implements NotificationCenter.NotificationCenterDelegate {

    //重置登录密码，忘记登录密码传递该值
    public static final int PASSWORD_RESET = 0;
    //修改登录密码
    public static final int PASSWORD_MODOIFY = 1;
    //设置登录密码
    public static final int PASSWORD_SET = 2;

    //当前页面类型，支持3种
    private int contronllerType;

    public TextView backupIpAddressLog;
    public LoginPasswordContronllerActivity(int type) {
        this(UserConfig.selectedAccount, type, null);
    }

    public LoginPasswordContronllerActivity(int type, Bundle args) {
        this(UserConfig.selectedAccount, type, args);
    }

    /**
     * @param account 当前分配的账户下标
     * @param type    {@link #PASSWORD_RESET}{@link #PASSWORD_MODOIFY}{@link #PASSWORD_SET}
     * @param args    参数，当type = {@link #PASSWORD_MODOIFY}时需要传入"completedPhoneNumber"手机号（8613488880000）
     */
    public LoginPasswordContronllerActivity(int account, int type, Bundle args) {
        super(account, args);
        args = getArguments();
        if (args == null) {
            args = new Bundle();
        }
        args.putInt("contronllerType", type);
        setArguments(args);
    }

    @Override
    public boolean onFragmentCreate() {
        getNotificationCenter().addObserver(this, NotificationCenter.getBackupIpStatus);
        if (getArguments() != null) {
            contronllerType = getArguments().getInt("contronllerType");
            //如果不是忘记密码，需要传递完整的手机号过来，类似：8613488880000
            if (contronllerType == PASSWORD_MODOIFY) {
                if (getArguments().getString("completedPhoneNumber") == null) {
                    if (BuildVars.LOGS_ENABLED) {
                        FileLog.e("LoginPasswordContronllerActivity ===> you must transfer user's completed phone number when you want modify password or set new password.");
                    }
                    return false;
                }
            }
        }
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        getNotificationCenter().removeObserver(this, NotificationCenter.getBackupIpStatus);
    }

    @SuppressLint("RtlHardcoded")
    @Override
    protected void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        actionBarContainer = new FrameLayout(getParentActivity());
        actionBarContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rootView.addView(actionBarContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
        actionBarContainer.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                super.onItemClick(id);
                if (id == -1) {
                    if (onBackPressed()) {
                        finishFragment();
                    }
                }
            }
        });
        // 显示获取备用ip日志
        backupIpAddressLog = new TextView(getParentActivity());
        backupIpAddressLog.setTextColor(getParentActivity().getResources().getColor(R.color.black));
        backupIpAddressLog.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        ((FrameLayout) fragmentView).addView(backupIpAddressLog, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 16, 160, 16, 16));

    }

    @Override
    protected void initView() {
        //忘记密码
        if (contronllerType == PASSWORD_RESET || contronllerType == PASSWORD_MODOIFY) {
            pages = new ThisView[3];
        }
        //设置新密码
        else {
            pages = new ThisView[1];
        }
        toPage(0, false, getArguments(), false);
    }

    @Override
    protected void initPages(int newPageIndex) {
        if (pages[newPageIndex] == null) {
            switch (newPageIndex) {
                default:
                    pages[newPageIndex] = new StepThree(getParentActivity());
                    break;
            }
        }
    }

    @Override
    protected void setAcitonBar(int newPageIndex, ThisView thisView) {
        super.setAcitonBar(newPageIndex, thisView);
        if (contronllerType == PASSWORD_MODOIFY && currentViewIndex != 2) {
            actionBar.setTitle(thisView.getHeaderName());
        } else {
            actionBar.setTitle(null);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), true);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if(id == NotificationCenter.getBackupIpStatus){
            if(backupIpAddressLog != null){
                backupIpAddressLog.setText((String)args[0]+"（"+AndroidUtilities.getVersionName(getParentActivity())+"）");
            }
        }
    }


    /**
     * 忘记密码第三步——2次输入新登录密码
     */
    public class StepThree extends ThisView {

        @BindView(R.id.etPwd1Parent)
        View etPwd1Parent;
        @BindView(R.id.etPwd1)
        MryEditText etPwd1;
        @BindView(R.id.ivClear1)
        MryAlphaImageView ivClear1;
        @BindView(R.id.ivPwdShow1)
        MryAlphaImageView ivPwdShow1;
        @BindView(R.id.etPwd2Parent)
        View etPwd2Parent;
        @BindView(R.id.etPwd2)
        MryEditText etPwd2;
        @BindView(R.id.ivClear2)
        MryAlphaImageView ivClear2;
        @BindView(R.id.ivPwdShow2)
        MryAlphaImageView ivPwdShow2;
        @BindView(R.id.etPwd3Parent)
        View etPwd3Parent;
        @BindView(R.id.etPwd3)
        MryEditText etPwd3;
        @BindView(R.id.ivClear3)
        MryAlphaImageView ivClear3;
        @BindView(R.id.ivPwdShow3)
        MryAlphaImageView ivPwdShow3;

        //2个输入框是否显示的密码而非明文
        private boolean et1IsHide = true, et2IsHide = true, et3IsHide = true;

        @SuppressLint("InflateParams")
        public StepThree(Context context) {
            super(context);
            View view = LayoutInflater.from(getParentActivity()).inflate(R.layout.activity_forget_login_pwd3, null, false);
            addView(view, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            initView();
        }

        @Override
        protected void initView() {
            super.initView();
            etPwd1Parent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), Theme.getColor(Theme.key_windowBackgroundGray)));
            etPwd2Parent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), Theme.getColor(Theme.key_windowBackgroundGray)));
            etPwd3Parent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), Theme.getColor(Theme.key_windowBackgroundGray)));
            etPwd1.addTextChangedListener(etWatcher1);
            etPwd2.addTextChangedListener(etWatcher2);
            etPwd3.addTextChangedListener(etWatcher3);
            TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());

            System.out.println(String.format("user:" + user.username));
            // 判断是否游客
//            if (user.isTourist){
//                etPwd1Parent.setVisibility(GONE);
//                etPwd1.setVisibility(GONE);
//            }
            changeBtnState();
        }

        @Override
        public void setParams(Bundle params, boolean restore) {
            super.setParams(params, restore);
            if (params == null) return;
            if (contronllerType == PASSWORD_SET) {
            }
        }

        @Override
        public void onShowEnd() {
            super.onShowEnd();
            etPwd1.setFocusable(true);
            etPwd1.setFocusableInTouchMode(true);
            etPwd1.requestFocus();
            etPwd1.setSelection(etPwd1.length());
            AndroidUtilities.showKeyboard(etPwd1);
        }

        @OnClick({R.id.ivClear1, R.id.ivClear2, R.id.ivClear3, R.id.ivPwdShow1, R.id.ivPwdShow2, R.id.ivPwdShow3})
        void onClick(View v) {
            switch (v.getId()) {
                case R.id.ivClear1:
                    etPwd1.setText("");
                    break;
                case R.id.ivClear2:
                    etPwd2.setText("");
                    break;
                case R.id.ivClear3:
                    etPwd3.setText("");
                    break;
                case R.id.ivPwdShow1:
                    et1IsHide = !et1IsHide;
                    if (et1IsHide) {
                        ivPwdShow1.setImageResource(R.mipmap.eye_close);
                        etPwd1.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    } else {
                        ivPwdShow1.setImageResource(R.mipmap.eye_open);
                        etPwd1.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    }
                    etPwd1.setSelectionEnd();
                    break;
                case R.id.ivPwdShow2:
                    et2IsHide = !et2IsHide;
                    if (et2IsHide) {
                        ivPwdShow2.setImageResource(R.mipmap.eye_close);
                        etPwd2.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    } else {
                        ivPwdShow2.setImageResource(R.mipmap.eye_open);
                        etPwd2.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    }
                    etPwd2.setSelectionEnd();
                    break;
                case R.id.ivPwdShow3:
                    et3IsHide = !et3IsHide;
                    if (et3IsHide) {
                        ivPwdShow3.setImageResource(R.mipmap.eye_close);
                        etPwd3.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    } else {
                        ivPwdShow3.setImageResource(R.mipmap.eye_open);
                        etPwd3.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    }
                    etPwd3.setSelectionEnd();
                    break;
            }
        }

        @Override
        protected boolean checkEnterInfo(boolean sendSmsCode, boolean showErrorToast, boolean toNextStep) {
            if (etPwd1.getText() == null || etPwd1.getText().length() == 0) {
                if (showErrorToast) {
                    ToastUtils.show(R.string.PleaseEnterYourOldPwd);
                }
                return false;
            }
            if (etPwd2.getText() == null || etPwd2.getText().length() == 0) {
                if (showErrorToast) {
                    ToastUtils.show(R.string.PleaseEnterANewPassword);
                }
                return false;
            }
            if (etPwd3.getText() == null || etPwd3.getText().length() == 0) {
                if (showErrorToast) {
                    ToastUtils.show(R.string.PaymentPasswordReEnter);
                }
                return false;
            }
            if (!checkPasswordRule(etPwd1, showErrorToast)) {
                return false;
            }
            if (!checkPasswordRule(etPwd2, showErrorToast)) {
                return false;
            }
            if (!checkPasswordRule(etPwd3, showErrorToast)) {
                return false;
            }
            if (etPwd2.getText().toString().trim().compareTo(etPwd3.getText().toString().trim()) != 0) {
                if (showErrorToast) {
                    ToastUtils.show(R.string.DiffNewPayPasswordTips);
                }
                return false;
            }
            if (toNextStep) {
                resetLoginPwd();
            }
            return true;
        }

        private void changeBtnState() {
            if (etPwd1.length() > 0) {
                ivClear1.setVisibility(VISIBLE);
                if (etPwd2.length() > 0) {
                    ivClear2.setVisibility(VISIBLE);
                    if (etPwd3.length() > 0) {
                        ivClear3.setVisibility(VISIBLE);
                        btn.setEnabled(true);
                        return;
                    } else {
                        ivClear3.setVisibility(GONE);
                    }
                } else {
                    ivClear2.setVisibility(GONE);
                }
            } else {
                ivClear1.setVisibility(GONE);
            }
            btn.setEnabled(false);
        }

        private void resetLoginPwd() {
            btn.setEnabled(false);
            TLObject req;
            int flags = 0;
            if (contronllerType == PASSWORD_SET) {
                req = new TLRPCLogin.TL_auth_LoginPasswordSet();
                ((TLRPCLogin.TL_auth_LoginPasswordSet) req).password = Base64.encodeToString(MD5.md5(etPwd1.getText().toString().trim()).getBytes(), Base64.DEFAULT);
                ((TLRPCLogin.TL_auth_LoginPasswordSet) req).password = ((TLRPCLogin.TL_auth_LoginPasswordSet) req).password.replaceAll("\n", "");
//                ((TLRPCLogin.TL_auth_LoginPasswordSet) req).password = etPwd1.getText().toString().trim();
            } else {
                req = new TLRPCLogin.TL_auth_LoginPasswordReset_v2();
                String current_pwd = Base64.encodeToString(MD5.md5(etPwd1.getText().toString().trim()).getBytes(), Base64.DEFAULT);
                current_pwd = current_pwd.replaceAll("\n", "");
                String new_pwd = Base64.encodeToString(MD5.md5(etPwd2.getText().toString().trim()).getBytes(), Base64.DEFAULT);
                new_pwd = new_pwd.replaceAll("\n", "");
                ((TLRPCLogin.TL_auth_LoginPasswordReset_v2) req).current_pwd_hash = current_pwd;
                ((TLRPCLogin.TL_auth_LoginPasswordReset_v2) req).new_pwd_hash = new_pwd;
                flags = contronllerType != PASSWORD_MODOIFY ? ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin : 0;
            }
            final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
            progressDialog.setOnCancelListener(dialog -> {
                getConnectionsManager().cancelRequestsForGuid(classGuid);
                btn.setEnabled(true);
            });
            showDialog(progressDialog);
            ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
                btn.setEnabled(true);
                if (error != null) {
                    parseError(error, params.getString("completedPhoneNumber"));
                } else if (response instanceof TLRPC.Bool) {
                    if (response instanceof TLRPC.TL_boolTrue) {
                        if (contronllerType == PASSWORD_SET) {
                            ToastUtils.show(R.string.TheLoginPasswordIsSetSuccessfully);
                            if (newAccount) {
                                newAccount = false;
                                ((LaunchActivity) getParentActivity()).switchToAccount(currentAccount, true);
                                finishFragment();
                            } else if (!canBack) {
                                presentFragment(new IndexActivity(), true);
                                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                            } else {
                                finishFragment();
                                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.loginPasswordSetSuccess);
                            }
                        } else if (contronllerType == PASSWORD_RESET) {
                            ToastUtils.show(R.string.PwdResetSuccessful);
                            finishFragment();
                        } else {
//                            ToastUtils.show(R.string.PwdModifySuccessful);
                            finishFragment();
                        }
                    } else {
                        if (contronllerType == PASSWORD_SET) {
                            ToastUtils.show(R.string.TheLoginPasswordIsSetFailed);
                        } else if (contronllerType == PASSWORD_RESET) {
                            ToastUtils.show(R.string.PwdResetFailed);
                        } else {
//                            ToastUtils.show(R.string.PwdModifyFailed);
                        }
                    }
                }
            }), flags), classGuid);
        }

        @Override
        public void saveStateParams(Bundle bundle) {
            super.saveStateParams(bundle);
            String pwd1 = etPwd1.getText() + "";
            String pwd2 = etPwd2.getText() + "";
            if (!TextUtils.isEmpty(pwd1)) {
                bundle.putString("pwd1", pwd1);
            }
            if (!TextUtils.isEmpty(pwd2)) {
                bundle.putString("pwd2", pwd2);
            }
        }

        @Override
        public void restoreStateParams(Bundle bundle) {
            super.restoreStateParams(bundle);
            String pwd1 = bundle.getString("pwd1");
            String pwd2 = bundle.getString("pwd2");
            if (!TextUtils.isEmpty(pwd1) && etPwd1 != null) {
                etPwd1.setText(pwd1);
            }
            if (!TextUtils.isEmpty(pwd2) && etPwd2 != null) {
                etPwd2.setText(pwd1);
            }
        }

        @Override
        public void onDestroyActivity() {
            if (etPwd1 != null && etWatcher1 != null) {
                etPwd1.removeTextChangedListener(etWatcher1);
                etWatcher1 = null;
            }
            if (etPwd2 != null && etWatcher2 != null) {
                etPwd2.removeTextChangedListener(etWatcher2);
                etWatcher2 = null;
            }
            if (etPwd3 != null && etWatcher3 != null) {
                etPwd3.removeTextChangedListener(etWatcher3);
                etWatcher3 = null;
            }
            super.onDestroyActivity();
        }

        private TextWatcher etWatcher1 = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                changeBtnState();
            }
        };

        private TextWatcher etWatcher2 = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                changeBtnState();
            }
        };

        private TextWatcher etWatcher3 = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                changeBtnState();
            }
        };
    }


}
