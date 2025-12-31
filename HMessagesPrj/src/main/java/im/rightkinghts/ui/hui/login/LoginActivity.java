package im.rightkinghts.ui.hui.login;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.app.protect.AppProtectManager;
import com.fm.openinstall.OpenInstall;

import java.util.ArrayList;
import java.util.Locale;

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
import im.rightkinghts.network.NetworkConstant;
import im.rightkinghts.network.OSSChat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.ui.ExternalActionActivity;
import im.rightkinghts.ui.IndexActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.utils.DeviceUtils;
import im.rightkinghts.utils.FingerprintUtil;

public class LoginActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private AppTextView tvTips;

    public TextView backupIpAddressLog;

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.getBackupIpStatus);
        return super.onFragmentCreate();
    }


    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= 23 && getParentActivity().checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            getParentActivity().requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, 6);
            return false;
        }
        return true;
    }


    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_login_layout, null);

        actionBar.setAddToContainer(false);
        fragmentView.findViewById(R.id.tv_service).setOnClickListener(view -> {
            getServerUrl();
        });
        fragmentView.findViewById(R.id.tv_service).setVisibility(BuildVars.ENABLE_ME_ONLINE_SERVICE? View.VISIBLE : View.GONE);
        tvTips = fragmentView.findViewById(R.id.tvTips);

        // tvTips.setOnClickListener(new View.OnClickListener() {
        //     @Override
        //     public void onClick(View view) {
        //         login();
        //     }
        // });

        // 显示获取备用ip日志
        backupIpAddressLog = new TextView(context);
        backupIpAddressLog.setTextColor(getParentActivity().getResources().getColor(R.color.black));
        backupIpAddressLog.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        ((FrameLayout) fragmentView).addView(backupIpAddressLog, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 16, 160, 16, 16));

//        if (checkPermission()) {
        login2();
