package im.rightkinghts.ui;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.alibaba.fastjson.JSONObject;
import com.gyf.barlibrary.ImmersionBar;
import com.gyf.barlibrary.OSUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.utils.AesUtils;

/**
 * Copyright (C), 2019,
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 两步验证
 */
public class TwoStepVerificationActivityNew extends AppCompatActivity implements NotificationCenter.NotificationCenterDelegate {
    private AlertDialog progressDialog;
    boolean passwordEntered;
    //当前用户标志， 多用户系统
    protected int currentAccount = UserConfig.selectedAccount;

    private TextView twoTitle;
    private TextView txtUpdatePassword;
    private TextView txtDeletePassword;
    private TextView txtNoticeNoPassword;
    private TextView txtNoticeHadPassword;
    private TextView txtPasswordTitle;
    private EditText editPasswordFirst;
    private EditText editPasswordAgain;
    private MryRoundButton btnOk;

    private MryAlphaImageView imgClearFirst;
    private MryAlphaImageView imgShowPasswordFirst;

    private MryAlphaImageView imgClearAgain;
    private MryAlphaImageView imgShowPasswordAgain;

    private ConstraintLayout clFirst;
    private ConstraintLayout clAgain;

    private Toolbar toolBar;

    private boolean etPwdIsHideFirst;
    private boolean etPwdIsHideAgain;

