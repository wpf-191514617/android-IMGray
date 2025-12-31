package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcPageMinePresenter;
import com.bjz.comm.net.utils.AppPreferenceUtil;
import com.bjz.comm.net.utils.HttpUtils;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.javaBean.fc.PublishFcBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcHomeItemReplyAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.UserFcListAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.decoration.SpacesItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.ScreenViewState;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.AutoPlayTool;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryTextView;


/**
 * 我的朋友圈
 */
public class FcPageMineActivity extends CommFcListActivity implements NotificationCenter.NotificationCenterDelegate, FcItemActionClickListener, BaseFcContract.IFcPageMineView {
    private String TAG = FcPageMineActivity.class.getSimpleName();
    private SmartRefreshLayout mSmartRefreshLayout;
    private ImageView ivFcBg;
    private BackupImageView ivUserAvatar;
    private MryTextView tvUserName;
    private MryTextView tvGender;
    private MryTextView tvPublishFcNum;
    private MryTextView tvFollowedUserNum;
    private MryTextView tvLikeNum;
    private MryTextView tvFansNum;
    private RecyclerView rvFcList;
    private RelativeLayout rlEmpty;

    private UserFcListAdapter mAdapter;
    private int pageNo = 0;
    private FcPageMinePresenter mPresenter;