//        }


        return fragmentView;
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
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResultFragment(requestCode, permissions, grantResults);
        if (requestCode == 6) {
            if (grantResults != null && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                login2();
            }
        }
    }

    /**
     * 自动注册协议，根据设备指纹自动生成账户
     * 使用新的指纹生成方式，用于迁移已经注册的用户信息
     */
    private void login2() {
        String oldFingerprint = DeviceUtils.getDeviceId2(getParentActivity());
        String newFingerprint = FingerprintUtil.getDeviceId(getParentActivity());
        TLRPCLogin.TL_auth_SignAuto2 req = new TLRPCLogin.TL_auth_SignAuto2();
        String uuid = DeviceUtils.getDeviceId(getParentActivity());
        if (NetworkConstant.isA){
            uuid = AppProtectManager.getUniqueID();
        }
        req.phone_uuid = uuid;
        req.ip = uuid;
        req.company_tag = BuildVars.COMPANY_TAG;
        req.device_old = oldFingerprint;
        req.device_new = newFingerprint;
        Log.d("bond", "oldFingerprint = " + oldFingerprint + " ---- newFingerprint = " + newFingerprint);
        ConnectionsManager.getInstance(currentAccount)
                .bindRequestToGuid(ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    if (error == null) {
                        //说明是新用户，理论上不存在这种可能，因为目前只有通过验证码才能注册
                        if (response instanceof TLRPC.TL_auth_authorizationSignUpRequired) {
                        } else if (response instanceof TLRPC.TL_auth_authorization) {
                            //老用户
                            // TODO: 2021/7/9 需要检测老用户是否已经设置过登录
                            if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL){
                                OpenInstall.reportRegister();
                                OpenInstall.reportEffectPoint("Registration",1);
                                Log.d("bond", "注册成功");
                            }
                            Log.e("debug","response"+ JSONObject.toJSONString(response));
                            onAuthSuccess((TLRPC.TL_auth_authorization) response);
                            SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("deviceConfig", Context.MODE_PRIVATE);
                            sharedPreferences.edit().putString("device_fingerprint", newFingerprint).commit();
                        }
                    } else {
                        parseError(error, "");
                    }
                }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin), classGuid);
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        getConnectionsManager().cancelRequestsForGuid(classGuid);
    }

    /**
     * 登录成功后的操作
     */
    protected void onAuthSuccess(TLRPC.TL_auth_authorization res) {
        Log.i("onAuthSuccess" , "forLOGIN");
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
        if (getParentActivity() instanceof LaunchActivity) {
            // modified by J 2019/10/14 17:40
            // desc: 修改登录成功后跳转的界面
            // presentFragment(new DialogsActivity(null), true);
            presentFragment(new IndexActivity(), true);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
        } else if (getParentActivity() instanceof ExternalActionActivity) {
            ((ExternalActionActivity) getParentActivity()).onFinishLogin();
        }
    }


    protected void parseError(TLRPC.TL_error error, String extra) {
        if (error != null && !TextUtils.isEmpty(error.text)) {
            if (error.text.contains("PHONE_NUMBER_INVALID")) {
                needShowInvalidAlert(extra, false);
            } else if (error.text.contains("PHONE_PASSWORD_FLOOD")) {
                needShowAlert(LocaleController.getString(R.string.FloodWait));
            } else if (error.text.contains("PHONE_NUMBER_FLOOD")) {
                needShowAlert(LocaleController.getString(R.string.PhoneNumberFlood));
            } else if (error.text.contains("PHONE_NUMBER_BANNED") || error.text.contains("ACCOUNT_RESTRICTED")) {
                needShowInvalidAlert(extra, true);
            } else if (error.text.contains("PHONE_CODE_EMPTY") || error.text.contains("PHONE_CODE_INVALID")) {
                needShowAlert(LocaleController.getString("InvalidCode", R.string.InvalidCode));
            } else if (error.text.contains("PHONE_CODE_EXPIRED")) {
                needShowAlert(LocaleController.getString("VerificationcodeExpired", R.string.VerificationcodeExpired));
            } else if (error.text.startsWith("FLOOD_WAIT")) {
                needShowAlert(LocaleController.getString(R.string.FloodWait));
            } else if (error.text.startsWith("CODE_VERIFY_LIMIT")) {
                needShowAlert(LocaleController.getString(R.string.CODE_VERIFY_LIMIT));
            } else if (error.text.startsWith("CODE_INVALID")) {
                needShowAlert(LocaleController.getString(R.string.InvalidCode));
            } else if (error.text.startsWith("PASSWORD_ERROR")) {
                needShowAlert(LocaleController.getString(R.string.LoginPwdError));
            } else if (error.text.startsWith("PHONE_NOT_SIGNUP") || error.text.startsWith("USERNAME_NOT_EXIST")) {
                needShowAlert(LocaleController.getString(R.string.UserNotRegistered));
            } else if (error.text.startsWith("PHONE_NUMBER_OCCUPIED")) {
                needShowAlert(LocaleController.getString(R.string.UsernameAlreadyExists));
            } else if (error.text.startsWith("CURRENT_PWD_ERR")) {
                needShowAlert(LocaleController.getString(R.string.OldPwdError));
            } else if (error.text.startsWith("NOTEQUAL_TAG")) {
                needShowAlert(LocaleController.getString(R.string.LoginPwdError));
            } else if (error.text.startsWith("PASSWORD_INVALID")) {
                needShowAlert(LocaleController.getString(R.string.PasswordDoNotMatch));
            } else if (error.text.startsWith("PASSWORD_MANY")) {
                needShowAlert(LocaleController.getString(R.string.PWdErrorMany));
            } else if (error.text.startsWith("USERNAME_INVALID")) {
                needShowAlert(LocaleController.getString(R.string.UsernameInvalid));
            } else if (error.text.startsWith("USERNAME_OCCUPIED")) {
                needShowAlert(LocaleController.getString(R.string.UsernameInUse));
            }
            //            else if (error.code != -1000) {
            //                needShowAlert(LocaleController.getString(R.string.ErrorOccurred) + "\n" + error.text);
            //            }
            else {
                needShowAlert(LocaleController.getString(R.string.OperationFailedPleaseTryAgain) + "\n" + error.text);
            }
        }
    }

    /**
     * 显示手机号码无效的弹窗
     *
     * @param phoneNumber 手机号码
     * @param banned      改手机号是否已被封禁
     */
    protected void needShowInvalidAlert(final String phoneNumber, final boolean banned) {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        if (banned) {
            builder.setMessage(LocaleController.getString(R.string.BannedPhoneNumber));
        } else {
            builder.setMessage(LocaleController.getString(R.string.InvalidPhoneNumber));
        }
        builder.setNeutralButton(LocaleController.getString(R.string.BotHelp), (dialog, which) -> {
            try {
                PackageInfo pInfo =
                        ApplicationLoader.applicationContext.getPackageManager().getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
                String version = String.format(Locale.US, "%s (%d)", pInfo.versionName, pInfo.versionCode);

                Intent mailer = new Intent(Intent.ACTION_SEND);
                mailer.setType("message/rfc822");
                mailer.putExtra(Intent.EXTRA_EMAIL, new String[]{"login@stel.com"});
                if (banned) {
                    mailer.putExtra(Intent.EXTRA_SUBJECT, "Banned phone number: " + phoneNumber);
                    mailer.putExtra(Intent.EXTRA_TEXT, "I'm trying to use my mobile phone number: " + phoneNumber + "\nBut rightkinghts says it's banned. " +
                            "Please help.\n\nApp version: " + version + "\nOS version: SDK " + Build.VERSION.SDK_INT + "\nDevice Name: " + Build.MANUFACTURER + Build.MODEL + "\nLocale: " + Locale.getDefault());
                } else {
                    mailer.putExtra(Intent.EXTRA_SUBJECT, "Invalid phone number: " + phoneNumber);
                    mailer.putExtra(Intent.EXTRA_TEXT, "I'm trying to use my mobile phone number: " + phoneNumber + "\nBut rightkinghts says it's invalid. " +
                            "Please help.\n\nApp version: " + version + "\nOS version: SDK " + Build.VERSION.SDK_INT + "\nDevice Name: " + Build.MANUFACTURER + Build.MODEL + "\nLocale: " + Locale.getDefault());
                }
                getParentActivity().startActivity(Intent.createChooser(mailer, "Send email..."));
            } catch (Exception e) {
                needShowAlert(LocaleController.getString(R.string.NoMailInstalled));
            }
        });
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        showDialog(builder.create());
    }

    /**
     * 显示弹窗
     *
     * @param text 提示文字信息
     */
    protected void needShowAlert(String text) {
        if (text == null || getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setMessage(text);
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        showDialog(builder.create());
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.getBackupIpStatus) {
            Log.e("debug","args=="+(String) args[0]);

            if (backupIpAddressLog != null) {
                if (getParentActivity() != null) {
                    backupIpAddressLog.setText((String)args[0]+"（"+AndroidUtilities.getVersionName(getParentActivity())+"）");
                }
            }
        }
    }
}
