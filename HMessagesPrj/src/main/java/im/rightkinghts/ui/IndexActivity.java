package im.rightkinghts.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bjz.comm.net.utils.HttpUtils;
import com.bjz.comm.net.utils.RxHelper;
import com.bjz.comm.net.utils.TokenLoader;
import com.fm.openinstall.OpenInstall;
import com.fm.openinstall.listener.AppInstallAdapter;
import com.fm.openinstall.model.AppData;
import com.blankj.utilcode.util.LogUtils;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.messenger.voip.VoIPActionsReceiver;
import im.rightkinghts.tgnet.FCTokenRequestCallback;
import im.rightkinghts.tgnet.ParamsUtil;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPC2;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.BaseVPAdapter;
import im.rightkinghts.ui.bottom.BottomBarItem;
import im.rightkinghts.ui.bottom.BottomBarLayout;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.fragments.AccountsAdapter;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.fragments.ContactsFragment;
import im.rightkinghts.ui.fragments.DialogsFragment;
import im.rightkinghts.ui.fragments.DiscoveryFragment;
import im.rightkinghts.ui.fragments.MeFragmentV2;
import im.rightkinghts.ui.fragments.TabWebFragment;
import im.rightkinghts.ui.fragments.TabWebFragment2;
import im.rightkinghts.ui.fragments.onRefreshMainInterface;
import im.rightkinghts.ui.hcells.PopUserCell;
import im.rightkinghts.ui.hui.discoveryweb.DiscoveryJumpToPage;
import im.rightkinghts.ui.hui.login.ChangePersonalInformationActivity;
import im.rightkinghts.ui.hui.login.LoginContronllerActivity;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.NoScrollViewPager;
import im.rightkinghts.ui.hviews.pop.EasyPopup;
import im.rightkinghts.ui.hviews.pop.XGravity;
import im.rightkinghts.ui.hviews.pop.YGravity;
import im.rightkinghts.ui.utils.AppUpdater;
import im.rightkinghts.ui.utils.OpenInstallUitl;
import im.rightkinghts.utils.FingerprintUtil;

import static android.content.Context.NOTIFICATION_SERVICE;

/**
 * Copyright (C), 2019,
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: App主界面
 */
public class IndexActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate, DiscoveryFragment.Delegate, onRefreshMainInterface {

    private NoScrollViewPager mVpContent;
    private BottomBarLayout mBottomBarLayout;

    private BaseVPAdapter adapter = null;
    private int currentUnreadCount;
    private LinearLayout llDialogMenuLayout;
    private TextView tvCanReadText;
    private TextView tvArchiveText;
    private TextView tvDeleteText;

    private Timer syncRemoteContactsTimer = null;
    private TimerTask syncRemoteContactsTask = null;

    private LruCache<Integer, BaseFmts> fragmentsCache;

    private boolean timerInit = false;
    private static final String TAG = IndexActivity.class.getSimpleName();

    private int dialogsType;

    private void startTimer() {
        if (timerInit) {
            return;
        }
        if (syncRemoteContactsTimer == null) {
            syncRemoteContactsTimer = new Timer();
        }
        if (syncRemoteContactsTask == null) {
            syncRemoteContactsTask = new TimerTask() {
                @Override
                public void run() {
                    getMessagesController().getContactsApplyDifferenceV2(true, false);
                }
            };
        }
        syncRemoteContactsTimer.schedule(syncRemoteContactsTask, 5 * 1000, 1000 * 30);
        timerInit = true;
    }

    private void stopTimer() {
        if (syncRemoteContactsTimer != null) {
            syncRemoteContactsTimer.cancel();
            syncRemoteContactsTimer = null;
        }
        if (syncRemoteContactsTask != null) {
            syncRemoteContactsTask.cancel();
            syncRemoteContactsTask = null;
        }
        timerInit = false;
    }

    @Override
    protected void onBecomeFullyVisible() {
        super.onBecomeFullyVisible();
        if (!AppUpdater.hasChecked && getParentActivity() instanceof LaunchActivity) {
            ((LaunchActivity) getParentActivity()).checkAppUpdate(false);
        }
    }

    public IndexActivity() {
    }

