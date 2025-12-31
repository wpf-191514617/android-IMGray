package im.rightkinghts.ui.hui.friendscircle_v1;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcVersionBean;
import com.bjz.comm.net.utils.AppPreferenceUtil;
import com.bjz.comm.net.utils.RxHelper;
import com.google.gson.Gson;
import com.tablayout.SlidingTabLayout;

import java.util.ArrayList;
import java.util.HashMap;

import butterknife.BindView;
import im.rightkinghts.javaBean.fc.PublishFcBean;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.BaseVPAdapter;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.base.LazyLoadFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fcInterface.FcPageListRefreshListener;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcFollowFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcHomeFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.fragments.FcRecommendFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPublishActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.ImagePreSelectorActivity;
import im.rightkinghts.ui.hviews.NoScrollViewPager;
import io.reactivex.Observable;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;

/**
 * 朋友圈首页
 */
public class FriendsCircleFragment extends BaseFmts {
    @BindView(R.id.tabLayout)
    SlidingTabLayout tabLayout;
    @BindView(R.id.viewpager)
    NoScrollViewPager viewpager;
    public static int vipLevel = -1;

    private BaseVPAdapter viewPagerAdapter;
    private LruCache<Integer, CommFcListFragment> mFragmentCache;
    private int currentSelectedPosition = 0;
    private String TAG = FriendsCircleFragment.class.getSimpleName();
    private Observable<BResponse<FcVersionBean>> observable;
    private FcVersionBean fcVersionBean;

    public FriendsCircleFragment(OnPageSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.fragment_friends_ciecle, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initTabLayout();
        initViewPager();
        loadUserInfo();
        return fragmentView;
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        if (mFragmentCache != null && mFragmentCache.size() > 0) {
            for (int i = 0; i < mFragmentCache.size(); i++) {
                LazyLoadFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null && commFcListFragment.isAdded()) {
                    commFcListFragment.checkLoadData();
                }
            }
        }
    }

    @Override
    public void onResumeForBaseFragment() {
        super.onResumeForBaseFragment();
        loadUserInfo();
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
    public void onPauseForBaseFragment() {
        super.onPauseForBaseFragment();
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
    public void onVisible() {
        super.onVisible();
        loadUserInfo();
        if (mFragmentCache != null && mFragmentCache.size() > 0) {
            for (int i = 0; i < mFragmentCache.size(); i++) {
                LazyLoadFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null && commFcListFragment.isAdded() && commFcListFragment.isDataLoaded()) {
                    commFcListFragment.onVisible();
                }
            }
        }
    }

    @Override
    public void onInvisible() {
        super.onInvisible();
        if (mFragmentCache != null && mFragmentCache.size() > 0) {
            for (int i = 0; i < mFragmentCache.size(); i++) {
                LazyLoadFragment commFcListFragment = mFragmentCache.get(i);
                if (commFcListFragment != null && commFcListFragment.isAdded()) {
                    commFcListFragment.onInvisible();
                }
            }
        }
    }

    /**
     * 获取VIPLevel
     */
    private void loadUserInfo() {
//        if (vipLevel == -1 && getUserConfig().isClientActivated()) {
//            TLRPC.UserFull userFull = MessagesController.getInstance(currentAccount).getUserFull(getUserConfig().getClientUserId());
//            if (userFull instanceof TLRPCContacts.CL_userFull_v1) {
//                if (((TLRPCContacts.CL_userFull_v1) userFull).getExtendBean() != null) {
//                    String ln = ((TLRPCContacts.CL_userFull_v1) userFull).getExtendBean().gameLevelName;
//                    if (!TextUtils.isEmpty(ln)) {
//                        vipLevel = Integer.parseInt(ln.replace("VIP", ""));
//                        FileLog.d("vipLevel == " + vipLevel);
//                    }
//                }
//            }
//            //再次判断是否重新请求一次
//            if (vipLevel == -1) {
//                TLRPCGame.TL_GameUniversalBusiness req = new TLRPCGame.TL_GameUniversalBusiness();
//                req.setParams(2001, null);
//                getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
//                    if (error == null && response instanceof TLRPCGame.TL_GameUniversalBusinessData) {
//                        String data = ((TLRPCGame.TL_GameUniversalBusinessData) response).data.data;
//                        if (!TextUtils.isEmpty(data)) {
//                            TLApiGameModel<VipCenterBean> model = TLJsonResolve.parseGame(data, VipCenterBean.class);
//                            if (model.isSuccess()) {
//                                try {
//                                    JSONObject jAll = new JSONObject(data);
//                                    JSONObject jData = jAll.getJSONObject("data");
//                                    JSONObject jPayload = jData.getJSONObject("payload");
//                                    JSONObject jMemberLevel = jPayload.getJSONObject("memberLevel");
//                                    if (jMemberLevel.has("vipLevelName")) {
//                                        String vipLevelName = jMemberLevel.optString("vipLevelName");
//                                        if (!TextUtils.isEmpty(vipLevelName) && vipLevelName.contains("VIP")) {
//                                            vipLevel = Integer.parseInt(vipLevelName.replace("VIP", ""));
//                                            FileLog.d("vipLevel == " + vipLevel);
//                                        }
//                                    }
//                                } catch (JSONException e) {
//                                    e.printStackTrace();
//                                }
//                            }
//                        }
//                    }
//                }), classGuid);
//            }
//        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        getConnectionsManager().cancelRequestsForGuid(classGuid);
        vipLevel = -1;
        if (observable != null) {
            RxHelper.getInstance().unSubscribeTask(TAG);
            observable = null;
        }
        if (viewPagerAdapter != null) {
            viewPagerAdapter.destroy();
            viewPagerAdapter = null;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initTabLayout() {
        tabLayout.setMsgViewBackgroundColor(Color.parseColor("#FFFA0B0B"));
        tabLayout.setMsgViewWidth(6);

    }

    private void initViewPager() {
        viewpager.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        viewpager.setEnScroll(true);
        viewpager.setOffscreenPageLimit(3);
        ArrayList<String> titles = new ArrayList<String>();//首页三个页面标题
        titles.add(LocaleController.getString(R.string.fc_page_title_recommend));//推荐
        titles.add(LocaleController.getString(R.string.fc_page_title_friends));//朋友
        titles.add(LocaleController.getString(R.string.fc_page_title_follow));//关注

        viewPagerAdapter = new BaseVPAdapter<String>(getChildFragmentManager(), titles) {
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
                if (listener != null) {
                    listener.onPageSelected(position);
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
            startFcPublishActivity();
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
                if (currentSelectedPosition != 1) {
                    tabLayout.showDot(1);
                }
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

    public interface OnPageSelectedListener {
        void onPageSelected(int index);
    }

    private OnPageSelectedListener listener;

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

//        List<PublishFcBean> queryAll = FcDBHelper.getInstance().getQueryAll(PublishFcBean.class);
//        if (queryAll != null && queryAll.size() > 0) {//查询上次是否有未发布朋友圈
//            PublishFcBean publishFcBean = queryAll.get(0);
//            if (publishFcBean != null) {
//                presentFragment(new FcPublishActivity(publishFcBean));
//                FcDBHelper.getInstance().deleteAll(PublishFcBean.class);
//            } else {
//                openAttachMenu();
//            }
//        } else {
//            openAttachMenu();
//        }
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
