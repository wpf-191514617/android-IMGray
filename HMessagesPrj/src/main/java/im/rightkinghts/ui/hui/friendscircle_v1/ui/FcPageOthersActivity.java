package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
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
import com.bjz.comm.net.bean.AvatarPhotoBean;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespOthersFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcPageOthersPresenter;
import com.bjz.comm.net.utils.HttpUtils;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.ChatActivity;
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
 * 好友朋友圈列表
 */
public class FcPageOthersActivity extends CommFcListActivity implements NotificationCenter.NotificationCenterDelegate, FcItemActionClickListener, BaseFcContract.IFcPageOthersView {
    private String TAG = FcPageOthersActivity.class.getSimpleName();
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
    private RelativeLayout rlEmptyView;
    private RelativeLayout rlIgnoreView;

    private UserFcListAdapter mAdapter;
    private int pageNo = 0;
    private int roundNum = 1;
    private FcPageOthersPresenter mPresenter;

    //回复的时候点击的item id
    private RespFcListBean replyItemModel;
    private int replyParentPosition = -1;
    private int replyChildPosition = -1;
    //当前用户
    private int userId = 0;
    private long accessHash;
    private MryTextView btnFollow;
    private ImageView ivFcOperate;
    private AutoPlayTool autoPlayTool;
    private ArrayList<RespFcListBean> mTempFcList = new ArrayList<>();//服务器获取暂存的数据
//    private long lastForumID = 0;//服务器数据查询的最后一条数据,如果查询完了就返回0

    public FcPageOthersActivity(FcUserInfoBean fcUserInfoBean) {
        if (fcUserInfoBean != null) {
            this.userId = fcUserInfoBean.getUserId();
            accessHash = fcUserInfoBean.getAccessHash();
        }
    }

    public FcPageOthersActivity(int userId) {
        this.userId = userId;
    }

    public FcPageOthersActivity(int userId, long accessHash) {
        this.userId = userId;
        this.accessHash = accessHash;
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_page_others;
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
        ivFcOperate = fragmentView.findViewById(R.id.iv_fc_operate);
        ivFcBg = fragmentView.findViewById(R.id.iv_fc_bg);
        ivUserAvatar = fragmentView.findViewById(R.id.iv_user_avatar);
        ivUserAvatar.setBackground(ShapeUtils.create(mContext.getResources().getColor(R.color.color_FFE8E8E8), AndroidUtilities.dp(8)));
        ivUserAvatar.setRoundRadius(AndroidUtilities.dp(8));
        tvUserName = fragmentView.findViewById(R.id.tv_user_name);
        tvGender = fragmentView.findViewById(R.id.tv_gender);
        btnFollow = fragmentView.findViewById(R.id.btn_follow);
        MryTextView btnChat = fragmentView.findViewById(R.id.btn_chat);

        tvPublishFcNum = fragmentView.findViewById(R.id.tv_publish_fc_num);
        tvFollowedUserNum = fragmentView.findViewById(R.id.tv_followed_user_num);
        tvLikeNum = fragmentView.findViewById(R.id.tv_like_num);
        tvFansNum = fragmentView.findViewById(R.id.tv_fans_num);
        tvPublishFcNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvFollowedUserNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvLikeNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tvFansNum.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));

        rvFcList = fragmentView.findViewById(R.id.rv_fc_list);
        rlEmptyView = fragmentView.findViewById(R.id.rl_empty);
        rlIgnoreView = fragmentView.findViewById(R.id.rl_ignore);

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
                    ivFcOperate.setImageResource(R.mipmap.ic_fc_user_operate_white);
                    tvTitle.setAlpha(0);
                } else {
//                    KLog.e("折叠状态");
                    if (isLight) {
                        icBack.setImageResource(R.mipmap.ic_fc_back_black);
                    } else {
                        icBack.setImageResource(R.mipmap.ic_fc_back_white);
                    }
                    ivFcOperate.setImageResource(R.mipmap.ic_fc_user_operate_black);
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

        ivUserAvatar.setOnClickListener(v -> {
            if (userId > 0) {
                TLRPC.User user1 = MessagesController.getInstance(currentAccount).getUser(userId);
                if (user1 != null && user1.photo != null && user1.photo.photo_big != null) {
                    PhotoViewer.getInstance().setParentActivity(getParentActivity());
                    if (user1.photo.dc_id != 0) {
                        user1.photo.photo_big.dc_id = user1.photo.dc_id;
                    }
                    PhotoViewer.getInstance().openPhoto(user1.photo.photo_big, provider);
                }
            }
        });

        btnChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (userId > 0) {
                    Bundle args1 = new Bundle();
                    args1.putInt("user_id", (int) userId);
                    presentFragment(new ChatActivity(args1));
                }
            }
        });

        btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (userId > 0) {
                    if (btnFollow.isSelected()) {
                        doCancelFollowed(userId);
                    } else {
                        doFollow(userId);
                    }
                }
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
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcDeleteReplyItem);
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
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcDeleteReplyItem);

        mPresenter = new FcPageOthersPresenter(this);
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
        if (userId > 0) {
            TLRPC.User itemUser = getAccountInstance().getMessagesController().getUser((int) userId);
            if (itemUser != null) {
                AvatarDrawable avatarDrawable = new AvatarDrawable(itemUser, true);
                ivUserAvatar.setImage(ImageLocation.getForUser(itemUser, false), "60_60", avatarDrawable, itemUser);
                tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(itemUser.first_name, itemUser.last_name), 12));
            }
