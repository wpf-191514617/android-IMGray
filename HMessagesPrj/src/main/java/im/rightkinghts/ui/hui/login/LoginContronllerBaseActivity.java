package im.rightkinghts.ui.hui.login;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.ScreenUtils;

import java.util.Locale;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.RegexUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.translate.MD5;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.SlideView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.TwoPasswordCheckDialog;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.KeyboardChangeListener;
import im.rightkinghts.ui.utils.timer.RunningFlagCountDownTimer;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/15 09:52
 * @last-modified-date: 2021/7/15 09:52
 * @description:
 */
public abstract class LoginContronllerBaseActivity extends BaseFragment implements KeyboardChangeListener.KeyBoardListener {

    protected FrameLayout rootView;

    protected FrameLayout actionBarContainer;
    //pages的包裹viewGroup
    protected FrameLayout contentContainer;

    protected ThisView[] pages;
    //当前page的index
    protected int currentViewIndex;
    //是否是新用户
    protected boolean newAccount;
    //是否能够返回
    protected boolean canBack = true;
    //键盘监听
    protected KeyboardChangeListener mKeyboardChangeListener;
    //键盘是否弹起
    protected boolean keyboardIsShown;


    public LoginContronllerBaseActivity() {
        this(UserConfig.selectedAccount, null);
    }

    /**
     * @param account 当前分配的账户下标
     */
    public LoginContronllerBaseActivity(int account, Bundle args) {
        super();
        if (args == null) {
            args = new Bundle();
        }
        args.putInt("account", account);
        args.putBoolean("newAccount", account != UserConfig.selectedAccount);
        setArguments(args);
    }

