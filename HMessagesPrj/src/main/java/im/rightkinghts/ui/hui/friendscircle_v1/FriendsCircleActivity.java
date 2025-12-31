package im.rightkinghts.ui.hui.friendscircle_v1;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcVersionBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.utils.AppPreferenceUtil;
import com.bjz.comm.net.utils.RxHelper;
import com.google.gson.Gson;
import com.tablayout.SlidingTabLayout;

import java.util.ArrayList;
import java.util.HashMap;

import butterknife.BindView;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.BaseVPAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.base.LazyLoadFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fcInterface.FcPageListRefreshListener;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcFollowFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcHomeFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcRecommendFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcFollowedManageActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPublishActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.ImagePreSelectorActivity;
import im.rightkinghts.ui.hviews.NoScrollViewPager;
import io.reactivex.Observable;
import io.reactivex.functions.Consumer;
import im.rightkinghts.javaBean.fc.PublishFcBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * 朋友圈首页
 */
public class FriendsCircleActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {
    @BindView(R.id.containerTab)
    View containerTab;
    @BindView(R.id.tabLayout)
    SlidingTabLayout tabLayout;
    @BindView(R.id.viewpager)
    NoScrollViewPager viewpager;

    private BaseVPAdapter viewPagerAdapter;
    private LruCache<Integer, CommFcListFragment> mFragmentCache;
    private int BTN_MANAGE_FOLLOED_USER = 0;
    private int BTN_PUBLISH = 1;
    private ActionBarMenuItem manageItem;
    private ActionBarMenuItem publishItem;
    private ActionBarMenu menu;
    private int currentSelectedPosition = 0;
    private String TAG = FriendsCircleActivity.class.getSimpleName();
    private Observable<BResponse<FcVersionBean>> observable;
    private FcVersionBean fcVersionBean;

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_friends_ciecle, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        VideoPlayerManager.getInstance().setVolume(0);
        useButterKnife();
        initActionBar();
        initTabLayout();
        initViewPager();
        return fragmentView;
    }

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFriendsCircleUpdate);
        return super.onFragmentCreate();
    }

    @Override
    public void onResume() {
        super.onResume();
        queryFcVersion();
        if (mFragmentCache != null && mFragmentCache.size() > 0) {
            for (int i = 0; i < mFragmentCache.size(); i++) {
                LazyLoadFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null && commFcListFragment.isAdded()) {
                    commFcListFragment.onResumeForBaseFragment();
                }
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mFragmentCache != null && mFragmentCache.size() > 0) {
            for (int i = 0; i < mFragmentCache.size(); i++) {
                LazyLoadFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null && commFcListFragment.isAdded()) {
                    commFcListFragment.onPauseForBaseFragment();
                }
            }
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFriendsCircleUpdate) {
            if (tabLayout == null || mFragmentCache == null) {
                return;
            }
            if (args.length != 0 && args[0] instanceof TLRPC.TL_updateUserMomentStateV1) {
                TLRPC.TL_updateUserMomentStateV1 userMomentStateV1 = (TLRPC.TL_updateUserMomentStateV1) args[0];
                //1 推荐 2朋友 3关注
                if (userMomentStateV1.type == 2 && userMomentStateV1.user_id != 0) {
                    if (mFragmentCache.size() > 1) {
                        CommFcListFragment commFcListFragment = mFragmentCache.get(1);
                        if (commFcListFragment != null) {
                            FcVersionBean fcVersionBean = commFcListFragment.getFcVersionBean();
                            fcVersionBean.setFriendState(true);
                            commFcListFragment.setFcVersionBean(fcVersionBean);
                        }
                    }
                    tabLayout.showDot(1);
                } else {
                    tabLayout.hideMsg(1);
                }
            }
        }
    }


    /**
     * 查询朋友圈相关版本信息
     * 1,接口已请求到页面未切换显示新提示（设置版本信息,是否加载新数据）
     * 2,页面切换后才请求到返回数据，页面先加载本地或网络数据（如果不是当前页显示新提示，如果当前页面刷新数据并隐藏新提示）
     */
    private void queryFcVersion() {
        observable = ApiFactory.getInstance().getApiMomentForum().checkVersion();
        RxHelper.getInstance().sendRequest(TAG, observable, new Consumer<BResponse<FcVersionBean>>() {
            @Override
            public void accept(BResponse<FcVersionBean> response) throws Exception {
                refreshFcVersionData(response.Data);
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {

            }
        });
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFriendsCircleUpdate);
        getConnectionsManager().cancelRequestsForGuid(classGuid);
        if (observable != null) {
            RxHelper.getInstance().unSubscribeTask(TAG);
            observable = null;
        }
        if (viewPagerAdapter != null) {
            viewPagerAdapter.destroy();
            viewPagerAdapter = null;
        }
    }

    private void initActionBar() {
        actionBar = createActionBar(getParentActivity());
        actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == BTN_PUBLISH && (currentSelectedPosition == 0 || currentSelectedPosition == 1)) {
                    startPublishActivity();
                } else if (id == BTN_MANAGE_FOLLOED_USER && currentSelectedPosition == 2) {
                    presentFragment(new FcFollowedManageActivity());
                }
            }
        });
        menu = actionBar.createMenu();
        manageItem = menu.addItemWithWidth(BTN_MANAGE_FOLLOED_USER, R.mipmap.ic_fc_menu_manage_followed_user, AndroidUtilities.dp(40), 0, 14);
        ((ImageView) manageItem.getContentView()).setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.SRC_IN));
        publishItem = menu.addItemWithWidth(BTN_PUBLISH, R.mipmap.ic_fc_publish_blue, AndroidUtilities.dp(40), 0, 14);
        ImageView contentView = (ImageView) publishItem.getContentView();
        contentView.clearColorFilter();
        manageItem.setVisibility(View.GONE);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initTabLayout() {
        ((ViewGroup) fragmentView).removeView(containerTab);
        tabLayout.setMsgViewBackgroundColor(Color.parseColor("#FFFA0B0B"));
        tabLayout.setMsgViewWidth(6);
        if (!Theme.getCurrentTheme().isLight()) {
            tabLayout.setTextSelectColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            tabLayout.setTextUnselectColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6));
        }
        actionBar.addView(containerTab, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM, 68, 0, 68, 0));
        View view = new View(getParentActivity());
        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        actionBar.addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 0.5f, Gravity.BOTTOM));
    }

    private void initViewPager() {
        viewpager.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        viewpager.setEnScroll(true);
        viewpager.setOffscreenPageLimit(3);
        ArrayList<String> titles = new ArrayList<String>();//首页三个页面标题
        titles.add(LocaleController.getString(R.string.fc_page_title_recommend));//推荐
        titles.add(LocaleController.getString(R.string.fc_page_title_friends));//朋友
        titles.add(LocaleController.getString(R.string.fc_page_title_follow));//关注

        viewPagerAdapter = new BaseVPAdapter<String>(getParentActivity().getSupportFragmentManager(), titles) {
            @Override
            public Fragment getIMItem(int position) {
                if (mFragmentCache == null) {
                    mFragmentCache = new LruCache<>(getCount());
                }
                CommFcListFragment newF = mFragmentCache.get(position);
                if (newF == null) {
                    if (position == 0) {
                        newF = new FcRecommendFragment();
                    } else if (position == 1) {
                        newF = new FcHomeFragment();
                    } else if (position == 2) {
                        newF = new FcFollowFragment();
                    }
                    if (newF != null) {
                        newF.setFcPageListRefreshListener(fcPageListRefreshListener);
                    }
                    mFragmentCache.put(position, newF);
                }
                return newF;
            }


        };
        viewpager.setAdapter(viewPagerAdapter);
        viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                currentSelectedPosition = position;
                if (menu != null) {
                    if (position == 2) {
                        manageItem.setVisibility(View.VISIBLE);
                        publishItem.setVisibility(View.GONE);
                    } else {
                        manageItem.setVisibility(View.GONE);
                        publishItem.setVisibility(View.VISIBLE);
                    }
                }
                if (tabLayout != null) {
                    tabLayout.hideMsg(position);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        tabLayout.setViewPager(viewpager);
    }

    @Override
    public boolean canBeginSlide() {
        return viewpager != null && viewpager.getCurrentItem() == 0;
    }

    private FcPageListRefreshListener fcPageListRefreshListener = new FcPageListRefreshListener() {
        @Override
        public void onRefreshed(int pageIndex) {
            if (tabLayout != null && pageIndex < mFragmentCache.size()) {
                tabLayout.hideMsg(pageIndex);
                if (fcVersionBean != null) {
                    if (pageIndex == 0) {
                        fcVersionBean.setRecommendState(false);
                    } else if (pageIndex == 1) {
                        fcVersionBean.setFriendState(false);
                    } else if (pageIndex == 2) {
                        fcVersionBean.setFollowState(false);
                    }
                    if (!fcVersionBean.isFriendState()) {//目前只判断朋友页是否已更新
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.userFriendsCircleUpdate);
                    }
                }
            }
        }

        @Override
        public void startFcPublishActivity() {
            startPublishActivity();
        }
    };

    /**
     * 刷新朋友圈版本信息
     *
     * @param fcVersionBean
     */
    public void refreshFcVersionData(FcVersionBean fcVersionBean) {
        if (tabLayout == null || mFragmentCache == null) {
            return;
        }
        this.fcVersionBean = fcVersionBean;
        if (fcVersionBean != null) {
            for (int i = 0; i < mFragmentCache.size(); i++) {//设置所有页面的版本信息
                CommFcListFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null) {
                    commFcListFragment.setFcVersionBean(fcVersionBean);
                }
            }
//                    if (fcVersionBean.isRecommendState()) {
//                        if (currentSelectedPosition != 0) {//不是当前页显示红点
//                        tabLayout.showDot(0);
//                        } else {//当前页隐藏红点并刷新数据
//                            tabLayout.hideMsg(0);
//                            if (mFragmentCache.size() > 0) {
//                                FcRecommendFragment recommendFragment = (FcRecommendFragment) mFragmentCache.get(0);
//                                if (recommendFragment != null) {
////                                    recommendFragment.getFcPageList();
//                                }
//                            }
//                        }
//                    }
            if (fcVersionBean.isFriendState()) {
//                if (currentSelectedPosition != 1) {
                tabLayout.showDot(1);
//                }
//                        else {
//                            tabLayout.hideMsg(1);
//                            if (mFragmentCache.size() > 1) {
//                                FcHomeFragment homeFragment = (FcHomeFragment) mFragmentCache.get(1);
//                                if (homeFragment != null) {
//                                    homeFragment.setPageNo(0);
//                                    homeFragment.getFcPageList();
//                                }
//                            }
//                        }
            }
//                    if (fcVersionBean.isFollowState()) {
//                        if (currentSelectedPosition != 2) {
//                        tabLayout.showDot(2);
//                        } else {
//                            tabLayout.hideMsg(2);
//                            if (mFragmentCache.size() > 2) {
//                                FcFollowFragment followFragment = (FcFollowFragment) mFragmentCache.get(2);
//                                if (followFragment != null) {
////                                    followFragment.getFcPageList();
//                                }
//                            }
//                        }
//                    }
        } else {
            tabLayout.hideMsg(0);
            tabLayout.hideMsg(1);
            tabLayout.hideMsg(2);
            for (int i = 0; i < mFragmentCache.size(); i++) {
                CommFcListFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null) {
                    commFcListFragment.setFcVersionBean(new FcVersionBean());
                }
            }
        }
    }

    private ImagePreSelectorActivity imageSelectorAlert;

    public void startPublishActivity() {
        String publishJson = AppPreferenceUtil.getString("PublishFcBean", "");
        if (!TextUtils.isEmpty(publishJson)) {
            PublishFcBean publishFcBean = new Gson().fromJson(publishJson, PublishFcBean.class);
            if (publishFcBean != null) {
                presentFragment(new FcPublishActivity(publishFcBean));
                AppPreferenceUtil.putString("PublishFcBean", "");
            } else {
                openAttachMenu();
            }
        } else {
            openAttachMenu();
        }
    }

    private void openAttachMenu() {
        createChatAttachView();
        imageSelectorAlert.setCurrentSelectMediaType(ImagePreSelectorActivity.SELECT_TYPE_NONE);
        imageSelectorAlert.loadGalleryPhotos();
        imageSelectorAlert.setMaxSelectedPhotos(9, true);
        imageSelectorAlert.init();
        imageSelectorAlert.setCancelable(false);
        showDialog(imageSelectorAlert);
    }

    private ArrayList<MediaController.PhotoEntry> photoEntries = new ArrayList<>();

    private void createChatAttachView() {
        if (imageSelectorAlert == null) {
            imageSelectorAlert = new ImagePreSelectorActivity(getParentActivity()) {
                @Override
                public void dismissInternal() {
                    if (imageSelectorAlert.isShowing()) {
                        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);
                        for (int i = 0; i < photoEntries.size(); i++) {
                            if (photoEntries.get(i).isVideo) {
                                super.dismissInternal();
                                return;
                            }
                        }

                    }
                    super.dismissInternal();
                }
            };
            imageSelectorAlert.setDelegate(new ImagePreSelectorActivity.ChatAttachViewDelegate() {
                @Override
                public void didPressedButton(int button, boolean arg, boolean notify, int scheduleDate) {
                    if (button == 8 || button == 7 || button == 4 && !imageSelectorAlert.getSelectedPhotos().isEmpty()) {
                        if (button != 8) {
                            imageSelectorAlert.dismiss();
                        }
                        HashMap<Object, Object> selectedPhotos = imageSelectorAlert.getSelectedPhotos();
                        ArrayList<Object> selectedPhotosOrder = imageSelectorAlert.getSelectedPhotosOrder();
                        int currentSelectMediaType = imageSelectorAlert.getCurrentSelectMediaType();
                        if (!selectedPhotos.isEmpty() && !selectedPhotosOrder.isEmpty()) {
                            presentFragment(new FcPublishActivity(imageSelectorAlert, selectedPhotos, selectedPhotosOrder, currentSelectMediaType));
                        } else {
                            presentFragment(new FcPublishActivity());
                        }
                    } else if (imageSelectorAlert != null) {
                        imageSelectorAlert.dismissWithButtonClick(button);
                        presentFragment(new FcPublishActivity());
                    }
                }

                @Override
                public void didSelectBot(TLRPC.User user) {

                }

                @Override
                public void onCameraOpened() {

                }

                @Override
                public View getRevealView() {
                    return null;
                }

                @Override
                public void needEnterComment() {
                    AndroidUtilities.setAdjustResizeToNothing(getParentActivity(), classGuid);
                }
            });
        }
    }
}
