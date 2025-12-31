package im.rightkinghts.ui.actionbar;

import android.animation.AnimatorSet;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import butterknife.ButterKnife;
import butterknife.Unbinder;
import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.DownloadController;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocationController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.SecretChatHelper;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.wallet.WalletController;

/**
 * Copyright (C), 2019,
 *
 * @author: J
 * @create-date:
 * @description: App 显示逻辑，view的控制基类
 */
public class BaseFragment {

    //已经销毁
    private boolean isFinished;
    //正在销毁
    private boolean finishing;
    //显示的对话框，用于返回该页面后对话框的重现
    protected Dialog visibleDialog;
    //当前用户标志， 多用户系统
    protected int currentAccount = UserConfig.selectedAccount;
    //显示的容器(程序给用户的内容添加到该view中)
    protected View fragmentView;
    //父布局容器
    protected ActionBarLayout parentLayout;
    //真正显示的标题内容
    protected ActionBar actionBar;
    //预览模式
    protected boolean inPreviewMode;
    //界面标识
    protected int classGuid;
    //传值容器
    protected Bundle arguments;
    //是否打开滑动返回
    protected boolean swipeBackEnabled = true;
    //是否拥有背景
    protected boolean hasOwnBackground = false;
    //是否暂停
    protected boolean isPaused = true;
    //ButterKnife
    private Unbinder unbinder;
    //actionBar默认的背景
    protected Drawable defaultActionBarBackgroundDrawable;
    //红包页面中actionBar默认的背景
    protected Drawable gameActionBarBackgroundDrawable;


    public BaseFragment() {
        this(null);
    }

    public BaseFragment(Bundle args) {
        arguments = args;
        classGuid = ConnectionsManager.generateClassGuid();
        //defaultActionBarBackgroundDrawable = new ColorDrawable(Theme.getColor(Theme.key_actionBarDefault));
        isFinished = false;
        finishing = false;
    }


    /**
     * 设置当前用户标识
     *
     * @author: J
     * @create-date: 2019/9/29 20:43
     * @version: 1.0
     */
    public void setCurrentAccount(int account) {
        if (fragmentView != null) {     //
            throw new IllegalStateException("trying to set current account when fragment UI already created");
        }
        currentAccount = account;
    }

    public ActionBarLayout getParentLayout() {
        return parentLayout;
    }

    public ActionBar getActionBar() {
        return actionBar;
    }

    public View getFragmentView() {
        return fragmentView;
    }

    public View createView(Context context) {
        return null;
    }

    public Bundle getArguments() {
        return arguments;
    }

    public int getCurrentAccount() {
        return currentAccount;
    }

    public int getClassGuid() {
        return classGuid;
    }

    /**
     * 设置状态栏模式
     *
     * @author: J
     * @create-date: 2019/9/29 20:46
     * @version: 1.0
     */
    protected void setInPreviewMode(boolean value) {
        inPreviewMode = value;
        if (actionBar != null) {
            if (inPreviewMode) {
                actionBar.setOccupyStatusBar(false);
            } else {
                actionBar.setOccupyStatusBar(Build.VERSION.SDK_INT >= 21);
            }
        }
    }