    private int state = 1;  // 1设置密码 2更新密码  3删除密码 4已经设置的密码，验证通过则显示 更新删除

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_two_password);
        getWindow().setNavigationBarColor(getResources().getColor(R.color.white));
        setSpecialBarDarkMode();
        toolBar = findViewById(R.id.toolbar);
        setSupportActionBar(toolBar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setTitle("");
        Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.abc_ic_ab_back_material);
        upArrow.setColorFilter(getResources().getColor(R.color.black), PorterDuff.Mode.SRC_ATOP);
        getSupportActionBar().setHomeAsUpIndicator(upArrow);
        toolBar.setNavigationOnClickListener((view) -> {
            finish();
        });

        clFirst = findViewById(R.id.cl_first);
        clAgain = findViewById(R.id.cl_again);

        imgClearFirst = findViewById(R.id.ivClearPassword1);
        imgClearAgain = findViewById(R.id.ivClearPassword2);
        imgShowPasswordFirst = findViewById(R.id.ivPwdShow1);
        imgShowPasswordAgain = findViewById(R.id.ivPwdShow2);

        twoTitle = findViewById(R.id.txt_tow_title);
        txtPasswordTitle = findViewById(R.id.txt_password_title);
        txtNoticeNoPassword = findViewById(R.id.txt_notice_no_password);
        txtNoticeHadPassword = findViewById(R.id.txt_notice_had_password);
        txtDeletePassword = findViewById(R.id.txt_delete_password);
        txtUpdatePassword = findViewById(R.id.txt_update_password);
        editPasswordFirst = findViewById(R.id.edit_password_first);
        editPasswordAgain = findViewById(R.id.edit_password_again);
        btnOk = findViewById(R.id.btn_ok);

        btnOk.setEnabled(false);
        btnOk.setPrimaryRadiusAdjustBoundsFillStyle();

        imgClearFirst.setOnClickListener((v -> {
            editPasswordFirst.getText().clear();
        }));

        imgClearAgain.setOnClickListener((v -> {
            editPasswordAgain.getText().clear();
        }));

        imgShowPasswordFirst.setOnClickListener(v -> {
            etPwdIsHideFirst = !etPwdIsHideFirst;
            if (etPwdIsHideFirst) {
                imgShowPasswordFirst.setImageResource(R.mipmap.eye_close);
                editPasswordFirst.setTransformationMethod(PasswordTransformationMethod.getInstance());
            } else {
                imgShowPasswordFirst.setImageResource(R.mipmap.eye_open);
                editPasswordFirst.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            }
        });

        imgShowPasswordAgain.setOnClickListener(v -> {
            etPwdIsHideAgain = !etPwdIsHideAgain;
            if (etPwdIsHideAgain) {
                imgShowPasswordAgain.setImageResource(R.mipmap.eye_close);
                editPasswordAgain.setTransformationMethod(PasswordTransformationMethod.getInstance());
            } else {
                imgShowPasswordAgain.setImageResource(R.mipmap.eye_open);
                editPasswordAgain.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            }
        });


        twoTitle.setOnClickListener((view) -> {
            twoTitle.setVisibility(View.GONE);
            txtNoticeNoPassword.setVisibility(View.GONE);
            txtPasswordTitle.setVisibility(View.VISIBLE);
            editPasswordFirst.setVisibility(View.VISIBLE);
            editPasswordAgain.setVisibility(View.VISIBLE);
            btnOk.setVisibility(View.VISIBLE);

            clFirst.setVisibility(View.VISIBLE);
            clAgain.setVisibility(View.VISIBLE);

            state = 1;
        });

        btnOk.setOnClickListener((view) -> {
            if (state == 1) {
                setPassword();
            } else if (state == 2) {
                updatePassword();
            } else if (state == 3) {
                deletePassword();
            } else if (state == 4) {
                checkPassword();
            }
        });

        txtUpdatePassword.setOnClickListener((view) -> {
            twoTitle.setVisibility(View.GONE);
            txtUpdatePassword.setVisibility(View.GONE);
            txtDeletePassword.setVisibility(View.GONE);
            txtNoticeHadPassword.setVisibility(View.GONE);

            txtPasswordTitle.setVisibility(View.VISIBLE);
            editPasswordFirst.setVisibility(View.VISIBLE);
            editPasswordAgain.setVisibility(View.VISIBLE);
            btnOk.setVisibility(View.VISIBLE);
            state = 2;

            clFirst.setVisibility(View.VISIBLE);
            clAgain.setVisibility(View.VISIBLE);

            editPasswordFirst.getText().clear();
            editPasswordAgain.getText().clear();
            editPasswordFirst.setHint(LocaleController.getString("text_type_old_password", R.string.text_type_old_password));
            editPasswordAgain.setHint(LocaleController.getString("text_type_new_password", R.string.text_type_new_password));
        });

        txtDeletePassword.setOnClickListener((view) -> {
            twoTitle.setVisibility(View.GONE);
            txtUpdatePassword.setVisibility(View.GONE);
            txtDeletePassword.setVisibility(View.GONE);
            txtNoticeHadPassword.setVisibility(View.GONE);

            txtPasswordTitle.setVisibility(View.VISIBLE);
            editPasswordFirst.setVisibility(View.VISIBLE);
            editPasswordAgain.setVisibility(View.GONE);
            btnOk.setVisibility(View.VISIBLE);
            state = 3;
            editPasswordFirst.getText().clear();
            editPasswordAgain.getText().clear();
            editPasswordFirst.setHint(LocaleController.getString("SetAdditionalPassword", R.string.text_type_passwod));

            clFirst.setVisibility(View.VISIBLE);
            clAgain.setVisibility(View.GONE);
        });


        twoTitle.setText(LocaleController.getString("SetAdditionalPassword", R.string.SetAdditionalPassword));
        txtPasswordTitle.setText(LocaleController.getString("two_password_notice", R.string.two_password_notice));
        txtNoticeNoPassword.setText(LocaleController.getString("SetAdditionalPasswordInfo", R.string.SetAdditionalPasswordInfo));
        txtNoticeHadPassword.setText(LocaleController.getString("EnabledPasswordText", R.string.EnabledPasswordText));
        txtDeletePassword.setText(LocaleController.getString("TurnPasswordOff", R.string.TurnPasswordOff));
        txtUpdatePassword.setText(LocaleController.getString("ChangePassword", R.string.ChangePassword));
        editPasswordFirst.setHint(LocaleController.getString("text_type_passwod", R.string.text_type_passwod));
        editPasswordAgain.setHint(LocaleController.getString("text_type_password_again", R.string.text_type_password_again));
        btnOk.setText(LocaleController.getString("OK", R.string.OK));


        editPasswordFirst.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!TextUtils.isEmpty(s)) {
                    imgClearFirst.setVisibility(View.VISIBLE);
                } else {
                    imgClearFirst.setVisibility(View.GONE);
                }



            }

            @Override
            public void afterTextChanged(Editable s) {
                if (editPasswordAgain.getVisibility() == View.VISIBLE) {
                    if (!TextUtils.isEmpty(s) && !TextUtils.isEmpty(editPasswordAgain.getText().toString().trim())) {
                        btnOk.setEnabled(true);
                    }else {
                        btnOk.setEnabled(false);
                    }
                } else {
                    if (!TextUtils.isEmpty(s)) {
                        btnOk.setEnabled(true);
                    }else {
                        btnOk.setEnabled(false);
                    }
                }
            }
        });

        editPasswordAgain.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!TextUtils.isEmpty(s)) {
                    imgClearAgain.setVisibility(View.VISIBLE);
                } else {
                    imgClearAgain.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (editPasswordFirst.getVisibility() == View.VISIBLE) {
                    if (!TextUtils.isEmpty(s) && !TextUtils.isEmpty(editPasswordFirst.getText().toString().trim())) {
                        btnOk.setEnabled(true);
                    }else {
                        btnOk.setEnabled(false);
                    }
                } else {
                    if (!TextUtils.isEmpty(s)) {
                        btnOk.setEnabled(true);
                    }else {
                        btnOk.setEnabled(false);
                    }
                }
            }
        });


        needShowProgress();
        getHasPassword();
    }


    private void needShowProgress() {
        progressDialog = new AlertDialog(this, 3);
        progressDialog.setCanCancel(true);
        progressDialog.show();
    }


    public void hideView() {
        twoTitle.setVisibility(View.GONE);
        txtUpdatePassword.setVisibility(View.GONE);
        txtDeletePassword.setVisibility(View.GONE);
        txtNoticeHadPassword.setVisibility(View.GONE);
        txtPasswordTitle.setVisibility(View.GONE);
        editPasswordFirst.setVisibility(View.GONE);
        editPasswordAgain.setVisibility(View.GONE);
        editPasswordAgain.getText().clear();
        editPasswordFirst.getText().clear();
        clFirst.setVisibility(View.GONE);
        clAgain.setVisibility(View.GONE);
        btnOk.setVisibility(View.GONE);
    }

    /**
     * 检测当前是否已经设置 二次验证密码
     */
    public void getHasPassword() {
        hideView();
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "password_info");
        jsonObject.put("currPwdHash", "");
        jsonObject.put("newPasswordHash", "");
        req.data.data = jsonObject.toJSONString();
        Log.e("debug", "request===" + jsonObject.toJSONString());
        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_info response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                progressDialog.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {

                    JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                    JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                    //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码
                    if (resp.getInteger("code") == 402) {
                        state = 1;
                        twoTitle.setVisibility(View.VISIBLE);
                        txtNoticeNoPassword.setVisibility(View.VISIBLE);
                    } else if (resp.getInteger("code") == 0) {
                        //4已经设置的密码，验证通过则显示 更新删除
                        state = 4;
                        txtNoticeHadPassword.setVisibility(View.VISIBLE);
                        txtPasswordTitle.setVisibility(View.VISIBLE);
                        editPasswordFirst.setVisibility(View.VISIBLE);
                        btnOk.setVisibility(View.VISIBLE);
                        clFirst.setVisibility(View.VISIBLE);
                    }
                }
            } else {
                Log.e("debug", "password_info error===" + JSONObject.toJSONString(error));
                progressDialog.dismiss();
                if (error.text.contains("INVALID_PASSWORD")) {
                    ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                } else if (error.text.contains("INTERNAL_ERROR")) {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    /**
     * 设置二次验证密码  没有设置过密码，当前密码为空 新密码不得为空
     */
    public void setPassword() {
        if (TextUtils.isEmpty(editPasswordAgain.getText().toString()) || TextUtils.isEmpty(editPasswordFirst.getText().toString())) {
            ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.text_password_not_empty));
            return;
        }
        if (!editPasswordAgain.getText().toString().trim().equals(editPasswordFirst.getText().toString().trim())) {
            ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.text_password_not_same));
            return;
        }
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "password_setting");
        jsonObject.put("currPwdHash", "");
        jsonObject.put("newPasswordHash", AesUtils.encryptToBase64(editPasswordAgain.getText().toString().trim()));
        req.data.data = jsonObject.toJSONString();

        Log.e("debug", "request===" + jsonObject.toJSONString());

        needShowProgress();

        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_setting response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));

                progressDialog.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {

                    JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                    JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                    //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码
                    if (resp.getInteger("code") == 403) {
                        ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                    } else if (resp.getInteger("code") == 404) {
                        ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                    } else if (resp.getInteger("code") == 0) {
                        getHasPassword();
                    }
                }
            } else {
                progressDialog.dismiss();
                if (error.text.contains("INVALID_PASSWORD")) {
                    ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                } else if (error.text.contains("INTERNAL_ERROR")) {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    /**
     * 更新二次验证密码  当前密码、 新密码都不得为空
     */
    public void updatePassword() {

        if (TextUtils.isEmpty(editPasswordAgain.getText().toString()) || TextUtils.isEmpty(editPasswordFirst.getText().toString())) {
            ToastUtils.show(LocaleController.getString(R.string.text_password_not_empty));
            return;
        }

        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "password_update");
        jsonObject.put("currPwdHash", AesUtils.encryptToBase64(editPasswordFirst.getText().toString().trim()));
        jsonObject.put("newPasswordHash", AesUtils.encryptToBase64(editPasswordAgain.getText().toString().trim()));
        req.data.data = jsonObject.toJSONString();
        Log.e("debug", "request===" + jsonObject.toJSONString());
        needShowProgress();
        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_update response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                progressDialog.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {

                    JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                    JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                    //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码
                    if (resp.getInteger("code") == 403) {
                        ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.LoginPwdError));
                    } else if (resp.getInteger("code") == 404) {
                        ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.text_system_error));
                    } else if (resp.getInteger("code") == 0) {
                        ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.text_update_success));
                        twoTitle.setVisibility(View.GONE);
                        txtUpdatePassword.setVisibility(View.VISIBLE);
                        txtDeletePassword.setVisibility(View.VISIBLE);
                        txtNoticeHadPassword.setVisibility(View.VISIBLE);
                        txtPasswordTitle.setVisibility(View.GONE);
                        editPasswordFirst.setVisibility(View.GONE);
                        editPasswordAgain.setVisibility(View.GONE);
                        btnOk.setVisibility(View.GONE);
                        clFirst.setVisibility(View.GONE);
                        clAgain.setVisibility(View.GONE);
                    }
                }
            } else {
                progressDialog.dismiss();
                if (error.text.contains("INVALID_PASSWORD")) {
                    ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                } else if (error.text.contains("INTERNAL_ERROR")) {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    /**
     * 删除二次验证密码 当前密码不得为空 校验成功方可删除密码
     */
    public void deletePassword() {
        if (TextUtils.isEmpty(editPasswordFirst.getText().toString())) {
            ToastUtils.show(LocaleController.getString("SetAdditionalPassword", R.string.text_password_not_empty));
            return;
        }
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "password_delete");
        jsonObject.put("currPwdHash", AesUtils.encryptToBase64(editPasswordFirst.getText().toString().trim()));
        jsonObject.put("newPasswordHash", "");
        req.data.data = jsonObject.toJSONString();
        Log.e("debug", "request===" + jsonObject.toJSONString());
        needShowProgress();
        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_delete response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                progressDialog.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {

                    JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                    JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                    //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码

                    if (resp.getInteger("code") == 403) {
                        ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                    } else if (resp.getInteger("code") == 404) {
                        ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                    } else if (resp.getInteger("code") == 0) {
                        ToastUtils.show(LocaleController.getString("DeleteSuccess", R.string.DeleteSuccess));
                        getHasPassword();
                    }

                }
            } else {
                progressDialog.dismiss();
                if (error.text.contains("INVALID_PASSWORD")) {
                    ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                } else if (error.text.contains("INTERNAL_ERROR")) {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    /**
     * 校验二次验证密码  当前密码不得为空 输入校验成功 打开 更新 删除 功能
     * 校验密码成功后 才可以展示 修改 删除
     */
    public void checkPassword() {
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "password_check");
        jsonObject.put("currPwdHash", AesUtils.encryptToBase64(editPasswordFirst.getText().toString().trim()));
        jsonObject.put("newPasswordHash", "");
        req.data.data = jsonObject.toJSONString();
        needShowProgress();
        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_check response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                progressDialog.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {

                    JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                    JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                    //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码

                    if (resp.getInteger("code") == 403) {
                        ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                    } else if (resp.getInteger("code") == 404) {
                        ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                    } else if (resp.getInteger("code") == 408) {
                        ToastUtils.show(LocaleController.getString("text_password_error_limit", R.string.text_password_error_limit));
                    } else if (resp.getInteger("code") == 0) {
                        hideView();
                        txtNoticeHadPassword.setVisibility(View.VISIBLE);
                        txtUpdatePassword.setVisibility(View.VISIBLE);
                        txtDeletePassword.setVisibility(View.VISIBLE);
                    }
                }
            } else {
                Log.e("debug", "password_check error===" + JSONObject.toJSONString(error));
                progressDialog.dismiss();
                if (error.text.contains("INVALID_PASSWORD")) {
                    ToastUtils.show(LocaleController.getString("LoginPwdError", R.string.LoginPwdError));
                } else if (error.text.contains("INTERNAL_ERROR")) {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error));
                }else if (error.text.contains("MANY_PASSWORD_ERROR")) {
                    LocaleController.getString("text_password_error_limit", R.string.text_password_error_limit);
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }


    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.didSetTwoStepPassword) {
            for (Object arg : args) {
                Log.e("debug", "response===" + JSONObject.toJSONString(arg));
            }
        }
    }


    public static boolean setMiuiStatusBarDarkMode(Activity activity, boolean darkmode) {
        Class<? extends Window> clazz = activity.getWindow().getClass();
        try {
            int darkModeFlag = 0;
            Class<?> layoutParams = Class.forName("android.view.MiuiWindowManager$LayoutParams");
            Field field = layoutParams.getField("EXTRA_FLAG_STATUS_BAR_DARK_MODE");
            darkModeFlag = field.getInt(layoutParams);
            Method extraFlagField = clazz.getMethod("setExtraFlags", int.class, int.class);
            extraFlagField.invoke(activity.getWindow(), darkmode ? darkModeFlag : 0, darkModeFlag);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    public static boolean setMeizuStatusBarDarkIcon(Activity activity, boolean dark) {
        boolean result = false;
        if (activity != null) {
            try {
                WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
                Field darkFlag = WindowManager.LayoutParams.class.getDeclaredField("MEIZU_FLAG_DARK_STATUS_BAR_ICON");
                Field meizuFlags = WindowManager.LayoutParams.class.getDeclaredField("meizuFlags");
                darkFlag.setAccessible(true);
                meizuFlags.setAccessible(true);
                int bit = darkFlag.getInt(null);
                int value = meizuFlags.getInt(lp);
                if (dark) {
                    value |= bit;
                } else {
                    value &= ~bit;
                }
                meizuFlags.setInt(lp, value);
                activity.getWindow().setAttributes(lp);
                result = true;
            } catch (Exception e) {
            }
        }
        return result;
    }


    private void setSpecialBarDarkMode() {
        if (OSUtils.isMIUI6Later()) {
            //修改miui状态栏字体颜色
            setMiuiStatusBarDarkMode(this, false);

        }
        // 修改Flyme OS状态栏字体颜色
        if (OSUtils.isFlymeOS4Later()) {
            setMeizuStatusBarDarkIcon(this, false);
        }
    }
}