    public IndexActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        dialogsType = MessagesController.getMainSettings(currentAccount).getInt("dialogsType", 0);

        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.didSetPasscode);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactApplyUpdateCount);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFriendsCircleUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        getNotificationCenter().addObserver(this, NotificationCenter.appDidLogout);

        HttpUtils.getInstance().clearCache();//当退出登录，切换账户清除header数据，重新保存userID，token会自动获取并保存
        TokenLoader.getInstance().setCallBack(FCTokenRequestCallback.getInstance());

        getConnectionsManager().updateDcSettings();
        setNavigationBarColor(Theme.getColor(Theme.key_bottomBarBackground));
        return true;
    }

    /**
     * 重新刷新ViewPager[目的是切换语言和主题时，属性viewpage的显示]
     */
    public void rebuidView() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        actionBar.setAddToContainer(false);
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_index, null, false);
        mVpContent = fragmentView.findViewById(R.id.vp_content);
        mBottomBarLayout = fragmentView.findViewById(R.id.btm_layout);
        llDialogMenuLayout = fragmentView.findViewById(R.id.llDialogMenuLayout);
        llDialogMenuLayout.setBackgroundColor(Theme.getColor(Theme.key_bottomBarBackground));
        tvCanReadText = fragmentView.findViewById(R.id.tvCanReadText);
        tvDeleteText = fragmentView.findViewById(R.id.tvDeleteText);
        tvArchiveText = fragmentView.findViewById(R.id.tvArchiveText);

        tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        tvCanReadText.setBackground(Theme.getSelectorDrawable(false));
        tvCanReadText.setText(LocaleController.getString(R.string.MarkAllAsRead));

        tvDeleteText.setText(LocaleController.getString("Delete", R.string.Delete));
        tvDeleteText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText));
        tvDeleteText.setBackground(Theme.getSelectorDrawable(false));
        tvArchiveText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvArchiveText.setBackground(Theme.getSelectorDrawable(false));
        tvArchiveText.setVisibility(View.GONE);
        tvCanReadText.setOnClickListener(v -> {
            BaseFmts f = getChildFragment(0);
            if (f instanceof DialogsFragment) {
                ((DialogsFragment) f).perfromSelectedDialogsAction(4);
            }
        });
        tvDeleteText.setOnClickListener(v -> {
            BaseFmts f = getChildFragment(0);
            if (f instanceof DialogsFragment) {
                ((DialogsFragment) f).showDeleteOrClearSheet();
            }
        });

        mBottomBarLayout.setBackgroundColor(Theme.getColor(Theme.key_bottomBarBackground));

        mBottomBarLayout.setOnItemSelectedListener((bottomBarItem, previousPosition, currentPosition) -> {
            if (previousPosition == 0) {
                BaseFmts f = getChildFragment(0);
                if (f instanceof DialogsFragment) {
                    ((DialogsFragment) f).closeSearchView(previousPosition == currentPosition);
                }
            } else if (previousPosition == 1) {
                BaseFmts f = getChildFragment(1);
                if (f instanceof ContactsFragment) {
                    ((ContactsFragment) f).closeSearchView(previousPosition == currentPosition);
                }
            }
        });

        SharedPreferences sharedPreferences = MessagesController.getMainSettings(currentAccount);
        int value = sharedPreferences.getInt("contacts_apply_count", 0);
        if (mBottomBarLayout != null) {
            mBottomBarLayout.setUnread(1, value);
        }

        if (Theme.getCurrentTheme().name.toLowerCase().contains("dark")) {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), false);
        } else {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), true);
        }
        initFragments();
        getDiscoveryData();
        doChannelBind();

        return fragmentView;
    }

    /**
     * 执行渠道绑定操作
     */
    private void doChannelBind() {

        /**
         * 本地缓存是否绑定过
         * needChannelBind 是否需要执行绑定操作 登录操作是要清空该标志
         */
        SharedPreferences sharedPreferences = MessagesController.getMainSettings(currentAccount);
        boolean needChannelBind = sharedPreferences.getBoolean("need_channel_bind", true);
        if (!needChannelBind) {
            return;
        }

        // 根据OP 启用对应参数
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstall.getInstall(new AppInstallAdapter() {
                @Override
                public void onInstall(@Nullable AppData appData) {
                    if (appData == null) {
                        return;
                    }
                    //  获取渠道编号参数
                    String channelCode = appData.getChannel();
                    // 获取自定义参数
                    String bindData = appData.getData();
                    FileLog.e("OpenInstall channel:" + channelCode + ", bindData:" + bindData);
                    LogUtils.e("OpenInstall channel:" + channelCode + ", bindData:" + bindData);
                    bind(channelCode, bindData);
                }
            });

        } else {
            bind(null, null);
        }
    }

    /**
     * 绑定操作
     *
     * @param channel 渠道名
     * @param custom  自定义参数为json字符串
     */
    private void bind(String channel, String custom) {
        if (TextUtils.isEmpty(channel)) {
            return;
        }
        TLRPCLogin.TL_auth_signUpBind req = new TLRPCLogin.TL_auth_signUpBind();
        req.company = BuildVars.COMPANY_TAG;
        req.device = FingerprintUtil.getDeviceId(getParentActivity());
        req.userId = getUserConfig().clientUserId;
        TLRPC.TL_dataJSON dataJSON = new TLRPC.TL_dataJSON();
        dataJSON.data = ParamsUtil.toJson(new String[]{"op_channel", "op_data"}, channel, custom);
        req.extend = dataJSON;
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                FileLog.e("bind channel failed, error:" + error.text);
                return;
            }
            if (response instanceof TLRPC.TL_boolTrue) {
                FileLog.d("bind channel success");
                /**
                 * 设置本地缓存标记，避免每次启动就上传一次
                 */
                SharedPreferences sharedPreferences = MessagesController.getMainSettings(currentAccount);
                sharedPreferences.edit().putBoolean("need_channel_bind", false).commit();
            } else {
                FileLog.d("bind channel failed");
            }
        });
    }

    private void initFragments() {
        if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
            mVpContent.setOffscreenPageLimit(5);
            fragmentsCache = new LruCache<>(6);
        } else {
            mVpContent.setOffscreenPageLimit(4);
            fragmentsCache = new LruCache<>(5);
        }
        adapter = new BaseVPAdapter(getParentActivity().getSupportFragmentManager()) {
            @Override
            public void notifyDataSetChanged() {
                if (fragmentsCache != null) {
                    fragmentsCache.evictAll();
                }
                super.notifyDataSetChanged();
            }

            @Override
            public Fragment getIMItem(int position) {
                BaseFmts fragment = fragmentsCache.get(position);
                if (fragment == null) {
                    if (position == 0) {
                        fragment = new DialogsFragment(IndexActivity.this);
                        ((DialogsFragment) fragment).setDilogsType(dialogsType);
                        ((DialogsFragment) fragment).setDelegate(new DialogsFragment.FmtConsumDelegate() {
                            @Override
                            public void changeUnreadCount(int count) {
                                if (mBottomBarLayout != null) {
                                    mBottomBarLayout.setUnread(0, count);
                                }
                            }

                            @Override
                            public void onEditModelChange(boolean isEdit, boolean hasCanReadCount) {
                                if (llDialogMenuLayout != null && mBottomBarLayout != null) {
                                    if (isEdit) {
                                        tvCanReadText.setText(LocaleController.getString(R.string.MarkAllAsRead));
                                        //整个对话列表中  有  可以标记为”已读“的项
                                        if (hasCanReadCount) {
                                            tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                                            tvCanReadText.setEnabled(true);
                                        }
                                        //整个对话列表中  没有  可以标记为”已读“的项
                                        else {
                                            tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                                            tvCanReadText.setEnabled(false);
                                        }
                                    }
                                    mBottomBarLayout.clearAnimation();
                                    llDialogMenuLayout.clearAnimation();
                                    int pivotY = mBottomBarLayout.getMeasuredHeight() / 2;
                                    mBottomBarLayout.setPivotY(pivotY);
                                    llDialogMenuLayout.setPivotY(pivotY);
                                    AnimatorListenerAdapter listener = new AnimatorListenerAdapter() {
                                        @Override
                                        public void onAnimationStart(Animator animation) {
                                            if (isEdit) {
                                                llDialogMenuLayout.setVisibility(View.VISIBLE);
                                            } else {
                                                mBottomBarLayout.setVisibility(View.VISIBLE);
                                            }
                                        }

                                        @Override
                                        public void onAnimationEnd(Animator animation) {
                                            if (!isEdit) {
                                                mBottomBarLayout.setVisibility(View.VISIBLE);
                                                llDialogMenuLayout.setVisibility(View.GONE);
                                            } else {
                                                llDialogMenuLayout.setVisibility(View.VISIBLE);
                                                mBottomBarLayout.setVisibility(View.GONE);
                                            }
                                        }
                                    };
                                    AnimatorSet animatorSet = new AnimatorSet();
                                    ArrayList<Animator> animators = new ArrayList<>();
                                    Animator animator1 = ObjectAnimator.ofFloat(mBottomBarLayout, View.SCALE_Y, isEdit ? 1.0f : 0.1f, isEdit ? 0.1f : 1.0f);
                                    animator1.addListener(listener);
                                    animators.add(animator1);
                                    Animator animator2 = ObjectAnimator.ofFloat(llDialogMenuLayout, View.SCALE_Y, isEdit ? 0.1f : 1.0f, isEdit ? 1.0f : 0.1f);
                                    animator2.addListener(listener);
                                    animators.add(animator2);
                                    animatorSet.playTogether(animators);
                                    animatorSet.setDuration(250);
                                    animatorSet.start();
                                }
                            }

                            @Override
                            public void onUpdateState(boolean hasCanReadCount, int selectDialogsCount, int canReadCount) {
                                //勾选  了且  有  可以标记为“已读”的项
                                if (selectDialogsCount > 0 && canReadCount > 0) {
                                    tvCanReadText.setEnabled(true);
                                    tvCanReadText.setText(LocaleController.getString(R.string.MarkAsRead));
                                    tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                                } else if (selectDialogsCount > 0 && canReadCount <= 0) {
                                    tvCanReadText.setEnabled(true);
                                    tvCanReadText.setText(LocaleController.getString(R.string.MarkAsRead));
                                    tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                                }
                                //没有勾选  且整个对话列表中  有  可以标记为”已读“的项
                                else if (hasCanReadCount) {
                                    tvCanReadText.setEnabled(true);
                                    tvCanReadText.setText(LocaleController.getString(R.string.MarkAllAsRead));
                                    tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                                }
                                //没有勾选  且整个对话列表中  没有  可以标记为“已读”的项
                                else {
                                    tvCanReadText.setEnabled(false);
                                    tvCanReadText.setText(LocaleController.getString(R.string.MarkAllAsRead));
                                    tvCanReadText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                                }
                                if (selectDialogsCount > 0) {
                                    tvDeleteText.setEnabled(true);
                                    tvDeleteText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText3));
                                } else {
                                    tvDeleteText.setEnabled(false);
                                    tvDeleteText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                                }
                            }
                        });
                    }
                    //
                    if (position == 1) {
                        fragment = new ContactsFragment();
                    }

                    if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                        if (position == 2) {
                            if (needShowDisTab) {
                                fragment = new TabWebFragment();
                                ((TabWebFragment) fragment).setDelegate(IndexActivity.this);
                            } else {
                                fragment = new DiscoveryFragment(IndexActivity.this);
                                ((DiscoveryFragment) fragment).setDelegate(IndexActivity.this);
                            }
                        } else if (position == 3) {
                            if (needShowDisTab) {
                                fragment = new TabWebFragment2();
                                ((TabWebFragment2) fragment).setDelegate(IndexActivity.this);
                            } else {
                                fragment = new MeFragmentV2();
                            }
                        } else if (position == 4) {
                            if (needShowDisTab) {
                                fragment = new DiscoveryFragment(IndexActivity.this);
                                ((DiscoveryFragment) fragment).setDelegate(IndexActivity.this);
                            } else {
                                fragment = new MeFragmentV2();
                            }
                        } else if (needShowDisTab && position == 5) {
                            fragment = new MeFragmentV2();
                        }
                    } else {
                        if (position == 2) {
                            if (needShowDisTab) {
                                fragment = new TabWebFragment();
                                ((TabWebFragment) fragment).setDelegate(IndexActivity.this);
                            } else {
                                fragment = new DiscoveryFragment(IndexActivity.this);
                                ((DiscoveryFragment) fragment).setDelegate(IndexActivity.this);
                            }
                        } else if (position == 3) {
                            if (needShowDisTab) {
                                fragment = new DiscoveryFragment(IndexActivity.this);
                                ((DiscoveryFragment) fragment).setDelegate(IndexActivity.this);
                            } else {
                                fragment = new MeFragmentV2();
                            }
                        } else if (needShowDisTab && position == 4) {
                            fragment = new MeFragmentV2();
                        }
                    }


                    fragmentsCache.put(position, fragment);
                }
                return fragment;
            }

            @Override
            public int getCount() {
                if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                    return needShowDisTab ? 6 : 4;
                } else {
                    return needShowDisTab ? 5 : 4;
                }
            }
        };
        mVpContent.setAdapter(adapter);
        mBottomBarLayout.setViewPager(mVpContent);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("bond", "onResume");
        getFcUnRead();
        //关闭定时器 未读消息和定时刷新冲突 ，服务器主动下发更新UI