    @Override
    public boolean onFragmentCreate() {
        if (getArguments() != null) {
            currentAccount = getArguments().getInt("account");
            newAccount = getArguments().getBoolean("newAccount", false);
            canBack = getArguments().getBoolean("canBack", true);
            if (canBack) {
                int hasCount = 0;
                for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
                    if (!UserConfig.getInstance(i).isClientActivated()) {
                        hasCount += 1;
                    }
                }
                if (hasCount == UserConfig.MAX_ACCOUNT_COUNT) {
                    canBack = false;
                }
            }
        }
        return super.onFragmentCreate();
    }

    @SuppressLint("RtlHardcoded")
    @Override
    public View createView(Context context) {
        rootView = new FrameLayout(context);
        ScrollView scrollView = new ScrollView(context) {
            @Override
            public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
                rectangle.bottom += AndroidUtilities.dp(40);
                return super.requestChildRectangleOnScreen(child, rectangle, immediate);
            }
        };
        scrollView.setFillViewport(true);
        fragmentView = rootView;
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rootView.addView(scrollView, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
        mKeyboardChangeListener = new KeyboardChangeListener(scrollView);
        mKeyboardChangeListener.setKeyBoardListener(this);
        contentContainer = new FrameLayout(context);
        scrollView.addView(contentContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
        initActionBar();
        initView();
        return fragmentView;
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

    @SuppressLint("RtlHardcoded")
    protected void initActionBar() {
        actionBar.setAddToContainer(false);
        actionBar.setBackgroundColor(0);
        actionBar.setCastShadows(false);
        actionBarContainer = new FrameLayout(getParentActivity());
        actionBarContainer.setBackgroundColor(0);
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
    }

    protected abstract void initView();

    protected abstract void initPages(int newPageIndex);

    protected void setAcitonBar(int newPageIndex, ThisView thisView) {
        if (canBack) {
            actionBar.setBackButtonImage(thisView.needBackButton() || newAccount ? R.mipmap.ic_back : 0);
        }
    }

    protected final void toPage(int newPageIndex, boolean animated, Bundle params, boolean back) {
        initPages(newPageIndex);
        if (pages[newPageIndex] == null) {
            return;
        }
        if (currentViewIndex == newPageIndex && pages[newPageIndex].getParent() != null) {
            pages[currentViewIndex].setParams(params, false);
            return;
        }
        if (pages[newPageIndex].getParent() == null) {
            contentContainer.addView(pages[newPageIndex], LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
        }

        if (animated) {
            final ThisView outView = pages[currentViewIndex];
            final ThisView newView = pages[newPageIndex];
            newView.setClickable(true);
            currentViewIndex = newPageIndex;
            newView.setParams(params, false);
            setParentActivityTitle(newView.getHeaderName());
            setAcitonBar(newPageIndex, newView);
            newView.onShow();
            newView.setX(back ? -AndroidUtilities.displaySize.x : AndroidUtilities.displaySize.x);
            newView.setVisibility(View.VISIBLE);

            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    outView.clearFocus();
                    outView.setVisibility(View.GONE);
                    outView.setX(0);
                    newView.onShowEnd();
                }
            });
            animatorSet.playTogether(
                    ObjectAnimator.ofFloat(outView, View.TRANSLATION_X, back ? AndroidUtilities.displaySize.x : -AndroidUtilities.displaySize.x),
                    ObjectAnimator.ofFloat(newView, View.TRANSLATION_X, 0));
            animatorSet.setDuration(300);
            animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
            animatorSet.start();
        } else {
            pages[currentViewIndex].setVisibility(View.GONE);
            currentViewIndex = newPageIndex;
            pages[newPageIndex].setParams(params, false);
            pages[newPageIndex].setVisibility(View.VISIBLE);
            pages[newPageIndex].onShow();
            pages[newPageIndex].onShowEnd();
            setAcitonBar(newPageIndex, pages[newPageIndex]);
            setParentActivityTitle(pages[newPageIndex].getHeaderName());
            pages[newPageIndex].onShow();
        }
    }

    /**
     * 解析并弹窗提示错误信息
     *
     * @param error 错误信息
     */
    protected void parseError(TLRPC.TL_error error, String extra) {
        if (error != null && !TextUtils.isEmpty(error.text)) {
            if (error.text.contains("PHONE_NUMBER_INVALID")) {
                needShowInvalidAlert(extra, false);
            } else if (error.text.contains("PHONE_PASSWORD_FLOOD")) {
                needShowAlert(LocaleController.getString(R.string.FloodWait));
            } else if (error.text.contains("PHONE_NUMBER_FLOOD")) {
                needShowAlert(LocaleController.getString(R.string.PhoneNumberFlood));
            } else if (error.text.contains("PHONE_NUMBER_BANNED") || error.text.contains("ACCOUNT_RESTRICTED")|| error.text.contains("ACCOUNT_BLOCKED")) {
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
            } else if (error.text.contains("IPORDE_LIMIT")) {
                needShowAlert(LocaleController.getString("IpOrDeLimit", R.string.IpOrDeLimit));
            } else if (error.text.equals("INTERNAL")) {
                needShowAlert(LocaleController.getString("InternalError", R.string.InternalError));
            } else if (error.text.startsWith("GOOGLE_KEY_ERROR")) {
                ToastUtils.show(LocaleController.getString(R.string.GOOGLEKEYERROR));
            }

            else if (error.text.equals("SINGLE_LIMIT")) {
                ToastUtils.show(LocaleController.getString(R.string.SINGLE_LIMIT));
            } else if (error.text.equals("WHITENULL")) {
                ToastUtils.show(LocaleController.getString(R.string.WHITENULL));
            } else if (error.text.equals("NOTENQUALIP")) {
                ToastUtils.show(LocaleController.getString(R.string.NOTENQUALIP));
            } else if (error.text.equals("OLD_VERSION_RESTRICT")) {
                ToastUtils.show(LocaleController.getString(R.string.OLD_VERSION_RESTRICT));
            } else if (error.text.equals("IP_BLOCKED")) {
                ToastUtils.show(LocaleController.getString(R.string.IP_BLOCKED));
            } else if (error.text.equals("FLOOD_WAIT_60")) {
                ToastUtils.show(LocaleController.getString(R.string.FLOOD_WAIT_60));
            } else if (error.text.equals("TYPE_CAST_ERROR")) {
                ToastUtils.show(LocaleController.getString(R.string.TYPE_CAST_ERROR));
            } else if (error.text.equals("IP_SPEED_LIMIT")) {
                ToastUtils.show(LocaleController.getString(R.string.IP_SPEED_LIMIT));
            } else if (error.text.equals("RPC_FAIL")) {
                ToastUtils.show(LocaleController.getString(R.string.RPC_FAIL));
            } else if (error.text.equals("INTERNAL_ERROR")||error.text.equals("INTERNAL_ERRORO")) {
                ToastUtils.show(LocaleController.getString(R.string.INTERNAL_ERROR));
            } else if (error.text.equals("USERDELETE")) {
                ToastUtils.show(LocaleController.getString(R.string.USERDELETE));
            } else if (error.text.equals("NOT_ENGOGH")) {
                ToastUtils.show(LocaleController.getString(R.string.NOT_ENGOGH));
            } else if (error.text.equals("UNKNOWN_SOURCE_BLOCKED")) {
                ToastUtils.show(LocaleController.getString(R.string.UNKNOWN_SOURCE_BLOCKED));
            } else if (error.text.equals("NAME_TOO_LONG")) {
                ToastUtils.show(LocaleController.getString(R.string.NAME_TOO_LONG));
            } else if (error.text.equals("InvalidName")) {
                ToastUtils.show(LocaleController.getString(R.string.InvalidNames));
            } else if (error.text.equals("PROXYCODE_INVALID")) {
                ToastUtils.show(LocaleController.getString(R.string.PROXYCODE_INVALID));
            }else if (error.text.equals("AUTH_CODE_APPLY_AGAIN")){
                // 申请失败,重新申请授权码
                ToastUtils.show(LocaleController.getString(R.string.AUTH_CODE_APPLY_AGAIN));
            }else if (error.text.equals("AUTH_CODE_APPLY_ALREADY")){
                // 已有人在申请授权码，请等待
                ToastUtils.show(LocaleController.getString(R.string.AUTH_CODE_APPLY_ALREADY));
            }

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
                PackageInfo pInfo = ApplicationLoader.applicationContext.getPackageManager().getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
                String version = String.format(Locale.US, "%s (%d)", pInfo.versionName, pInfo.versionCode);

                Intent mailer = new Intent(Intent.ACTION_SEND);
                mailer.setType("message/rfc822");
                mailer.putExtra(Intent.EXTRA_EMAIL, new String[]{"login@stel.com"});
                if (banned) {
                    mailer.putExtra(Intent.EXTRA_SUBJECT, "Banned phone number: " + phoneNumber);
                    mailer.putExtra(Intent.EXTRA_TEXT, "I'm trying to use my mobile phone number: " + phoneNumber + "\nBut rightkinghts says it's banned. Please help.\n\nApp version: " + version + "\nOS version: SDK " + Build.VERSION.SDK_INT + "\nDevice Name: " + Build.MANUFACTURER + Build.MODEL + "\nLocale: " + Locale.getDefault());
                } else {
                    mailer.putExtra(Intent.EXTRA_SUBJECT, "Invalid phone number: " + phoneNumber);
                    mailer.putExtra(Intent.EXTRA_TEXT, "I'm trying to use my mobile phone number: " + phoneNumber + "\nBut rightkinghts says it's invalid. Please help.\n\nApp version: " + version + "\nOS version: SDK " + Build.VERSION.SDK_INT + "\nDevice Name: " + Build.MANUFACTURER + Build.MODEL + "\nLocale: " + Locale.getDefault());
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

    /**
     * 检测输入的密码是否符合规则
     */
    protected boolean checkPasswordRule(TextView et, boolean showErrorToast) {
        if (et == null || et.length() == 0) {
            return false;
        }
        String input = et.getText().toString().trim();
        if (input.length() < 8 || input.length() > 16 || !RegexUtils.hasLetterAndNumber(input, false)) {
            if (showErrorToast) {
                ToastUtils.show(R.string.LoginPwdRule);
            }
            return false;
        }
        return true;
    }

    /**
     * 检测输入的密码是否符合规则
     */
    protected boolean checkPasswordRule(String input) {
        return !TextUtils.isEmpty(input) && input.length() >= 8 && input.length() <= 16 && RegexUtils.hasLetterAndNumber(input, false);
    }

    /**
     * 检测输入的用户名是否符合规则
     */
    protected boolean checkUserNameRule(String input) {
        return !TextUtils.isEmpty(input) && input.length() >= BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH
                && input.length() <= BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH
                && RegexUtils.firstLetterIsEnglishLetter(input)
                && isUserName(input);
    }

    public static final String REGEX_USERNAME = "^\\w{" + BuildVars.SIGN_UP_ACCOUNT_MIN_LENGTH + "," + BuildVars.SIGN_UP_ACCOUNT_MAX_LENGTH + "}(?<!_)$";

    public static boolean isUserName(CharSequence str) {
        if (str != null && str.length() > 0) {
            return Pattern.compile(REGEX_USERNAME).matcher(str).matches();
        }
        return false;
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
                Bundle bundle = args.getBundle("currentIndexB" + i);
                t.restoreStateParams(bundle);
            }
        }
    }

    @Override
    public boolean onBackPressed() {
        if (pages != null) {
            if (currentViewIndex == 0) {
                if (canBack) {
                    for (ThisView v : pages) {
                        if (v != null) {
                            v.onDestroyActivity();
                            v = null;
                        }
                    }
                    return true;
                }
            } else if (currentViewIndex == 1) {
                pages[currentViewIndex].onBackPressed(true);
                toPage(0, true, null, true);
            } else if (currentViewIndex == 2) {
                pages[currentViewIndex].onBackPressed(true);
                toPage(1, true, null, true);
            }
        }
        return false;
    }

    @Override
    public void onKeyboardChange(boolean isShow, int keyboardHeight) {
        keyboardIsShown = isShow;
        View btn = pages[currentViewIndex].btn;
        if (!isFinishing() && btn != null && actionBar != null && isShow && fragmentView instanceof ScrollView) {
            int fb = ScreenUtils.getScreenHeight();
            int bgnb = btn.getBottom();
            int height = keyboardHeight + AndroidUtilities.dp(10) - (fb - bgnb);
            height = newAccount ? height + (actionBar != null ? actionBar.getHeight() : 0) : height;
            ((ScrollView) fragmentView).smoothScrollBy(0, height);
        }
//        if (!isShow) {
//            fragmentView.clearAnimation();
//            AnimatorSet set = new AnimatorSet();
//            set.setInterpolator(new AccelerateDecelerateInterpolator());
//            set.setDuration(200);
//            set.play(ObjectAnimator.ofFloat(fragmentView, View.TRANSLATION_Y, fragmentView.getBottom(), fragmentView.getBottom() + keyboardHeight));
//            set.start();
//        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (pages != null) {
            for (ThisView page : pages) {
                if (page != null) {
                    page.onDestroyActivity();
                    page = null;
                }
            }
            pages = null;
        }
        if (mKeyboardChangeListener != null) {
            mKeyboardChangeListener.destroy();
            mKeyboardChangeListener = null;
        }
        rootView = null;
    }


    public static class ThisView extends SlideView {

        @BindView(R.id.btn)
        MryRoundButton btn;
        private Unbinder unbinder;
        protected Bundle params;
        protected RunningFlagCountDownTimer countDownTimer;


        public ThisView(Context context) {
            super(context);
        }

        @Override
        public void setParams(Bundle params, boolean restore) {
            super.setParams(params, restore);
            if (params != null) {
                this.params = params;
            }
        }

        @Override
        public Bundle getParams() {
            return params;
        }

        protected void initView() {
            unbinder = ButterKnife.bind(this, this);
            btn.setPrimaryRadiusAdjustBoundsFillStyle();
            loadSaveState();
        }

        @Override
        public void onShow() {
            super.onShow();
        }

        protected void onShowEnd() {
            setClickable(true);
//            setFocusable(true);
//            setFocusableInTouchMode(true);
        }

        protected boolean checkEnterInfo(boolean sendSmsCode, boolean showErrorToast, boolean toNextStep) {
            return true;
        }

        @Override
        public boolean needBackButton() {
            return true;
        }

        @Override
        public void saveStateParams(Bundle bundle) {
            super.saveStateParams(bundle);
        }

        protected SharedPreferences getSp() {
            return ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
        }

        protected void loadSaveState() {
            SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("logininfo2", Context.MODE_PRIVATE);
            long mills = preferences.getLong("countDownTimer", 0);
            if (mills > 0) {
                startCountDownTimer(mills);
            }
        }

        protected void saveLastSendSmsTime() {
            SharedPreferences.Editor editor = getSp().edit();
            editor.putLong("last_time", System.currentTimeMillis());
            editor.apply();
        }

        protected long getLastSendSmsTime() {
            return getSp().getLong("last_time", 0);
        }

        protected void startCountDownTimer(long countDownMills) {
            if (countDownTimer == null) {
                countDownTimer = new RunningFlagCountDownTimer(countDownMills, 1000) {

                    @Override
                    public void onTick(long millisUntilFinished) {
                        super.onTick(millisUntilFinished);
                        onTimerTick(millisUntilFinished);
                    }

                    @Override
                    public void onFinish() {
                        super.onFinish();
                        onTimerFinish();
                    }
                };
                countDownTimer.startInternal();
            }
        }

        protected void onTimerTick(long millisUntilFinished) {
            if (btn != null) {
                btn.setText(LocaleController.formatString("ResendPhoneCodeCountDown2", R.string.ResendPhoneCodeCountDown2, millisUntilFinished / 1000));
                btn.setEnabled(false);
            }
        }

        protected void onTimerFinish() {
            if (btn != null) {
                btn.setText(LocaleController.getString(R.string.SendVerifyCode));
                btn.setEnabled(true);
            }
        }

        protected void stopTimer() {
            try {
                if (countDownTimer != null && countDownTimer.isRunning()) {
                    countDownTimer.cancelInternal();
                    countDownTimer = null;
                }
            } catch (Exception e) {
            }
        }

        @Override
        public void onDestroyActivity() {
            super.onDestroyActivity();
            stopTimer();
            if (unbinder != null) {
                try {
                    unbinder.unbind();
                } catch (Exception e) {
                }
                unbinder = null;
            }
            params = null;
        }
    }
}
