package im.rightkinghts.ui.fragments;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.util.Objects;

import butterknife.ButterKnife;
import butterknife.Unbinder;
import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocationController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarLayout;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.constants.Constants;

/**
 * Copyright (C), 2019,
 *
 * @last-modifier: S
 * @create-date: 2019/10/3 16:11
 * @last-modified-date: 2021/07/26 17:25
 * @description: : fragments 基类,提供fragments的公共方法，自带有懒加载的方法
 * Warning: 在你使用{@link androidx.fragment.app.FragmentPagerAdapter}或者{@link androidx.fragment.app.FragmentStatePagerAdapter}
 * 时，如果你的构造方法使用的是{@link androidx.fragment.app.FragmentPagerAdapter#FragmentPagerAdapter(FragmentManager, int)}，
 * 第二个参数传入的是{@link androidx.fragment.app.FragmentPagerAdapter#BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT}时，此类自定义的懒加载将失效
 * ({@link #lazyLoadData()} {@link #onVisible()} {@link #onInvisible()})将失效，代替此的直接是{@link #onResume()}和{@link #onPause()}方法
 */
public abstract class BaseFmts extends Fragment implements Constants {

    //当前用户标志， 多用户系统
    protected int currentAccount = UserConfig.selectedAccount;
    //上下文
    protected Context context;
    //传值容器
    protected Bundle arguments;
    //父布局容器
    protected ActionBarLayout parentLayout;
    //显示的容器
    protected View fragmentView;
    //真正显示的标题内容
    protected ActionBar actionBar;
    //是否拥有背景
    protected boolean hasOwnBackground = false;
    //沉浸式状态栏
    protected boolean inPreviewMode;
    //显示的对话框
    protected Dialog visibleDialog;
    //是否暂停
    protected boolean isPaused = true;
    //Fragment的View加载完毕的标记
    private boolean mIsPrepared;
    //Fragment对用户可见的标记
    private boolean mIsVisible;
    //是否是第一次
    private boolean mIsFirst = true;
    //当前类id
    protected int classGuid;
    protected Drawable defaultActionBarBackgroundDrawable;

    private Unbinder unbinder;


    public BaseFmts() {
        this(null);
    }

    public BaseFmts(Bundle args) {
        classGuid = ConnectionsManager.generateClassGuid();
        arguments = args;
        defaultActionBarBackgroundDrawable = new ColorDrawable(Theme.getColor(Theme.key_actionBarDefault));
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mIsPrepared = true;
        parentLayout = getParentLayout();
        afterPrepared();
        checkToLazyLoad();
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (getUserVisibleHint()) {
            mIsVisible = true;
        } else {
            mIsVisible = false;
        }
        checkToLazyLoad();
    }

    public ActionBarLayout getActionBarLayout() {
        return parentLayout;
    }

    public ActionBar getActionBar() {
        return actionBar;
    }