//        startTimer();
        if (!BuildVars.DEBUG_VERSION) {
            getFcUrlFromServer();
        }
//        checkHadCompletedUserInfo(null);
        callBackFragmentsLifeCycle(true);
        if (BuildVars.ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX) {
            if (getDiscoveryPageData() != null && !getDiscoveryPageData().getS().isEmpty()) {
                TLRPC2.TL_DiscoveryPageSetting_SM s = getDiscoveryPageData().getS().get(0);
                DiscoveryJumpToPage.toPage(s.getTitle(), s.getUrl());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.folderWebView);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        stopTimer();
        callBackFragmentsLifeCycle(false);
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void updateBottomItem() {
        if (mBottomBarLayout == null) return;
        if (needShowDisTab) {
            if (mBottomBarLayout.getChildCount() == 4) {
                BottomBarItem.Builder builder = new BottomBarItem.Builder(getParentActivity());
                builder.normalIcon(ContextCompat.getDrawable(getParentActivity(), R.drawable.ic_btm_web_normal));
                mBottomBarLayout.addItem(builder.create(discoveryData.getS().get(0).getLogo(), R.drawable.ic_btm_web_normal, R.drawable.ic_btm_web_normal, discoveryData.getS().get(0).getTitle()), 2);

                if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                    BottomBarItem.Builder builder2 = new BottomBarItem.Builder(getParentActivity());
                    builder2.normalIcon(ContextCompat.getDrawable(getParentActivity(), R.drawable.ic_btm_web_normal));
                    mBottomBarLayout.addItem(builder2.create(discoveryData.getS().get(1).getLogo(), R.drawable.ic_btm_web_normal, R.drawable.ic_btm_web_normal, discoveryData.getS().get(1).getTitle()), 3);
                }
            }
        } else {
            if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                if (mBottomBarLayout.getChildCount() == 6) {
                    mBottomBarLayout.removeItem(2);
                    mBottomBarLayout.removeItem(3);
                }
            } else {
                if (mBottomBarLayout.getChildCount() == 5) {
                    mBottomBarLayout.removeItem(2);
                }
            }

        }
    }

    private void showIncomingNotification(String title, String name, String subText, TLRPC.User user, boolean onlyone) {
        Intent intent = new Intent(getParentActivity(), LaunchActivity.class);
        intent.setAction("im.rightkinghts.contacts.add");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        Notification.Builder builder = new Notification.Builder(getParentActivity()).setContentTitle(title).setContentText(name).setSubText(subText).setAutoCancel(true).setWhen(System.currentTimeMillis()).setSmallIcon(R.mipmap.ic_launcher).setContentIntent(PendingIntent.getActivity(getParentActivity(), 0, intent, 0));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            builder.setShowWhen(true);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getParentActivity().getSystemService(NOTIFICATION_SERVICE);
            NotificationChannel oldChannel = nm.getNotificationChannel("10111213");
            boolean needCreate = true;
            if (oldChannel != null) {
                needCreate = false;
            }

            if (needCreate) {
                NotificationChannel chan = new NotificationChannel("10111213", "好友请求", NotificationManager.IMPORTANCE_DEFAULT);
                chan.enableVibration(false);
                chan.enableLights(false);
                nm.createNotificationChannel(chan);
            }
            builder.setChannelId("10111213");
        }

        if (!onlyone) {
            Intent endIntent = new Intent(getParentActivity(), VoIPActionsReceiver.class);
            endIntent.setAction(getParentActivity().getPackageName() + ".CANCEL_CONTACT_APPLY");
            endIntent.putExtra("call_id", 111);

            CharSequence endTitle = LocaleController.getString("Cancel", R.string.Cancel);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                endTitle = new SpannableString(endTitle);
                ((SpannableString) endTitle).setSpan(new ForegroundColorSpan(0xFFF44336), 0, endTitle.length(), 0);
            }
            PendingIntent endPendingIntent = PendingIntent.getBroadcast(getParentActivity(), 0, endIntent, PendingIntent.FLAG_CANCEL_CURRENT);
            builder.addAction(R.drawable.ic_call_end_white_24dp, endTitle, endPendingIntent);

            Intent answerIntent = new Intent(getParentActivity(), VoIPActionsReceiver.class);
            answerIntent.setAction(getParentActivity().getPackageName() + ".AGREE_CONTACT_APPLY");
            answerIntent.putExtra("call_id", 111);
            CharSequence answerTitle = LocaleController.getString("Agree", R.string.Agree);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                answerTitle = new SpannableString(answerTitle);
                ((SpannableString) answerTitle).setSpan(new ForegroundColorSpan(0xFF00AA00), 0, answerTitle.length(), 0);
            }

            PendingIntent answerPendingIntent = PendingIntent.getBroadcast(getParentActivity(), 0, answerIntent, PendingIntent.FLAG_CANCEL_CURRENT);
            builder.addAction(R.drawable.ic_call, answerTitle, answerPendingIntent);
            builder.setPriority(Notification.PRIORITY_MAX);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                builder.setColor(0xff2ca5e0);
                builder.setVibrate(new long[0]);
                builder.setCategory(Notification.CATEGORY_CALL);
                builder.setFullScreenIntent(PendingIntent.getActivity(getParentActivity(), 0, intent, 0), true);
                builder.addPerson("tel:" + user.phone);
            }
        }

        getNotificationsController().getNotificationManager().notify(10111213, builder.build());
    }

    public void updateTite(String titleOverlayText, int titleOverlayTextId, Runnable action) {
        if (fragmentsCache != null) {
            for (int i = 0; i < fragmentsCache.size(); i++) {
                BaseFmts f = fragmentsCache.get(i);
                if (f != null && f.getActionBar() != null && f.isAdded()) {
                    f.getActionBar().setTitleOverlayText2(titleOverlayText, titleOverlayTextId, action);
                }
            }
        }
    }

    /**
     * 获取朋友圈是否有未读消息
     */
    private void getFcUnRead() {
//        Observable<BResponse<FcVersionBean>> observable = ApiFactory.getInstance().getApiMomentForum().checkVersion();
//        RxHelper.getInstance().sendRequest(TAG, observable, data -> {
//            if (data != null && data.isState()) {
//                FcVersionBean versionBean = data.Data;
//                if (versionBean != null && versionBean.isFriendState()) {//目前只判断朋友页是否更新
//                    KLog.d(TAG, "versionBean == " + versionBean.toString());
//                    mBottomBarLayout.showNotify(3);
//                    discoveryFragment.setFcNewMsgView(versionBean.getFriendUID(), true);
//                } else {
//                    mBottomBarLayout.hideNotify(3);
//                    discoveryFragment.setFcNewMsgView(0, false);
//                }
//            }
//        }, throwable -> KLog.d(TAG, throwable.getMessage()));
    }

    /**
     * 获取朋友圈接口主域名
     */
    private void getFcUrlFromServer() {
//        TLRPCFriendsHub.TL_GetOtherConfig req = new TLRPCFriendsHub.TL_GetOtherConfig();
//        getConnectionsManager().sendRequest(req, (response, error) -> {
//            if (error != null) {
//                FileLog.e("get friend hub base url failed" + error.text);
//            } else {
//                TLRPCFriendsHub.TL_OtherConfig result = (TLRPCFriendsHub.TL_OtherConfig) response;
//                ArrayList<String> addrs = result.addrs;
//                try {
//                    if (addrs != null && addrs.size() >= 1) {
//                        if (!TextUtils.isEmpty(addrs.get(0))) {
//                            String oldUrl = HttpUtils.getInstance().getFcBaseUrl();
//                            String newUrl;
//                            if (addrs.get(0).endsWith("/")) {
//                                newUrl = addrs.get(0);
//                            } else {
//                                newUrl = addrs.get(0) + "/";
//                            }
//                            if (!TextUtils.isEmpty(newUrl) && !TextUtils.equals(oldUrl, newUrl)) {//当url不同时重新获取版本信息
//                                HttpUtils.getInstance().setFcRemoteUrl(newUrl);
//                                if (UserConfig.getInstance(currentAccount).isClientActivated()) {
//                                    getFcUnRead();
//                                }
//                            }
//                        }
//                        KLog.d("getFcUrlFromServer", HttpUtils.getInstance().getFcBaseUrl());
//                    }
//                    if (result.data != null && !TextUtils.isEmpty(result.data.data)) {
//                        JSONObject jsonObject = new JSONObject(result.data.data);
//                        int payTurn = jsonObject.getInt("PayTurn");
//                        if ((payTurn == 1) != BuildVars.WALLET_ENABLE) {
//                            BuildVars.WALLET_ENABLE = payTurn == 1;
//                        }
//                        if (!jsonObject.isNull("SmallRoutineCfg")) {
//                            JSONObject smallRoutineCfg = jsonObject.getJSONObject("SmallRoutineCfg");
//                            if (!smallRoutineCfg.isNull("addr")) {
//                                String newMPAddr = smallRoutineCfg.optString("addr");
//                                if (!newMPAddr.endsWith("/")) {
//                                    newMPAddr = newMPAddr + "/";
//                                }
//                                if (!TextUtils.isEmpty(newMPAddr)) {
//                                    String oldMPBaseUrl = HttpUtils.getInstance().getMPBaseUrl();
//                                    if (!TextUtils.isEmpty(newMPAddr) && !TextUtils.equals(newMPAddr, oldMPBaseUrl)) {
//                                        HttpUtils.getInstance().setMPRemoteUrl(newMPAddr);
//                                        KLog.d("getMPUrlFromServer", newMPAddr);
//                                    }
//                                }
//                            }
//                        }
//                        if (!jsonObject.isNull("SmallGameCfg")) {
//                            JSONObject smallRoutineCfg = jsonObject.getJSONObject("SmallGameCfg");
//                            if (!smallRoutineCfg.isNull("addr")) {
//                                String newGameAddr = smallRoutineCfg.optString("addr");
//                                if (!newGameAddr.endsWith("/")) {
//                                    newGameAddr = newGameAddr + "/";
//                                }
//                                if (!TextUtils.isEmpty(newGameAddr)) {
//                                    String oldGameBaseUrl = HttpUtils.getInstance().getGameBaseUrl();
//                                    if (!TextUtils.isEmpty(newGameAddr) && !TextUtils.equals(newGameAddr, oldGameBaseUrl)) {
//                                        HttpUtils.getInstance().setGameRemoteUrl(newGameAddr);
//                                    }
//                                    KLog.d("getGameUrlFromServer", newGameAddr);
//                                }
//                            }
//                        }
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        });
    }

    /**
     * 回调各个fragment的生命周期
     */
    private void callBackFragmentsLifeCycle(boolean isResume) {
        if (fragmentsCache != null) {
            for (int i = 0; i < fragmentsCache.size(); i++) {
                BaseFmts f = fragmentsCache.get(i);
                if (f != null && f.isAdded()) {
                    if (isResume) {
                        f.onResumeForBaseFragment();
                    } else {
                        f.onPauseForBaseFragment();
                    }
                }
            }
        }
    }

    private BaseFmts getChildFragment(int position) {
        if (adapter != null) {
            Fragment f = adapter.getItem(position);
            if (f instanceof BaseFmts) {
                return (BaseFmts) f;
            }
        }
        return null;
    }

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
//        if (isOpen && mIsFirst) {
////            mIsFirst = false;
////            getFullUser();
////        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFriendsCircleUpdate) {
//            if (mBottomBarLayout != null && args.length != 0 && args[0] instanceof TLRPC.TL_updateUserMomentStateV1) {
//                TLRPC.TL_updateUserMomentStateV1 userMomentStateV1 = (TLRPC.TL_updateUserMomentStateV1) args[0];
//                //1 推荐 2朋友 3关注
//                if (userMomentStateV1.type == 2 && userMomentStateV1.user_id != 0) {
//                    mBottomBarLayout.showNotify(3);
//                    discoveryFragment.setFcNewMsgView(userMomentStateV1.user_id, true);
//                } else {
//                    mBottomBarLayout.hideNotify(3);
//                    discoveryFragment.setFcNewMsgView(0, false);
//                }
//            } else {
//                mBottomBarLayout.hideNotify(3);
//                discoveryFragment.setFcNewMsgView(0, false);
//            }
        } else if (id == NotificationCenter.contactApplyUpdateCount) {
            if (mBottomBarLayout != null) {
                int count = (int) args[0];
                mBottomBarLayout.setUnread(1, count);
                if (count == 0) {
                    NotificationManager nm = (NotificationManager) getParentActivity().getSystemService(NOTIFICATION_SERVICE);
                    nm.cancel(10111213);
                } else {
                    TLRPC.User currentUser = getUserConfig().getCurrentUser();
                    showIncomingNotification(UserObject.getName(currentUser), LocaleController.getString("NewContactApply", R.string.NewContactApply), null, getUserConfig().getCurrentUser(), true);
                }
            }
        }
        //获取到用户的完整信息
        else if (id == NotificationCenter.userFullInfoDidLoad) {
            if (getUserConfig().isClientActivated()) {
                int userId = (int) args[0];
                if (userId == getUserConfig().getClientUserId() && args[1] instanceof TLRPCContacts.CL_userFull_v1) {
                    mIsGettingFullUserInfo = false;
//                    checkHadCompletedUserInfo((TLRPC.UserFull) args[1]);
                }
            }
        }
    }


    /**
     * 检测用户的个人信息是否已经完善相关
     */
    private boolean mIsGettingFullUserInfo, mUserInfoIsCompleted;

    private void checkHadCompletedUserInfo(TLRPC.UserFull full) {
        if (!getUserConfig().isClientActivated()) return;
        if (mIsGettingFullUserInfo || mUserInfoIsCompleted) return;
        if (getParentLayout() != null && getParentLayout().fragmentsStack != null) {
            for (BaseFragment f : getParentLayout().fragmentsStack) {
                if (ChangePersonalInformationActivity.class.getName().equals(f.getClass().getName())) {
                    return;
                }
            }
        }
        mIsGettingFullUserInfo = true;
        if (full == null) {
            full = MessagesController.getInstance(currentAccount).getUserFull(getUserConfig().getClientUserId());
        }
        if (full instanceof TLRPCContacts.CL_userFull_v1) {
            TLRPCContacts.CL_userFull_v1 userInfo = (TLRPCContacts.CL_userFull_v1) full;
            if (userInfo.getExtendBean() != null) {
                if (userInfo.getExtendBean().needCompletedUserInfor()) {
                    AndroidUtilities.runOnUIThread(() -> {
                        presentFragment(new ChangePersonalInformationActivity(currentAccount));
                        mIsGettingFullUserInfo = false;
                    }, 1000);
                    mIsGettingFullUserInfo = false;
                } else {
                    mIsGettingFullUserInfo = false;
                    mUserInfoIsCompleted = true;
                }
            }
        }
        //为空
        else if (full == null) {
            MessagesController.getInstance(currentAccount).loadFullUser(getUserConfig().getClientUserId(), classGuid, true);
        }
    }


    /**
     * 发现页数据相关
     */
    private int reqDisToken;
    private boolean needShowDisTab;
    private TLRPC2.TL_DiscoveryPageSetting discoveryData;

    private void getDiscoveryData() {
        Log.d("bond", "getDiscoveryData");
        if (mBottomBarLayout.getChildCount() == 4 && discoveryData != null && !discoveryData.getS().isEmpty()){
            if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_BOTTOM && !BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                needShowDisTab = discoveryData.getS().size() > 0;
            }
            if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_BOTTOM && BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                needShowDisTab = discoveryData.getS().size() > 1;
            }
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            updateBottomItem();
        }