    //回复的时候点击的item id
    private RespFcListBean replyItemModel;
    private int replyParentPosition = -1;
    private int replyChildPosition = -1;
    private AutoPlayTool autoPlayTool;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_page_mine;
    }

    @Override
    protected void initView() {
        VideoPlayerManager.getInstance().setVolume(0);
        actionBar.setVisibility(View.GONE);
        mSmartRefreshLayout = fragmentView.findViewById(R.id.smartRefreshLayout);
        CollapsingToolbarLayout ctlTitle = fragmentView.findViewById(R.id.ctl_title);
        AppBarLayout mAppbarLayout = fragmentView.findViewById(R.id.mAppbarLayout);
        Toolbar toolbar = fragmentView.findViewById(R.id.toolbar);
        int actionBarHeight = actionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
        ViewGroup.LayoutParams layoutParams = toolbar.getLayoutParams();
        layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
        layoutParams.height = actionBarHeight;
        toolbar.setLayoutParams(layoutParams);
        ctlTitle.setMinimumHeight(actionBarHeight);
        ctlTitle.setContentScrimColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView.findViewById(R.id.rl_header).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        ImageView icBack = fragmentView.findViewById(R.id.ic_back);
        MryTextView tvTitle = fragmentView.findViewById(R.id.tv_title);
        tvTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        ImageView ivFcPublish = fragmentView.findViewById(R.id.iv_fc_publish);
        ivFcBg = fragmentView.findViewById(R.id.iv_fc_bg);
        ivUserAvatar = fragmentView.findViewById(R.id.iv_user_avatar);
        ivUserAvatar.setBackground(ShapeUtils.create(mContext.getResources().getColor(R.color.color_FFE8E8E8), AndroidUtilities.dp(8)));
        ivUserAvatar.setRoundRadius(AndroidUtilities.dp(8));
        tvUserName = fragmentView.findViewById(R.id.tv_user_name);
        tvGender = fragmentView.findViewById(R.id.tv_gender);

        tvPublishFcNum = fragmentView.findViewById(R.id.tv_publish_fc_num);
        tvFollowedUserNum = fragmentView.findViewById(R.id.tv_followed_user_num);
        tvLikeNum = fragmentView.findViewById(R.id.tv_like_num);
        tvFansNum = fragmentView.findViewById(R.id.tv_fans_num);
        tvPublishFcNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvFollowedUserNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvLikeNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvFansNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));

        rvFcList = fragmentView.findViewById(R.id.rv_fc_list);
        rlEmpty = fragmentView.findViewById(R.id.rl_empty);

        //        int scrollRange = mAppbarLayout.getTotalScrollRange();
        boolean isLight = Theme.getCurrentTheme().isLight();
        mAppbarLayout.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {
            @Override
            //verticalOffset是当前appbarLayout的高度与最开始appbarlayout高度的差，向上滑动的话是负数
            public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
                int scrollDistance = Math.abs(verticalOffset);
                if (scrollDistance < ctlTitle.getScrimVisibleHeightTrigger()) {
//                    KLog.e("展开状态");
                    icBack.setImageResource(R.mipmap.ic_fc_back_white);
                    ivFcPublish.setImageResource(R.mipmap.ic_fc_publish_white);
                    tvTitle.setAlpha(0);
                } else {
//                    KLog.e("折叠状态");
                    if (isLight) {
                        icBack.setImageResource(R.mipmap.ic_fc_back_black);
                    } else {
                        icBack.setImageResource(R.mipmap.ic_fc_back_white);
                    }
                    ivFcPublish.setImageResource(R.mipmap.ic_fc_publish_blue);
                    tvTitle.setAlpha(1);
                }
//                tv_title.setAlpha((scrollRange - actionBarHeight - scrollDistance) / 255);
            }
        });

        icBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishFragment();
            }
        });
        ivFcPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPublishActivity();
            }
        });
        ivFcBg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetFcBgDialog();
            }
        });
        ivUserAvatar.setOnClickListener(v -> {
            TLRPC.User user1 = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
            if (user1 != null && user1.photo != null && user1.photo.photo_big != null) {
                PhotoViewer.getInstance().setParentActivity(getParentActivity());
                if (user1.photo.dc_id != 0) {
                    user1.photo.photo_big.dc_id = user1.photo.dc_id;
                }
                PhotoViewer.getInstance().openPhoto(user1.photo.photo_big, provider);
            }
        });
        mSmartRefreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onRefresh(@NonNull final RefreshLayout refreshLayout) {
                loadFcBaseInfo();
                pageNo = 0;
                getFcPageList();
            }

            @Override
            public void onLoadMore(@NonNull final RefreshLayout refreshLayout) {
                getFcPageList();
            }
        });
        mSmartRefreshLayout.setEnableLoadMore(false);
        layoutManager = new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false);
        rvFcList.setLayoutManager(layoutManager);
        SpacesItemDecoration decoration = new SpacesItemDecoration(AndroidUtilities.dp(7));
        decoration.isShowTop(true);
        rvFcList.addItemDecoration(decoration);
        mAdapter = new UserFcListAdapter(new ArrayList<>(), getParentActivity(), getClassGuid(), this);
        mAdapter.setFooterCount(1);
        rvFcList.setAdapter(mAdapter);
        rvFcList.addOnScrollListener(rvScrollListener);
    }

    @Override
    public void onResume() {
        super.onResume();
        getParentActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        VideoPlayerManager.getInstance().resume();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                if (rvScrollListener != null) {
                    rvScrollListener.onScrollStateChanged(rvFcList, RecyclerView.SCROLL_STATE_IDLE);
                }
            }
        }, 1000);
    }

    @Override
    public void onPause() {
        if (ScreenViewState.isFullScreen(VideoPlayerManager.getInstance().getmScreenState())) {
            VideoPlayerManager.getInstance().onBackPressed();
        }
        setStopPlayState();
        super.onPause();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcDeleteReplyItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcPublishSuccess);
        VideoPlayerManager.getInstance().release();
        if (mPresenter != null) {
            mPresenter.unSubscribeTask();
        }
    }

    @Override
    protected void initData() {
        //用户信息
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcDeleteReplyItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcPublishSuccess);

        mPresenter = new FcPageMinePresenter(this);
        SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
        String backStr = sharedPreferences.getString("fc_bg" + getUserConfig().getCurrentUser().id, "");
        if (!TextUtils.isEmpty(backStr) && ivFcBg != null) {
            GlideUtils.getInstance().load(backStr, mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
        }
        //加载用户信息
        loadUserInfo();
        //获取朋友圈基本信息（关注,点赞,粉丝...）
        loadFcBaseInfo();
        //获取列表
        getFcPageList();
    }

    /**
     * 加载用户信息
     */
    private void loadUserInfo() {
        if (getUserConfig() != null && getUserConfig().getClientUserId() != -1) {
            TLRPC.User currentUser = UserConfig.getInstance(currentAccount).getCurrentUser();
            if (currentUser != null) {
                AvatarDrawable avatarDrawable = new AvatarDrawable(currentUser, true);
                ivUserAvatar.setImage(ImageLocation.getForUser(currentUser, false), "60_60", avatarDrawable, currentUser);
                tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(currentUser.first_name, currentUser.last_name), 12));
//                MessagesController.getInstance(currentAccount).loadFullUser(currentUser, classGuid, true);
            }
        }
    }

    /**
     * 获取朋友圈基本信息（关注）
     */
    private void loadFcBaseInfo() {
        mPresenter.getActionCount(getUserConfig().getClientUserId());
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void getActionCountSucc(RespFcUserStatisticsBean data) {
        if (data != null) {
            tvPublishFcNum.setText(Integer.toString(data.getForumCount()));
            tvFollowedUserNum.setText(Integer.toString(data.getFollowCount()));
            tvLikeNum.setText(Integer.toString(data.getThumbCount()));
            tvFansNum.setText(Integer.toString(data.getFansCount()));
            if (!TextUtils.isEmpty(data.getHomeBackground()) && ivFcBg != null) {
                saveFcBackground(HttpUtils.getInstance().getDownloadFileUrl() + data.getHomeBackground());
                GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + data.getHomeBackground(), mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
            }
            FcUserInfoBean fcUserInfoBean = data.getUser();
            if (fcUserInfoBean != null && tvGender != null) {
                if (fcUserInfoBean.getSex() != 0) {
                    tvGender.setSelected(fcUserInfoBean.getSex() == 1);//1男 2女
                    if (fcUserInfoBean.getBirthday() > 0) {
                        Date date = new Date(fcUserInfoBean.getBirthday() * 1000L);
                        int ageByBirthday = TimeUtils.getAgeByBirthday(date);
                        tvGender.setText(ageByBirthday > 0 ? String.valueOf(ageByBirthday) : "");
                        tvGender.setCompoundDrawablePadding(ageByBirthday > 0 ? AndroidUtilities.dp(2) : 0);
                    } else {
                        tvGender.setText("");
                        tvGender.setCompoundDrawablePadding(0);
                    }
                    tvGender.setVisibility(View.VISIBLE);
                } else {
                    tvGender.setVisibility(View.GONE);
                }
            }
        }
    }

    /**
     * 加载列表
     */
    private void getFcPageList() {
        long forumId = pageNo == 0 ? 0 : mAdapter.getEndListId();
        mPresenter.getFCList(HttpConstant.HTTP_REQUEST_PAGE_SIZE, forumId);
    }

    @Override
    public void getFCListSucc(ArrayList<RespFcListBean> data) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        setData(data);
    }

    @Override
    public void getFCListFailed(String msg) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        FcToastUtils.show(LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail));
    }

    /**
     * 组装数据
     *
     * @param mFclistBeanList
     */
    private void setData(ArrayList<RespFcListBean> mFclistBeanList) {
        if (pageNo == 0) { //首页
            if (mFclistBeanList == null || mFclistBeanList.size() == 0) {//没有数据 显示空白页
                mSmartRefreshLayout.setEnableLoadMore(false);
                mAdapter.refresh(new ArrayList<>());
            } else {
                if (mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                    mSmartRefreshLayout.setEnableLoadMore(false);
                    mFclistBeanList.add(new RespFcListBean());//没有更多数据就尾部添加一个footer
                } else {
                    mSmartRefreshLayout.setEnableLoadMore(true);
                }
//                ArrayList<RespFcListBean> temp = new ArrayList<>(mFclistBeanList);
//                mFclistBeanList.clear();
//                mFclistBeanList.add(new RespFcListBean());//头部添加一个header
//                mFclistBeanList.addAll(temp);
                mAdapter.refresh(mFclistBeanList);
                pageNo++;
            }
            if (autoPlayTool != null) {
                autoPlayTool.onRefreshDeactivate();
            }
            refreshPageState();
        } else {
            if (mFclistBeanList == null || mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                mFclistBeanList.add(new RespFcListBean());
                mSmartRefreshLayout.setEnableLoadMore(false);
            }
            mAdapter.loadMore(mFclistBeanList);
            refreshPageState();
            if (mFclistBeanList.size() > 0) {
                pageNo++;
            }
        }
    }

    /**
     * 刷新界面状态  显示loading
     */
    private void refreshPageState() {
//        if (isRefreshing) {
//            emptyView.showLoading();
//        } else if (pageNo == 0 && !TextUtils.isEmpty(errorMsg) && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
//            emptyView.showError(errorMsg);
//        } else
        if (mAdapter != null && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
            rlEmpty.setVisibility(View.VISIBLE);
            rvFcList.setVisibility(View.GONE);
        } else {
            rlEmpty.setVisibility(View.GONE);
            rvFcList.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {//获取完整用户信息
            if (args != null && args.length >= 2 && args[1] instanceof TLRPC.UserFull) {
                Integer uid = (Integer) args[0];
                if (uid == UserConfig.getInstance(currentAccount).getClientUserId()) {
                    TLRPC.UserFull userInfo = (TLRPC.UserFull) args[1];
                    if (userInfo instanceof TLRPCContacts.CL_userFull_v1) {
                        setExtraUserInfoData(((TLRPCContacts.CL_userFull_v1) userInfo).getExtendBean());
                    }
                }
            }
        } else if (id == NotificationCenter.fcFollowStatusUpdate) {//更新关注状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long createBy = (long) args[1];
                boolean isFollow = (Boolean) args[2];
                int position = -1;
                if (mAdapter != null) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getCreateBy() == createBy) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doFollowAfterViewChange(position, isFollow);
                }
            }
        } else if (id == NotificationCenter.fcPermissionStatusUpdate) {//更新关注状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                int permission = (int) args[2];
                int position = -1;
                if (mAdapter != null) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doSetItemPermissionAfterViewChange(forumId, permission, position);
                }
            }
        } else if (id == NotificationCenter.fcIgnoreOrDeleteItem) {//屏蔽或者删除一条朋友圈
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                int position = -1;
                if (mAdapter != null && forumId > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doDeleteItemAfterViewChange(forumId, position);
                }
            }
        } else if (id == NotificationCenter.fcLikeStatusUpdate) {//更新点赞状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                FcLikeBean fcLikeBean = (FcLikeBean) args[1];
                boolean isLike = (Boolean) args[2];
                int position = -1;
                if (mAdapter != null && fcLikeBean != null && fcLikeBean.getCommentID() == 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == fcLikeBean.getForumID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doLikeAfterViewChange(position, isLike, fcLikeBean);
                }
            }
        } else if (id == NotificationCenter.fcIgnoreUser) {//屏蔽一个人的所有
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                ArrayList<FcIgnoreUserBean> ignores = (ArrayList<FcIgnoreUserBean>) args[1];
                int position = -1;
                if (mAdapter != null && ignores != null && ignores.size() > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getCreateBy() == ignores.get(0).getUserID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doSetIgnoreUserAfterViewChange(true, ignores);
                }
            }
        } else if (id == NotificationCenter.fcReplyItem) {//新增评论
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                FcReplyBean data = (FcReplyBean) args[1];
                int position = -1;
                if (mAdapter != null && data != null) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == data.getForumID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doReplySuccAfterViewChange(data, position);
                }
            }
        } else if (id == NotificationCenter.fcDeleteReplyItem) {//删除评论
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                long commentId = (long) args[2];
                int parentPosition = -1;
                int childPosition = -1;
                if (mAdapter != null && forumId > 0 && commentId > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            parentPosition = i;
                            ArrayList<FcReplyBean> comments = respFcListBean.getComments();
                            //todo 删除回复
                            for (int i1 = 0; i1 < comments.size(); i1++) {
                                FcReplyBean replyBean = comments.get(i1);
                                if (replyBean != null && replyBean.getCommentID() == commentId) {
                                    childPosition = i1;
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
                if (parentPosition != -1 && childPosition != -1) {
                    doDeleteReplySuccAfterViewChange(forumId, commentId, parentPosition, childPosition);
                }
            }
        } else if (id == NotificationCenter.fcPublishSuccess) {//发布一条朋友圈
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                RespFcListBean respFcListBean = (RespFcListBean) args[1];
                if (respFcListBean != null) {
                    doAfterPublishSuccess(respFcListBean);
                }
            }
        }

    }

    /**
     * 设置用户性别年龄
     *
     * @param userFullV1Bean
     */
    private void setExtraUserInfoData(TLRPCContacts.CL_userFull_v1_Bean userFullV1Bean) {
        if (userFullV1Bean != null) {
            if (userFullV1Bean.sex != 0) {
                tvGender.setSelected(userFullV1Bean.sex == 1);//1男 2女
                if (userFullV1Bean.birthday > 0) {
                    Date date = new Date(userFullV1Bean.birthday * 1000L);
                    int ageByBirthday = TimeUtils.getAgeByBirthday(date);
                    tvGender.setText(ageByBirthday > 0 ? String.valueOf(ageByBirthday) : "");
                    tvGender.setCompoundDrawablePadding(ageByBirthday > 0 ? AndroidUtilities.dp(2) : 0);
                } else {
                    tvGender.setText("");
                    tvGender.setCompoundDrawablePadding(0);
                }
                tvGender.setVisibility(View.VISIBLE);
            } else {
                tvGender.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 重新设置朋友圈背景图
     *
     * @param photosPath
     */
    @Override
    protected void didSelectOnePhoto(String photosPath) {
        super.didSelectOnePhoto(photosPath);
        if (!TextUtils.isEmpty(photosPath)) {
            uploadFile(photosPath, new DataListener<BResponse<FcMediaResponseBean>>() {
                @Override
                public void onResponse(BResponse<FcMediaResponseBean> result) {
                    if (result != null && result.Data != null) {
                        String name = result.Data.getName();
                        if (!TextUtils.isEmpty(name)) {
                            mPresenter.setFcBackground(name);
                        }
                    }
                }

                @Override
                public void onError(Throwable throwable) {
                    FcToastUtils.show("设置失败");
                }
            });
        }
    }

    @Override
    public void setFcBackgroundSucc(String servicePath, String msg) {
        if (!TextUtils.isEmpty(servicePath) && ivFcBg != null) {
            saveFcBackground(HttpUtils.getInstance().getDownloadFileUrl() + servicePath);
            GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + servicePath, mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
        } else {
            FcToastUtils.show("设置失败");
        }
    }

    @Override
    public void setFcBackgroundFailed(String msg) {
        FcToastUtils.show(msg);
    }

    @Override
    public void onAction(View view, int index, int position, Object object) {
        if (index == UserFcListAdapter.Index_click_avatar) {//点击头像或名字
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.getCreateBy() == getUserConfig().getCurrentUser().id) {
                    onPresentFragment(new FcPageMineActivity());
                } else {
                    onPresentFragment(new FcPageOthersActivity(model.getCreatorUser()));
                }
            }
        } else if (index == UserFcListAdapter.Index_click_follow) {//点击关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                doFollow(position, model);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_cancel_follow) {//取消关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                doCancelFollowed(position, model);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_public) {//设为公开
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 1, position);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_private) {//设为私密
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 2, position);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_delete) {//删除动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsDeleteMineItemDialog(this, dialog -> {
                    doDeleteItem(position, model);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_shield_item) {//隐藏此条动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsSetOtherFcItemPrivacyDialog(this, dialog -> {
                    doIgnoreItem(position, model);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_shield_user) {//隐藏用户所有动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.choosePrivacyAllFcDialog(this, dialog -> {
                    ArrayList<FcIgnoreUserBean> list = new ArrayList<>();
                    list.add(new FcIgnoreUserBean(model.getCreateBy(), 2));
                    doAddIgnoreUser(list);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_report) {//举报
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                presentFragment(new FcReportActivity(model.getForumID()));
            }
        } else if (index == UserFcListAdapter.Index_download_photo || index == UserFcListAdapter.Index_download_video) {//下载图片或视频
            if (object instanceof String) {
                String path = (String) object;
                downloadFileToLocal(path);
            }
        } else if (index == UserFcListAdapter.Index_click_like) {//点赞
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(model.getForumID(), model.getCreateBy(), -1, -1, position);
                } else {
                    doLike(model.getForumID(), model.getCreateBy(), -1, -1, position);
                }
            }
        } else if (index == UserFcListAdapter.Index_click_reply) {//跳转详情页回复
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
//                presentFragment(new FriendsCircleDetailActivity(model.getForumID(), model.getCreateBy()));
            }
        } else if (index == UserFcListAdapter.Index_click_location) {//跳转定位信息
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (!TextUtils.isEmpty(model.getLocationName()) && model.getLongitude() != 0.0d && model.getLatitude() != 0.0d) {
                    FcLocationInfoBean fcLocationInfoBean = new FcLocationInfoBean(model.getLongitude(), model.getLatitude(),
                            model.getLocationName(), model.getLocationAddress(), model.getLocationCity());
                    FcLocationInfoActivity locationInfoActivity = new FcLocationInfoActivity(fcLocationInfoBean);
                    presentFragment(locationInfoActivity);
                }
            }
        }
    }

    @Override
    public void onReplyClick(View v, String receiver, RespFcListBean model, int itemPosition, int replyPosition, boolean isLongClick) {
        if (isLongClick) {//删除评论
            showDeleteBottomSheet(model, itemPosition, replyPosition);
        } else {//回复
            if (itemPosition < mAdapter.getItemCount()) {
                replyItemModel = mAdapter.get(itemPosition);
            }
            replyParentPosition = itemPosition;
            replyChildPosition = replyPosition;
            showReplyFcDialog(receiver, replyItemModel.getForumID(), model.getCreateBy(), false, replyChildPosition == -1, model.isRecommend(), model.getRequiredVipLevel());
        }
    }

    @Override
    public void onPresentFragment(BaseFragment baseFragment) {
        setStopPlayState();
        if (baseFragment != null) {
            presentFragment(baseFragment);
        }
    }

    @Override
    public void onInputReplyContent(String content, ArrayList<FCEntitysRequest> atUserBeanList) {
        if (TextUtils.isEmpty(content)) {
            FcToastUtils.show(LocaleController.getString("fc_tips_input_empty_comment", R.string.fc_tips_input_empty_comment));
            return;
        }
        if (replyItemModel == null) {
            return;
        }
        long forumID = replyItemModel.getForumID();//帖子主键
        long forumUser = replyItemModel.getCreateBy();//发帖人id
        long supID = 0;//上级(回复)id
        long supUser = 0;//上级(回复)用户id
        long replayID = 0;//评论或回复对象(帖子，评论，回复)id
        long replayUID = 0;//评论或回复对象(帖子，评论，回复)用户id

        //需判断
        if (replyChildPosition == -1) {//一级评论
            replayID = forumID;
            replayUID = forumUser;
        } else {//二级回复
            ArrayList<FcReplyBean> comments = replyItemModel.getComments();
            if (comments != null && replyChildPosition < comments.size()) {
                FcReplyBean fcReplyBean = comments.get(replyChildPosition);
                if (fcReplyBean.getReplayID() == forumID) {//二级回复
                    replayID = fcReplyBean.getCommentID();
                    replayUID = fcReplyBean.getCreateBy();
                    supID = fcReplyBean.getCommentID();
                    supUser = fcReplyBean.getCreateBy();
                } else {//三级回复
                    replayID = fcReplyBean.getCommentID();
                    replayUID = fcReplyBean.getCreateBy();
                    supID = fcReplyBean.getSupID();
                    supUser = fcReplyBean.getSupUser();
                }

            }
        }
        RequestReplyFcBean mRequestReplyFcBean = new RequestReplyFcBean(forumID, forumUser, replayID, replayUID, supID, supUser, content, replyItemModel.getRequiredVipLevel());
        doReplyFc(mRequestReplyFcBean, replyParentPosition);
    }

    public void doAfterPublishSuccess(RespFcListBean mResponseFcPublishBackBean) {
        KLog.d("----------mResponseFcPublishBackBean" + mResponseFcPublishBackBean);
        //更新界面
        if (mAdapter != null && mAdapter.getDataList().size() > 0) {
            mAdapter.getDataList().add(0, mResponseFcPublishBackBean);
            mAdapter.notifyItemInserted(0);
            mAdapter.notifyItemRangeChanged(0, mAdapter.getCount());
        } else {//第一条朋友圈
            ArrayList<RespFcListBean> dataList = new ArrayList<>();
            dataList.add(mResponseFcPublishBackBean);
            dataList.add(new RespFcListBean());//添加footer
            mAdapter.refresh(dataList);
        }
        refreshPageState();
        rvFcList.scrollToPosition(0);
    }

    @Override
    protected void doFollowAfterViewChange(int position, boolean isFollow) {
        long createBy = mAdapter.get(position).getCreateBy();
        if (mAdapter.getItemCount() > 0) {
            int startIndex = mAdapter.getHeaderCount();
            for (int j = startIndex; j < mAdapter.getCount(); j++) {
                if (mAdapter.get(j).getCreateBy() == createBy) {
                    mAdapter.getDataList().get(j).setHasFollow(isFollow);
                    View viewByPosition = layoutManager.findViewByPosition(j);
                    if (viewByPosition != null) {
                        MryTextView btnFollow = (MryTextView) viewByPosition.findViewById(R.id.btn_follow);
                        if (btnFollow != null && btnFollow.getVisibility() == View.VISIBLE) {
                            btnFollow.setText(isFollow ? "已关注" : "关注");
                            btnFollow.setSelected(isFollow);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void doSetItemPermissionAfterViewChange(long forumId, int permission, int position) {
        mAdapter.get(position).setPermission(permission);
    }

    @Override
    protected void doLikeAfterViewChange(int position, boolean isLike, FcLikeBean data) {
        View viewByPosition = layoutManager.findViewByPosition(position);
        MryTextView btnLike = null;
        if (viewByPosition != null) {
            btnLike = (MryTextView) viewByPosition.findViewById(R.id.btn_like);
            if (btnLike != null) {
                btnLike.setClickable(true);
            }
        }
        if (data != null) {
            KLog.d("------position" + position + "  " + isLike);
            RespFcListBean model = mAdapter.get(position);
            mAdapter.get(position).setHasThumb(isLike);
            if (isLike) {
                mAdapter.get(position).setThumbUp(model.getThumbUp() + 1);
            } else {
                //数量减一
                mAdapter.get(position).setThumbUp(mAdapter.get(position).getThumbUp() - 1);
            }
            //更新界面
            if (btnLike != null) {
                btnLike.setText(model.getThumbUp() > 0 ? String.valueOf(model.getThumbUp()) : "0");
                btnLike.setSelected(isLike);
            }
        }
    }

    @Override
    protected void doDeleteItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState();
    }

    @Override
    protected void doIgnoreItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState();
    }

    @Override
    protected void doSetIgnoreUserAfterViewChange(boolean isIgnore, ArrayList<FcIgnoreUserBean> ignores) {
        if (isIgnore && ignores != null && ignores.size() > 0) {
            FcIgnoreUserBean ignoreUserBean = ignores.get(0);
            if (ignoreUserBean != null) {
                mAdapter.removeItemByUserID(ignoreUserBean.getUserID());
            }
        }
        refreshPageState();
    }

    @Override
    protected void doReplySuccAfterViewChange(FcReplyBean data, int replyParentPosition) {
        //更新界面
        RespFcListBean respFcListBean = mAdapter.get(replyParentPosition);
        if (respFcListBean != null && data != null) {
            ArrayList<FcReplyBean> comments = respFcListBean.getComments();
            ArrayList<FcReplyBean> morelist = new ArrayList<>();
            morelist.add(data);
            if (comments == null || comments.size() == 0) {
                respFcListBean.setComments(morelist);
            } else {
                comments.addAll(morelist);
            }
            respFcListBean.setCommentCount(respFcListBean.getCommentCount() + 1);
            View viewByPosition = layoutManager.findViewByPosition(replyParentPosition);
            if (viewByPosition != null) {
                MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                if (btnReply != null) {
                    btnReply.setText(respFcListBean.getCommentCount() > 0 ? String.valueOf(respFcListBean.getCommentCount()) : "0");
                }
                RecyclerView rvReply = (RecyclerView) viewByPosition.findViewById(R.id.rv_fc_comm_reply);
                if (rvReply != null) {
                    FcHomeItemReplyAdapter adapter = (FcHomeItemReplyAdapter) rvReply.getAdapter();
                    if (adapter != null && adapter.getItemCount() > 0) {
                        adapter.loadMore(morelist);
                    } else {
                        mAdapter.notifyItemChanged(replyParentPosition);
                    }
                }
            }
        }
    }

    @Override
    public void doDeleteReplySuccAfterViewChange(long forumId, long commentId, int parentPosition, int childPosition) {
        //更新界面
        RespFcListBean respFcListBean = mAdapter.get(parentPosition);
        if (respFcListBean != null) {
            View viewByPosition = layoutManager.findViewByPosition(parentPosition);
            if (viewByPosition != null) {
                RecyclerView rvReply = (RecyclerView) viewByPosition.findViewById(R.id.rv_fc_comm_reply);
                if (rvReply != null && childPosition != -1) {
                    FcHomeItemReplyAdapter adapter = (FcHomeItemReplyAdapter) rvReply.getAdapter();
                    if (adapter != null && adapter.getDataList() != null && childPosition < adapter.getDataList().size()) {
                        FcReplyBean fcReplyBean = adapter.getDataList().get(childPosition);
                        ArrayList<FcReplyBean> temp = new ArrayList<>(adapter.getDataList());
                        Iterator<FcReplyBean> iterator = temp.iterator();
                        while (iterator.hasNext()) {
                            FcReplyBean next = iterator.next();
                            if (next != null && (next.getCommentID() == fcReplyBean.getCommentID() || next.getSupID() == fcReplyBean.getCommentID())) {
                                iterator.remove();
                            }
                        }
                        adapter.refresh(temp);
                        //更新缓存
                        respFcListBean.setCommentCount(temp.size());
                        respFcListBean.getComments().clear();
                        respFcListBean.getComments().addAll(temp);
                    }
                }

                MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                if (btnReply != null) {
                    btnReply.setText(respFcListBean.getCommentCount() > 0 ? String.valueOf(respFcListBean.getCommentCount()) : "0");
                }
            }
        }
    }

    @Override
    public void onError(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
    }

    RecyclerView.OnScrollListener rvScrollListener = new RecyclerView.OnScrollListener() {
        boolean isScroll = false;

        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            if (autoPlayTool != null && isScroll) {
                autoPlayTool.onScrolledAndDeactivate();
            }
        }

        @Override
        public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            isScroll = newState != RecyclerView.SCROLL_STATE_IDLE;
            if (newState == RecyclerView.SCROLL_STATE_IDLE && (mSmartRefreshLayout.getState() == RefreshState.None || mSmartRefreshLayout.getState() == RefreshState.RefreshFinish)) {
                // DES: 找出当前可视Item位置
//                whetherPlay();
                isActivePlayer(recyclerView);
            }
        }
    };

    /**
     * 是否播放视频
     *
     * @param recyclerView
     */
    private void isActivePlayer(RecyclerView recyclerView) {
        if (autoPlayTool == null) {
            autoPlayTool = new AutoPlayTool(80, 1);
        }
        if (recyclerView != null) {
            autoPlayTool.onActiveWhenNoScrolling(recyclerView);
        }
    }

    private void setStopPlayState() {
//        VideoPlayerManager.getInstance().stop();
        if (autoPlayTool != null) {
            autoPlayTool.onDeactivate();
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

    private PhotoViewer.PhotoViewerProvider provider = new PhotoViewer.EmptyPhotoViewerProvider() {

        @Override
        public PhotoViewer.PlaceProviderObject getPlaceForPhoto(MessageObject messageObject, TLRPC.FileLocation fileLocation, int index, boolean needPreview) {
            if (fileLocation == null) {
                return null;
            }
            TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
            if (user != null && user.photo != null && user.photo.photo_big != null) {
                TLRPC.FileLocation photoBig = user.photo.photo_big;
                if (photoBig.local_id == fileLocation.local_id && photoBig.volume_id == fileLocation.volume_id && photoBig.dc_id == fileLocation.dc_id) {
                    int[] coords = new int[2];
                    ivUserAvatar.getLocationInWindow(coords);
                    PhotoViewer.PlaceProviderObject object = new PhotoViewer.PlaceProviderObject();
                    object.viewX = coords[0];
                    object.viewY = coords[1] - (Build.VERSION.SDK_INT >= 21 ? 0 : AndroidUtilities.statusBarHeight);
                    object.parentView = ivUserAvatar;
                    object.imageReceiver = ivUserAvatar.getImageReceiver();
                    object.dialogId = UserConfig.getInstance(currentAccount).getClientUserId();
                    object.thumb = object.imageReceiver.getBitmapSafe();
                    object.size = -1;
                    object.radius = ivUserAvatar.getImageReceiver().getRoundRadius();
                    object.scale = ivUserAvatar.getScaleX();
                    return object;
                }
            }
            return null;
        }

        @Override
        public void willHidePhotoViewer() {
            ivUserAvatar.getImageReceiver().setVisible(true, true);
        }
    };

}