    /**
     * 清除ui显示
     *
     * @author: J
     * @create-date: 2019/9/29 20:55
     * @version: 1.0
     */
    protected void clearViews() {
        // 清楚主界面显示
        if (fragmentView != null) {
            ViewGroup parent = (ViewGroup) fragmentView.getParent();
            if (parent != null) {
                try {
                    onRemoveFromParent();               // 模板模式
                    parent.removeView(fragmentView);
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }
            fragmentView = null;
        }
        // 清楚标题栏显示
        if (actionBar != null) {
            ViewGroup parent = (ViewGroup) actionBar.getParent();
            if (parent != null) {
                try {
                    parent.removeView(actionBar);
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }
            actionBar = null;
        }
        parentLayout = null;
        /* 对应view置为null */
    }

    /**
     * 从parent中移除动作，对应界面自定义行为
     */
    protected void onRemoveFromParent() {

    }

    // TODO: 2019/9/29
    public void setParentFragment(BaseFragment fragment) {
        setParentLayout(fragment.parentLayout);
        fragmentView = createView(parentLayout.getContext());
    }

    /**
     * 设置父布局容器
     *
     * @author : J
     */
    protected void setParentLayout(ActionBarLayout layout) {
        if (parentLayout != layout) {
            parentLayout = layout;
            if (fragmentView != null) {
                ViewGroup parent = (ViewGroup) fragmentView.getParent();
                if (parent != null) {
                    try {
                        onRemoveFromParent();
                        parent.removeView(fragmentView);
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                }
                if (parentLayout != null && parentLayout.getContext() != fragmentView.getContext()) {
                    fragmentView = null;
                }
            }
            if (actionBar != null) {
                boolean differentParent = parentLayout != null && parentLayout.getContext() != actionBar.getContext();
                if (actionBar.getAddToContainer() || differentParent) {
                    ViewGroup parent = (ViewGroup) actionBar.getParent();
                    if (parent != null) {
                        try {
                            parent.removeView(actionBar);
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                    }
                }
                if (differentParent) {
                    actionBar = null;
                }
            }
            if (parentLayout != null && actionBar == null) {
                actionBar = createActionBar(parentLayout.getContext());
                actionBar.parentFragment = this;
            }
        }
        isFinished = false;
        finishing = false;
    }

    protected void createActionBarBackgroundDrawable() {
        defaultActionBarBackgroundDrawable = Theme.createRoundRectDrawable(0, Theme.getColor(Theme.key_actionBarDefault));
        gameActionBarBackgroundDrawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#FFFE6869"), Color.parseColor("#FFFE856B")});
    }

    /**
     * 创建一个标题栏，带默认实现方式
     *
     * @author: J
     * @create-date: 2019/9/29 21:15
     */
    protected ActionBar createActionBar(Context context) {
        createActionBarBackgroundDrawable();

        ActionBar actionBar = new ActionBar(context);

        actionBar.setBackground(defaultActionBarBackgroundDrawable);
        //actionBar.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSelector), false);
        actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarActionModeDefaultSelector), true);
        actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarDefaultIcon), false);                 // 正常模式下item颜色
        actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarActionModeDefaultIcon), true);        // actionMode模式下下icon颜色
        if (inPreviewMode) {
            actionBar.setOccupyStatusBar(false);
        }
        if (parentLayout != null) {
//            parentLayout.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
            parentLayout.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        }
        return actionBar;
    }

    public void movePreviewFragment(float dy) {
        parentLayout.movePreviewFragment(dy);
    }

    public void finishPreviewFragment() {
        parentLayout.finishPreviewFragment();
    }

    public void finishFragment() {
        finishFragment(true);
    }

    public void finishFragment(boolean animated) {
        if (isFinished || parentLayout == null) {
            return;
        }
        finishing = true;
        parentLayout.closeLastFragment(animated);
    }

    public void finishFragmentFromUp(boolean animated) {
        if (isFinished || parentLayout == null) {
            return;
        }
        finishing = true;
        parentLayout.closeLastFragmentFromUp(animated);
    }

    /**
     * 从UI栈中移除自己
     *
     * @author: J
     * @create-date: 2019/9/29 21:16
     */
    public void removeSelfFromStack() {
        if (isFinished || parentLayout == null) {
            return;
        }
        finishing = true;
        parentLayout.removeFragmentFromStack(this);
    }

    public boolean isFinishing() {
        return finishing;
    }

    public boolean onFragmentCreate() {
        return true;
    }

    public void onFragmentDestroy() {
        ConnectionsManager.getInstance(currentAccount).cancelRequestsForGuid(classGuid);    /* 销毁当前界面，取消所有的网络请求 */
        isFinished = true;                      /* 标志位置 true*/
        if (actionBar != null) {
            actionBar.setEnabled(false);
        }
        if (unbinder != null) {
            try {
                unbinder.unbind();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
    }

    public boolean needDelayOpenAnimation() {
        return false;
    }

    public void onResume() {
        isPaused = false;
        setStatusBarTheme();
    }

    protected void setStatusBarTheme() {
        if (Theme.getCurrentTheme() != null && Theme.getCurrentTheme().isDark()) {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), false);
        } else {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), true);