//
//        if (reqDisToken != 0 || discoveryData != null){
//            return;
//        }
        TLRPC2.TL_GetDiscoveryPageSetting req = new TLRPC2.TL_GetDiscoveryPageSetting();
        req.tag = BuildVars.COMPANY_TAG;
        FileLog.d(TAG, "start getData");
        getConnectionsManager().bindRequestToGuid(reqDisToken = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLRPC2.TL_DiscoveryPageSetting) {
                Log.d("bond", "getDiscoveryData 成功");
                discoveryData = (TLRPC2.TL_DiscoveryPageSetting) response;
//                Log.d("bond", ((TLRPC2.TL_DiscoveryPageSetting) response).getS().get(0).getUrl());
                if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_BOTTOM && !BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                    needShowDisTab = discoveryData.getS().size() > 0;
                }
                if (BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_BOTTOM && BuildVars.ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM) {
                    needShowDisTab = discoveryData.getS().size() > 1;
                }
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                if (BuildVars.ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX) {
                    TLRPC2.TL_DiscoveryPageSetting_SM s = getDiscoveryPageData().getS().get(0);
                    DiscoveryJumpToPage.toPage(s.getTitle(), s.getUrl());
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.folderWebView);
                }
                updateBottomItem();
                FileLog.d(TAG, "getData success.");
            } else if (error != null) {
                WalletErrorUtil.parseErrorToast(error.text);
                FileLog.e(TAG, "getData error:" + error.text);
            }
            reqDisToken = 0;
        })), classGuid);
    }

    @Override
    public TLRPC2.TL_DiscoveryPageSetting getDiscoveryPageData() {
        return discoveryData;
    }


    @Override
    protected void clearViews() {
        super.clearViews();
        mVpContent = null;
        mBottomBarLayout = null;
        if (fragmentsCache != null) {
            fragmentsCache.evictAll();
        }
    }

    @Override
    public boolean onBackPressed() {
        int currentItem = mBottomBarLayout.getCurrentItem();
        if (fragmentsCache != null) {
            BaseFmts baseFmts = fragmentsCache.get(currentItem);
            if (baseFmts == null || baseFmts.onBackPressed()) {
                return false;
            }
        }
        return super.onBackPressed();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.didSetPasscode);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplyUpdateCount);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.appDidLogout);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFriendsCircleUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);

        if (fragmentsCache != null) {
            fragmentsCache.evictAll();
            fragmentsCache = null;
        }
        if (adapter != null) {
            adapter.destroy();
            adapter = null;
        }
        mVpContent = null;
        mBottomBarLayout = null;
        discoveryData = null;
        Log.d("bond","onFragmentDestroy");
        RxHelper.getInstance().unSubscribeTask(TAG);
    }

    @Override
    public void onRefreshMain() {
        getDiscoveryData();
    }
}
