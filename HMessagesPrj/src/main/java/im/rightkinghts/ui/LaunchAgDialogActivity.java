package im.rightkinghts.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.blankj.utilcode.util.SpanUtils;

import java.util.List;

import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.WebViewAppCompatActivity;

public class LaunchAgDialogActivity extends AppCompatActivity {

    private boolean startPressed;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*设置状态栏*/
        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        try {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } catch (Exception e) {
            FileLog.e(e);
        }
        showPrivacyPermissionDialog();
    }

    private void showPrivacyPermissionDialog() {
        SharedPreferences sp = MessagesController.getGlobalMainSettings();
        if (!sp.getBoolean("isFSPrivacy", true)) {
            toLaunchPage();
            return;
        }
        WalletDialog dialog = new WalletDialog(this);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        SpanUtils span = new SpanUtils();
        span
                .append(LocaleController.getString(R.string.PrivacyAgreement1))
                .append(LocaleController.getString(R.string.UserAgreementOnly))
                .setClickSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        Intent intent = new Intent(LaunchAgDialogActivity.this, WebViewAppCompatActivity.class);
                        intent.putExtra("url", Constants.URL_USER_AGREEMENT);
                        startActivity(intent);
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                    }
                })
                .append("、")
                .append(LocaleController.getString(R.string.PrivacyAgreement))
                .setClickSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        Intent intent = new Intent(LaunchAgDialogActivity.this, WebViewAppCompatActivity.class);
                        intent.putExtra("url", Constants.URL_PRIVACY_POLICY);
                        startActivity(intent);
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                    }
                })
                .append(LocaleController.getString(R.string.PrivacyAgreement2));
        dialog.setMessage(span.create(), false, false);
        dialog.setTitle(LocaleController.getString(R.string.PrivacyAgreement));
        dialog.setNegativeButton(LocaleController.getString(R.string.Disagree), Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                killAppProcess();
                finish();
            }
        });
        dialog.setPositiveButton(LocaleController.getString(R.string.Agree), Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (startPressed) {
                    return;
                }
                setNotFirstLaunch();
                startPressed = true;
                toLaunchPage();
            }
        });
        dialog.show();
    }

    private void toLaunchPage() {
        Intent intent2 = new Intent(LaunchAgDialogActivity.this, LaunchActivity.class);
        intent2.putExtra("fromIntro", true);
        startActivity(intent2);
        finish();
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/25 15:38
     * Description: 设置不是第一次启动app
     */
    private void setNotFirstLaunch() {
        SharedPreferences sp = MessagesController.getGlobalMainSettings();
        if (sp.getBoolean("isFSPrivacy", true)) {
            SharedPreferences.Editor editor = sp.edit();
            editor.putBoolean("isFSPrivacy", false);
            editor.commit();
        }
    }

    public void killAppProcess() {
        //注意：不能先杀掉主进程，否则逻辑代码无法继续执行，需先杀掉相关进程最后杀掉主进程
        ActivityManager mActivityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> mList = mActivityManager.getRunningAppProcesses();
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : mList) {
            if (runningAppProcessInfo.pid != android.os.Process.myPid()) {
                android.os.Process.killProcess(runningAppProcessInfo.pid);
            }
        }
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

}