    /**
     * 创建标题栏
     */
    ActionBar createActionBar() {
        actionBar = new ActionBar(context);

        // modified by J 2020/5/6
        // desc: 修改标题栏背景为渐变样式
        actionBar.setBackground(defaultActionBarBackgroundDrawable);

        //actionBar.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSelector), false);
        actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarActionModeDefaultSelector), true);
        // 正常模式下item颜色;
        actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarDefaultIcon), false);
        // actionMode模式下下icon颜色
        actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarActionModeDefaultIcon), true);
        if (inPreviewMode) {
            actionBar.setOccupyStatusBar(false);
        }
        if (parentLayout != null) {
            parentLayout.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        }
        return actionBar;
    }

    /**
     * 判断是否可以懒加载
     */
    private void checkToLazyLoad() {
        if (mIsPrepared) {
            if (mIsVisible) {
                if (mIsFirst) {
                    mIsFirst = false;
                    lazyLoadData();
                } else {
                    onVisible();
                }
            } else {
                onInvisible();
            }
        }
    }

    /**
     * 在onActivityCreated中调用的方法，可以用来进行初始化操作。
     */
    protected void afterPrepared() {
    }

    /**
     * fragment为可见状态
     *
     * @warning: 当使用 {@link androidx.fragment.app.FragmentPagerAdapter}中的{@link androidx.fragment.app.FragmentPagerAdapter#BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT}时
     * 请用{@link #onResume()} 代替此方法
     */
    protected void onVisible() {
    }

    /**
     * fragment被设置为不可见时调用，如果需要判断是否在懒加载完成后再隐藏的，需要调用{@link #isFirstTimeInThisPage()}
     *
     * @warning: 当使用 {@link androidx.fragment.app.FragmentPagerAdapter}中的{@link androidx.fragment.app.FragmentPagerAdapter#BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT}时
     * 请用{@link #onPause()} ()} 代替此方法
     */
    protected void onInvisible() {
    }

    /**
     * 这里获取数据，刷新界面
     *
     * @warning: 当使用 {@link androidx.fragment.app.FragmentPagerAdapter}中的{@link androidx.fragment.app.FragmentPagerAdapter#BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT}时
     * 建议使用{@link #onViewCreated(View, Bundle)} ()} 代替此方法
     */
    protected void lazyLoadData() {
    }

    public void onResumeForBaseFragment() {
        isPaused = false;
    }

    public void onPauseForBaseFragment() {
        isPaused = true;
    }

    /**
     * 是否是第一次进入该页面，懒加载后才算
     */
    public boolean isFirstTimeInThisPage() {
        return mIsFirst;
    }

    public void reSetFirstLoad(boolean mIsFirst) {
        this.mIsFirst = mIsFirst;
    }

    public boolean isFragmentVisible() {
        return mIsVisible;
    }

    public boolean resetActionBar() {
        if (actionBar != null) {
            if (actionBar.isActionModeShowed()) {
                actionBar.hideActionMode();
            }
            if (actionBar.isSearchFieldVisible()) {
                actionBar.closeSearchField();
            }
            return false;
        }
        return true;
    }

    public void hideTitle(View rootView) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", 0, -ActionBar.getCurrentActionBarHeight());
        animator.setDuration(300);
        animator.start();
        actionBar.setVisibility(View.INVISIBLE);
    }

    public void showTitle(View rootView) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", -ActionBar.getCurrentActionBarHeight(), 0);
        animator.start();
        actionBar.setVisibility(View.VISIBLE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mIsPrepared = false;
        mIsVisible = false;
    }

    @Override
    public void onDestroy() {
        if (unbinder != null) {
            try {
                unbinder.unbind();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        getConnectionsManager().cancelRequestsForGuid(classGuid);
        super.onDestroy();
        mIsPrepared = false;
    }

    public Activity getParentActivity() {
        return getActivity();
    }

    public boolean presentFragment(BaseFragment fragment) {
        parentLayout = getParentLayout();
        return parentLayout != null && parentLayout.presentFragment(fragment);
    }

    public boolean presentFragment(BaseFragment fragment, boolean removeLast) {
        return parentLayout != null && parentLayout.presentFragment(fragment, removeLast);
    }

    public boolean presentFragment(BaseFragment fragment, boolean removeLast, boolean forceWithoutAnimation) {
        return parentLayout != null && parentLayout.presentFragment(fragment, removeLast, forceWithoutAnimation, true, false);
    }

    public BaseFragment getCurrentFragment() {
        return getParentLayout().getCurrentFragment();
    }

    private ActionBarLayout getParentLayout() {
        return ((LaunchActivity) Objects.requireNonNull(getActivity())).getActionBarLayout();
    }

    public Dialog showDialog(Dialog dialog) {
        return showDialog(dialog, false, null);
    }

    public Dialog showDialog(Dialog dialog, Dialog.OnDismissListener onDismissListener) {
        return showDialog(dialog, false, onDismissListener);
    }

    public Dialog showDialog(Dialog dialog, boolean allowInTransition, final Dialog.OnDismissListener onDismissListener) {
        //if (dialog == null || parentLayout == null || parentLayout.animationInProgress || parentLayout.startedTracking || !allowInTransition && parentLayout.checkTransitionAnimation()) {
        if (dialog == null || parentLayout == null || !allowInTransition && parentLayout.checkTransitionAnimation()) {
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

    protected void onDialogDismiss(Dialog dialog) {

    }

    public int getClassGuid() {
        return classGuid;
    }

    public Dialog getVisibleDialog() {
        return visibleDialog;
    }

    public AccountInstance getAccountInstance() {
        return AccountInstance.getInstance(currentAccount);
    }

    public UserConfig getUserConfig() {
        return getAccountInstance().getUserConfig();
    }

    public MessagesController getMessagesController() {
        return getAccountInstance().getMessagesController();
    }

    protected ContactsController getContactsController() {
        return getAccountInstance().getContactsController();
    }

    protected MediaDataController getMediaDataController() {
        return getAccountInstance().getMediaDataController();
    }

    public ConnectionsManager getConnectionsManager() {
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


    public boolean onBackPressed() {
        return false;
    }

    protected void useButterKnife() {
        if (fragmentView != null)
            unbinder = ButterKnife.bind(this, fragmentView);
    }

}
