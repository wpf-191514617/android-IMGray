package im.rightkinghts.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.CountDownTimer;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020/5/28 11:20
 * @description: 更换手机号界面
 */
public class ChangePhoneNumberActivity extends BaseFragment {

    @BindView(R.id.tv_country_code)
    MryTextView mTvCountryCode;
    @BindView(R.id.et_phone_number)
    MryEditText mEtPhoneNumber;
    @BindView(R.id.iv_clear)
    ImageView mIvClear;
    @BindView(R.id.ll_phone_container)
    LinearLayout mLlPhoneContainer;
    @BindView(R.id.et_code)
    MryEditText mEtCode;
    @BindView(R.id.tv_send_code)
    MryTextView mTvSendCode;
    @BindView(R.id.ll_code_container)
    LinearLayout mLlCodeContainer;
    @BindView(R.id.btn_submit)
    MryRoundButton mBtnSubmit;

    private TextWatcher phoneNumberWatcher;
    private TextWatcher codeWatcher;

    private ArrayList<String> countriesArray = new ArrayList<>();
    private HashMap<String, String> countriesMap = new HashMap<>();
    private HashMap<String, String> codesMap = new HashMap<>();
    private HashMap<String, String> phoneFormatMap = new HashMap<>();
    private String phoneHash;

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_change_phone_number, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        useButterKnife();
        initView();
        initData();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString(R.string.ChangePhoneNumber2));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initView() {
        mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mLlCodeContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

        mEtPhoneNumber.addTextChangedListener(phoneNumberWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                mIvClear.setVisibility(TextUtils.isEmpty(s) ? View.GONE : View.VISIBLE);
                checkBntEnable();
            }
        });
        mEtCode.addTextChangedListener(codeWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                checkBntEnable();
            }
        });

        mBtnSubmit.setPrimaryRadiusAdjustBoundsFillStyle();
        mBtnSubmit.setBackgroundColor(0xff3bbcff);
    }

    @SuppressLint("SetTextI18n")
    private void initData() {
        HashMap<String, String> languageMap = new HashMap<>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(getParentActivity().getResources().getAssets().open("countries.txt")));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] args = line.split(";");
                countriesArray.add(0, args[2]);
                countriesMap.put(args[2], args[0]);
                codesMap.put(args[0], args[2]);
                if (args.length > 3) {
                    phoneFormatMap.put(args[0], args[3]);
                }
                languageMap.put(args[1], args[2]);
            }
            reader.close();
        } catch (Exception e) {
            FileLog.e(e);
        }

        Collections.sort(countriesArray, String::compareTo);

        String country = null;

        try {
            TelephonyManager telephonyManager = (TelephonyManager) ApplicationLoader.applicationContext.getSystemService(Context.TELEPHONY_SERVICE);
            if (telephonyManager != null) {
                country = telephonyManager.getSimCountryIso().toUpperCase();
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        if (country != null) {
            String countryName = languageMap.get(country);
            if (countryName != null) {
                int index = countriesArray.indexOf(countryName);
                if (index != -1) {
                    mTvCountryCode.setText("+" + countriesMap.get(countryName));
                    mEtPhoneNumber.setFilters(new InputFilter[]{new InputFilter.LengthFilter(phoneFormatMap.get(countriesMap.get(countryName)).replace(" ", "").length()) {
                    }});
                }
            }
        }
    }

    private void check(boolean sendMsg) {
        boolean tag = false;
        if (!TextUtils.isEmpty(mTvCountryCode.getText())) {
            String coutryCode = mTvCountryCode.getText().toString().trim();
            coutryCode = coutryCode.replaceAll("\\+", "");
            if (TextUtils.isEmpty(coutryCode)) {
                tag = true;
            }
        }
        if (tag) {
            ToastUtils.show(R.string.ReminderPleaseSelectCountry);
            return;
        }
        if (sendMsg) {
            sendSms();
        } else {
            submit();
        }
    }

    private void checkBntEnable() {
        boolean tag = false;
        if (!TextUtils.isEmpty(mTvCountryCode.getText())) {
            String coutryCode = mTvCountryCode.getText().toString().trim();
            coutryCode = coutryCode.replaceAll("\\+", "");
            if (!TextUtils.isEmpty(coutryCode)) {
                tag = true;
            }
        }
        mBtnSubmit.setEnabled(tag && !TextUtils.isEmpty(mEtPhoneNumber.getText()) && !TextUtils.isEmpty(mEtCode.getText()));
    }

    private void sendSms() {
        String phoneNumber = mEtPhoneNumber.getText().toString().trim();
        String countryCode = mTvCountryCode.getText().toString();
        if (TextUtils.isEmpty(countryCode)) {
            ToastUtils.show(R.string.WrongCountry);
            mLlPhoneContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
            fragmentView.postDelayed(() -> mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
            return;
        }
        if (TextUtils.isEmpty(phoneNumber)) {
            ToastUtils.show(R.string.InvalidPhoneNumberTips);
            mLlPhoneContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
            fragmentView.postDelayed(() -> mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
            return;
        }
        String phone = countryCode.replace("+", "") + phoneNumber;
        if (getUserConfig() != null && getUserConfig().getClientPhone() != null) {
            if (getUserConfig().getClientPhone().equals(phone)) {
                ToastUtils.show(R.string.CannotMatchTheCurrentPhoneNumber);
                mLlPhoneContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
                fragmentView.postDelayed(() -> mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
                return;
            }
        }

        final TLRPC.TL_account_sendChangePhoneCode req = new TLRPC.TL_account_sendChangePhoneCode();
        req.phone_number = phone;
        req.settings = new TLRPC.TL_codeSettings();
        //req.settings.allow_flashcall = simcardAvailable && allowCall;
        req.settings.allow_flashcall = false;
        req.settings.allow_app_hash = ApplicationLoader.hasPlayServices;
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Activity.MODE_PRIVATE);
        if (req.settings.allow_app_hash) {
            preferences.edit().putString("sms_hash", BuildVars.SMS_HASH).commit();
        } else {
            preferences.edit().remove("sms_hash").commit();
        }
        XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            progressDialog.dismiss();
            if (error == null) {
                TLRPC.TL_auth_sentCode res = (TLRPC.TL_auth_sentCode) response;
                phoneHash = res.phone_code_hash;
                mTimer.start();
                ToastUtils.show(LocaleController.getString("SendSuccess", R.string.SendSuccess));
            } else {
                if (error.text.contains("PHONE_NUMBER_INVALID")) {
                    ToastUtils.show(R.string.InvalidPhoneNumberTips);
                    mLlPhoneContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
                    fragmentView.postDelayed(() -> mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
                } else if (error.text.contains("PHONE_CODE_EMPTY") || error.text.contains("PHONE_CODE_INVALID")) {
                    ToastUtils.show(R.string.InvalidCode);
                } else if (error.text.contains("PHONE_CODE_EXPIRED")) {
                    ToastUtils.show(R.string.CodeExpired);
                } else if (error.text.startsWith("FLOOD_WAIT")) {
                    ToastUtils.show(R.string.FloodWait);
                } else if (error.text.startsWith("PHONE_NUMBER_OCCUPIED")) {
                    ToastUtils.show(LocaleController.formatString("ChangePhoneNumberOccupied", R.string.ChangePhoneNumberOccupied, phoneNumber));
                } else if (error.text.contains("IPORDE_LIMIT")) {
                    ToastUtils.show(LocaleController.getString("IpOrDeLimit", R.string.IpOrDeLimit));
                } else if (error.text.equals("INTERNAL")) {
                    ToastUtils.show(LocaleController.getString("InternalError", R.string.InternalError));
                } else {
                    ToastUtils.show(R.string.ErrorOccurred);
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors);
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);

        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        progressDialog.show();
    }

    private void submit() {
        String phoneNumber = mEtPhoneNumber.getText().toString().trim();
        String countryCode = mTvCountryCode.getText().toString();
        final TLRPC.TL_account_changePhone req = new TLRPC.TL_account_changePhone();
        req.phone_number = countryCode.replace("+", "") + " " + phoneNumber;
        req.phone_code = mEtCode.getText().toString().trim();
        req.phone_code_hash = phoneHash;
        XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            progressDialog.dismiss();
            if (error == null) {
                TLRPC.User user = (TLRPC.User) response;
                UserConfig.getInstance(currentAccount).setCurrentUser(user);
                UserConfig.getInstance(currentAccount).saveConfig(true);
                ArrayList<TLRPC.User> users = new ArrayList<>();
                users.add(user);
                MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, true, true);
                MessagesController.getInstance(currentAccount).putUser(user, false);
                finishFragment();
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
            } else {
                if (error.text.contains("PHONE_NUMBER_INVALID")) {
                    ToastUtils.show(R.string.InvalidPhoneNumberTips);
                    mLlPhoneContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
                    fragmentView.postDelayed(() -> mLlPhoneContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
                } else if (error.text.contains("PHONE_CODE_EMPTY") || error.text.contains("PHONE_CODE_INVALID")) {
                    ToastUtils.show(R.string.VerificationCodeError);
                    mLlCodeContainer.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), 0xFFF74C31, AndroidUtilities.dp(5)));
                    fragmentView.postDelayed(() -> mLlCodeContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))), 3000);
                } else if (error.text.contains("PHONE_CODE_EXPIRED")) {
                    ToastUtils.show(R.string.CodeExpired);
                } else if (error.text.startsWith("FLOOD_WAIT")) {
                    ToastUtils.show(R.string.FloodWait);
                } else {
                    ToastUtils.show(error.text);
                }
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors);
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);

        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        progressDialog.show();
    }

    private CountDownTimer mTimer = new CountDownTimer(60 * 1000, 1000) {
        @SuppressLint("SetTextI18n")
        @Override
        public void onTick(long millisUntilFinished) {
            mTvSendCode.setText(millisUntilFinished / 1000 + "s后重发");
            mTvSendCode.setTextColor(0xFF3BBCFF);
            mTvSendCode.setEnabled(false);
        }

        @Override
        public void onFinish() {
            mTvSendCode.setText(LocaleController.getString("GetPhoneCode", R.string.GetPhoneCode));
            mTvSendCode.setTextColor(0xFF333333);
            mTvSendCode.setEnabled(true);
        }
    };

    @OnClick({R.id.tv_country_code, R.id.iv_clear, R.id.tv_send_code, R.id.btn_submit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.tv_country_code:
                CountrySelectActivity fragment = new CountrySelectActivity(true);
                fragment.setCountrySelectActivityDelegate(country -> {
                    mTvCountryCode.setText("+" + country.code);
                    mEtPhoneNumber.setFilters(new InputFilter[]{new InputFilter.LengthFilter(country.phoneFormat.replace(" ", "").length()) {
                    }});
                });
                presentFragment(fragment);
                break;
            case R.id.iv_clear:
                if (mEtPhoneNumber != null) {
                    mEtPhoneNumber.setText(null);
                }
                break;
            case R.id.tv_send_code:
                check(true);
                break;
            case R.id.btn_submit:
                check(false);
                break;
        }
    }

    @Override
    public void onFragmentDestroy() {
        if (mEtPhoneNumber != null && phoneNumberWatcher != null) {
            mEtPhoneNumber.removeTextChangedListener(phoneNumberWatcher);
        }
        if (mEtCode != null && codeWatcher != null) {
            mEtCode.removeTextChangedListener(codeWatcher);
        }
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        super.onFragmentDestroy();
    }
}