//            if (itemUser == null) {
//                itemUser = new TLRPC.TL_user();
//                itemUser.id = userId;
//                itemUser.access_hash = accessHash;
//            }
//            MessagesController.getInstance(currentAccount).loadFullUser(itemUser, classGuid, true);
        }
    }

    /**
     * 获取朋友圈基本信息（关注）
     */
    private void loadFcBaseInfo() {
        if (userId == -1) {
            return;
        }
        mPresenter.getActionCount(userId);
        mPresenter.checkIsFollowed(userId);
    }

    @Override
    public void checkIsFollowedSucc(Boolean isFollowed) {
        if (isFollowed != null) {
            btnFollow.setSelected(isFollowed);
            btnFollow.setText(isFollowed ? "已关注" : "关注");
        }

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
                GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + data.getHomeBackground(), mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
            }

            FcUserInfoBean fcUserInfoBean = data.getUser();
            if (fcUserInfoBean != null) {
                if (tvGender != null) {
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

                AvatarPhotoBean avatarPhotoBean = fcUserInfoBean.getPhoto();
                if (avatarPhotoBean != null) {
                    int photoSize = avatarPhotoBean.getSmallPhotoSize();
                    int localId = avatarPhotoBean.getSmallLocalId();
                    long volumeId = avatarPhotoBean.getSmallVolumeId();
                    if (photoSize != 0 && volumeId != 0 && avatarPhotoBean.getAccess_hash() != 0) {
                        TLRPC.TL_inputPeerUser inputPeer = new TLRPC.TL_inputPeerUser();
                        inputPeer.user_id = fcUserInfoBean.getUserId();
                        inputPeer.access_hash = fcUserInfoBean.getAccessHash();
                        ImageLocation imageLocation = new ImageLocation();
                        imageLocation.dc_id = 2;
                        imageLocation.photoPeer = inputPeer;
                        imageLocation.location = new TLRPC.TL_fileLocationToBeDeprecated();
                        imageLocation.location.local_id = localId;
                        imageLocation.location.volume_id = volumeId;
                        AvatarDrawable drawable = new AvatarDrawable();
                        ivUserAvatar.setImage(imageLocation, "40_40", drawable, inputPeer);
                    }
                }
                tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(fcUserInfoBean.getFirstName(), fcUserInfoBean.getLastName()), 12));
            }
        }
    }

    /**
     * 加载列表
     */
    private void getFcPageList() {
        if (userId <= 0) {
            return;
        }
        if (pageNo == 0) {
            mTempFcList.clear();
//            lastForumID = 0;
            roundNum = 1;
        }
        long forumId = pageNo == 0 ? 0 : mAdapter.getEndListId();
        mPresenter.getFCList(HttpConstant.HTTP_REQUEST_PAGE_SIZE_10, forumId, userId, roundNum);
    }

    @Override
    public void getFCListSucc(String code, RespOthersFcListBean response) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        if (TextUtils.equals(code, "SUC_FORUM_OTHER_MAIN_IGNORE")) {
            refreshPageState(true);
        } else {
            formatFcListData(response);
        }
    }


    /**
     * 判断条件：
     * 数据池满足加载数就直接加载数据  不够就轮询   否则加载数据池剩余数据
     *
     * @param response
     */
    private void formatFcListData(RespOthersFcListBean response) {
        if (response != null) {
            ArrayList<RespFcListBean> forums = response.getForums();
//            lastForumID = response.getLastForumID();
            boolean finish = response.isFinish();
            if (forums != null && forums.size() > 0) {//有返回数据
//                if (pageNo == 0) {//刷新清空数据池
//                    mTempFcList.clear();
//                }
                mTempFcList.addAll(forums);
                int adapterCount = 0;
                if (pageNo != 0) {//刷新列表
                    adapterCount = mAdapter.getItemCount() - mAdapter.getFooterSize();
                }
                int maxLoadSize = adapterCount + HttpConstant.HTTP_REQUEST_PAGE_SIZE_10;
                if (mTempFcList.size() >= maxLoadSize) {//数据池可以加载下一页
                    int startIndex = 0;
                    if (pageNo != 0) {
                        startIndex = adapterCount;
                    }
                    ArrayList<RespFcListBean> mLoadFcList = new ArrayList<>();
                    for (int i = startIndex; i < maxLoadSize; i++) {
                        mLoadFcList.add(mTempFcList.get(i));
                    }
                    setData(mLoadFcList);
                } else if (!finish) {//数据池的数据不够继续轮询
                    roundNum += 1;
                    getFcPageList();
                } else {//数据轮询完直接加载
                    int startIndex = 0;
                    if (pageNo != 0) {
                        startIndex = adapterCount;
                    }
                    ArrayList<RespFcListBean> mLoadFcList = new ArrayList<>();
                    for (int i = startIndex; i < mTempFcList.size(); i++) {
                        mLoadFcList.add(mTempFcList.get(i));
                    }
                    setData(mLoadFcList);
                }

            } else {
                int startIndex = 0;
                int adapterCount = 0;
                if (pageNo != 0) {//刷新列表
                    adapterCount = mAdapter.getItemCount() - mAdapter.getFooterSize();
                }
                if (pageNo != 0) {
                    startIndex = adapterCount;
                }
                ArrayList<RespFcListBean> mLoadFcList = new ArrayList<>();
                for (int i = startIndex; i < mTempFcList.size(); i++) {
                    mLoadFcList.add(mTempFcList.get(i));
                }
                setData(mLoadFcList);
            }
        } else {
            setData(null);
        }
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
                if (mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE_10) {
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
            refreshPageState(false);
        } else {
            if (mFclistBeanList == null || mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE_10) {
                mFclistBeanList.add(new RespFcListBean());
                mSmartRefreshLayout.setEnableLoadMore(false);
            }
            mAdapter.loadMore(mFclistBeanList);
            refreshPageState(false);
            if (mFclistBeanList.size() > 0) {
                pageNo++;
            }
        }
    }

    /**
     * 刷新界面状态  显示loading
     */
    private void refreshPageState(boolean isShowIgnore) {
        if (isShowIgnore) {
            rlIgnoreView.setVisibility(View.VISIBLE);
            rlEmptyView.setVisibility(View.GONE);
            rvFcList.setVisibility(View.GONE);
        } else {
            rlIgnoreView.setVisibility(View.GONE);
            if (mAdapter != null && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
                rlEmptyView.setVisibility(View.VISIBLE);
                rvFcList.setVisibility(View.GONE);
            } else {
                rlEmptyView.setVisibility(View.GONE);
                rvFcList.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {//获取完整用户信息
            if (args != null && args.length >= 2 && args[1] instanceof TLRPC.UserFull) {
                Integer uid = (Integer) args[0];
                if (uid == userId) {
                    TLRPC.UserFull userInfo = (TLRPC.UserFull) args[1];
                    if (userInfo instanceof TLRPCContacts.CL_userFull_v1) {
                        setExtraUserInfoData(((TLRPCContacts.CL_userFull_v1) userInfo));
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
        }

    }

    /**
     * 设置用户性别年龄
     *
     * @param userFullV1
     */
    private void setExtraUserInfoData(TLRPCContacts.CL_userFull_v1 userFullV1) {
        if (userFullV1 != null) {
            TLRPCContacts.CL_userFull_v1_Bean userFullV1Bean = userFullV1.getExtendBean();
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
            TLRPC.User user = userFullV1.user;
            if (user != null) {
                MessagesController.getInstance(UserConfig.selectedAccount).putUser(user, false);
                AvatarDrawable avatarDrawable = new AvatarDrawable(user, true);
                ivUserAvatar.setImage(ImageLocation.getForUser(user, false), "60_60", avatarDrawable, user);
                tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(user.first_name, user.last_name), 12));
                if (user.mutual_contact || user.contact) {
                    ivFcOperate.setVisibility(View.VISIBLE);
                    ivFcOperate.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            presentFragment(new FcSettingActivity(userId, userFullV1Bean.sex));
                        }
                    });
                }
            }
        }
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

    @Override
    protected void doFollowAfterViewChange(int position, boolean isFollow) {
        btnFollow.setText(isFollow ? "已关注" : "关注");
        btnFollow.setSelected(isFollow);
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

    private PhotoViewer.PhotoViewerProvider provider = new PhotoViewer.EmptyPhotoViewerProvider() {
        @Override
        public PhotoViewer.PlaceProviderObject getPlaceForPhoto(MessageObject messageObject, TLRPC.FileLocation fileLocation, int index, boolean needPreview) {
            if (fileLocation == null || isFinishing()) {
                return null;
            }

            TLRPC.FileLocation photoBig = null;
            if (userId != 0) {
                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(userId);
                if (user != null && user.photo != null && user.photo.photo_big != null) {
                    photoBig = user.photo.photo_big;
                }
            }

            if (photoBig != null && photoBig.local_id == fileLocation.local_id && photoBig.volume_id == fileLocation.volume_id && photoBig.dc_id == fileLocation.dc_id) {
                int[] coords = new int[2];
                ivUserAvatar.getLocationInWindow(coords);
                PhotoViewer.PlaceProviderObject object = new PhotoViewer.PlaceProviderObject();
                object.viewX = coords[0];
                object.viewY = coords[1];
                object.parentView = ivUserAvatar;
                object.imageReceiver = ivUserAvatar.getImageReceiver();
                if (userId != 0) {
                    object.dialogId = userId;
                }
                object.thumb = object.imageReceiver.getBitmapSafe();
                object.size = -1;
                object.radius = ivUserAvatar.getImageReceiver().getRoundRadius();
                object.scale = ivUserAvatar.getScaleX();
                return object;
            }
            return null;
        }

        @Override
        public void willHidePhotoViewer() {
            ivUserAvatar.getImageReceiver().setVisible(true, true);
        }
    };

}