//            setNavigationBarColor(Theme.getColor(Theme.key_windowBackgroundGray));
            setNavigationBarColor(Theme.getColor(Theme.key_bottomBarBackground));

        }
    }

    public void onPause() {
        if (actionBar != null) {
            actionBar.onPause();
        }
        isPaused = true;
        try {
            if (visibleDialog != null && visibleDialog.isShowing() && dismissDialogOnPause(visibleDialog)) {
                visibleDialog.dismiss();
                visibleDialog = null;
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public BaseFragment getFragmentForAlert(int offset) {
        if (parentLayout == null || parentLayout.fragmentsStack.size() <= 1 + offset) {
            return this;
        }
        return parentLayout.fragmentsStack.get(parentLayout.fragmentsStack.size() - 2 - offset);
    }

    public void onConfigurationChanged(android.content.res.Configuration newConfig) {

    }

    /**
     * 按下返回键的操作
     *
     * @return true：直接有父类执行（不拦截）  false：子类自己执行（拦截）
     */
    public boolean onBackPressed() {
        return true;
    }

    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {

    }

    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {

    }

    public void setArguments(Bundle arguments) {
        this.arguments = arguments;
    }

    public void saveSelfArgs(@NonNull Bundle args) {

    }

    public void restoreSelfArgs(@NonNull Bundle args) {

    }

    public boolean presentFragmentAsPreview(BaseFragment fragment) {
        return parentLayout != null && parentLayout.presentFragmentAsPreview(fragment);
    }

    public boolean presentFragment(BaseFragment fragment) {
        return parentLayout != null && parentLayout.presentFragment(fragment);
    }

    public boolean presentFragment(BaseFragment fragment, boolean removeLast) {
        return parentLayout != null && parentLayout.presentFragment(fragment, removeLast);
    }

    public boolean presentFragment(BaseFragment fragment, boolean removeLast, boolean forceWithoutAnimation) {
        return parentLayout != null && parentLayout.presentFragment(fragment, removeLast, forceWithoutAnimation, true, false);
    }

    public boolean presentFragmentFromBottom(BaseFragment fragment, boolean removeLast, boolean forceWithoutAnimation) {
        return parentLayout != null && parentLayout.presentFragmentFromBottom(fragment, removeLast, forceWithoutAnimation, true, false);
    }

    public FragmentActivity getParentActivity() {
        if (parentLayout != null) {
            return parentLayout.parentActivity;
        }
        return null;
    }

    protected void setParentActivityTitle(CharSequence title) {
        Activity activity = getParentActivity();
        if (activity != null) {
            activity.setTitle(title);
        }
    }

    public void startActivityForResult(final Intent intent, final int requestCode) {
        if (parentLayout != null) {
            parentLayout.startActivityForResult(intent, requestCode);
        }
    }

    public void dismissCurrentDialog() {
        if (visibleDialog == null) {
            return;
        }
        try {
            visibleDialog.dismiss();
            visibleDialog = null;
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 是否在onPause状态下自动消失已经显示的dialog
     *
     * @param dialog dialog对象
     * @return true 默认自动消失   false 不自动消失
     */
    public boolean dismissDialogOnPause(Dialog dialog) {
        return true;
    }

    public boolean canBeginSlide() {
        return true;
    }

    public void onBeginSlide() {
        try {
            if (visibleDialog != null && visibleDialog.isShowing()) {
                visibleDialog.dismiss();
                visibleDialog = null;
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        if (actionBar != null) {
            actionBar.onPause();
        }
    }

    protected void onTransitionAnimationStart(boolean isOpen, boolean backward) {

    }

    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {

    }

    protected void onBecomeFullyVisible() {
        AccessibilityManager mgr = (AccessibilityManager) ApplicationLoader.applicationContext.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (mgr.isEnabled()) {
            ActionBar actionBar = getActionBar();
            if (actionBar != null) {
                String title = actionBar.getTitle();
                if (!TextUtils.isEmpty(title)) {
                    setParentActivityTitle(title);
                }
            }
        }
    }

    protected void onBecomeFullyHidden() {

    }

    protected AnimatorSet onCustomTransitionAnimation(boolean isOpen, final Runnable callback) {
        return null;
    }

    public void onLowMemory() {

    }

    public Dialog showDialog(Dialog dialog) {
        return showDialog(dialog, false, null);
    }

    public Dialog showDialog(Dialog dialog, Dialog.OnDismissListener onDismissListener) {
        return showDialog(dialog, false, onDismissListener);
    }

    public Dialog showDialog(Dialog dialog, boolean allowInTransition, final Dialog.OnDismissListener onDismissListener) {
        if (dialog == null || parentLayout == null || parentLayout.animationInProgress || parentLayout.startedTracking || !allowInTransition && parentLayout.checkTransitionAnimation()) {
            return null;
        }
        try {
            if (visibleDialog != null) {
                visibleDialog.dismiss();
                visibleDialog = null;
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        try {
            visibleDialog = dialog;
            visibleDialog.setCanceledOnTouchOutside(true);
            visibleDialog.setOnDismissListener(dialog1 -> {
                if (onDismissListener != null) {
                    onDismissListener.onDismiss(dialog1);
                }
                onDialogDismiss(visibleDialog);
                visibleDialog = null;
            });
            visibleDialog.show();
            return visibleDialog;
        } catch (Exception e) {
            FileLog.e(e);
        }
        return null;
    }

    protected void onDialogDismiss(Dialog dialog) {

    }

    public Dialog getVisibleDialog() {
        return visibleDialog;
    }

    public void setVisibleDialog(Dialog dialog) {
        visibleDialog = dialog;
    }

    public boolean extendActionMode(Menu menu) {
        return false;
    }

    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[0];
    }

    public AccountInstance getAccountInstance() {
        return AccountInstance.getInstance(currentAccount);
    }

    protected MessagesController getMessagesController() {
        return getAccountInstance().getMessagesController();
    }

    protected ContactsController getContactsController() {
        return getAccountInstance().getContactsController();
    }

    protected MediaDataController getMediaDataController() {
        return getAccountInstance().getMediaDataController();
    }

    protected ConnectionsManager getConnectionsManager() {
        return getAccountInstance().getConnectionsManager();
    }

    protected LocationController getLocationController() {
        return getAccountInstance().getLocationController();
    }

    protected NotificationsController getNotificationsController() {
        return getAccountInstance().getNotificationsController();
    }

    protected MessagesStorage getMessagesStorage() {
        return getAccountInstance().getMessagesStorage();
    }

    protected SendMessagesHelper getSendMessagesHelper() {
        return getAccountInstance().getSendMessagesHelper();
    }

    protected FileLoader getFileLoader() {
        return getAccountInstance().getFileLoader();
    }

    protected SecretChatHelper getSecretChatHelper() {
        return getAccountInstance().getSecretChatHelper();
    }

    protected DownloadController getDownloadController() {
        return getAccountInstance().getDownloadController();
    }

    protected SharedPreferences getNotificationsSettings() {
        return getAccountInstance().getNotificationsSettings();
    }

    public NotificationCenter getNotificationCenter() {
        return getAccountInstance().getNotificationCenter();
    }

    public MediaController getMediaController() {
        return MediaController.getInstance();
    }

    public UserConfig getUserConfig() {
        return getAccountInstance().getUserConfig();
    }

    public WalletController getWalletController() {
        return getAccountInstance().getWalletController();
    }

    public void useButterKnife() {
        if (fragmentView != null)
            unbinder = ButterKnife.bind(this, fragmentView);
    }

    public int getNavigationBarColor() {
        return Theme.getColor(Theme.key_windowBackgroundGray);
    }

    public void setNavigationBarColor(int color) {
        Activity activity = getParentActivity();
        if (activity != null) {
            Window window = activity.getWindow();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && window != null && window.getNavigationBarColor() != color) {
                window.setNavigationBarColor(color);
                final float brightness = AndroidUtilities.computePerceivedBrightness(color);
                AndroidUtilities.setLightNavigationBar(window, brightness >= 0.721f);
            }
        }
    }
}
