package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.AvatarPhotoBean;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.ResponseFcAttentionUsertBeanV1;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.utils.JsonCreateUtils;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;
import java.util.Date;

import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import io.reactivex.Observable;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.decoration.TopDecorationWithSearch;
import okhttp3.RequestBody;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/9/16 11:14
 * @last-modify-date: 2020/9/16 11:14
 * @description: 关注管理界面
 */
public class FcFollowedManageActivity extends CommFcActivity {
    private String TAG = this.getClass().getSimpleName();
    private MrySearchView searchView;
    private FrameLayout fl_search_container;
    private RecyclerListView listView;
    private MyAdapter myAdapter;
    private MysearchAdapter mysearchAdapter;

    private FrameLayout fl_search_cover;
    private FrameLayout container;


    private boolean searchWas;
    private boolean searching;
    private String searchText;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_followed_manage;
    }


    @Override
    protected void initView() {
        initActionBar();
        initSearchView();
        initListView();

    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(true);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("manage", R.string.manage));
        actionBar.setDelegate(visible -> actionBar.getBackButton().setVisibility(visible ? View.VISIBLE : View.GONE));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

    }

    private void initListView() {
        container = fragmentView.findViewById(R.id.container);
        listView = fragmentView.findViewById(R.id.listView);
        listView.setLayoutManager(new LinearLayoutManager(mContext));
        listView.addItemDecoration(new TopDecorationWithSearch(60, false));
        mysearchAdapter = new MysearchAdapter(mContext);
        listView.setAdapter(myAdapter = new MyAdapter(mContext));
        myAdapter.emptyAttachView(container);
        MryEmptyView emptyView = myAdapter.getEmptyView();
        emptyView.setEmptyText(LocaleController.getString(R.string.NoFollowedPageDataMessages));
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setErrorResId(R.mipmap.img_empty_default);
        emptyView.getTextView().setTextColor(mContext.getResources().getColor(R.color.color_FFDBC9B8));
        emptyView.getBtn().setPrimaryRadiusAdjustBoundsFillStyle();
        emptyView.getBtn().setRoundBgGradientColors(new int[]{0xFFB6EAFC, 0xFF36C4FD});
        emptyView.getBtn().setStrokeWidth(0);
        emptyView.getBtn().setPadding(AndroidUtilities.dp(15), AndroidUtilities.dp(5), AndroidUtilities.dp(15), AndroidUtilities.dp(5));
        emptyView.setOnEmptyClickListener(isEmptyButton -> {
            myAdapter.showLoading();
            getFcPageList(0, "");
            return false;
        });


        myAdapter.setStartPage(0);
        myAdapter.showLoading();
        listView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private boolean scrollingManually;

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    if (searching && searchWas) {
                        AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                    }
                    scrollingManually = true;
                } else {
                    scrollingManually = false;
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int off = recyclerView.computeVerticalScrollOffset();
                if (off == 0) {
                    fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
                    fl_search_container.setScrollY(off > AndroidUtilities.dp(55f) ? AndroidUtilities.dp(55f) : off);
                } else if (off > 0) {
                    fl_search_container.setBackgroundColor(Color.TRANSPARENT);
                    fl_search_container.setScrollY(off > AndroidUtilities.dp(55f) ? AndroidUtilities.dp(55f) : off);
                }

            }
        });
        listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {

                FcUserInfoBean fcUserInfoBean;
                TextView tv_attention = view.findViewById(R.id.tv_attention);

                if (searchWas) {
                    fcUserInfoBean = mysearchAdapter.getData().get(position);
                } else {
                    fcUserInfoBean = myAdapter.getData().get(position);
                }

                if (!tv_attention.isSelected()) {
//                   未关注，可以关注
                    doFollow(position, fcUserInfoBean);
                } else {
//                  已经关注，取关
                    doCancelFocusUser(position, fcUserInfoBean);
                }

            }
        });

    }

    /**
     * 设置搜索相关属性
     */
    private void initSearchView() {
        fl_search_cover = fragmentView.findViewById(R.id.fl_search_cover);
        fl_search_cover.setOnClickListener(v -> {
        });
        fl_search_container = fragmentView.findViewById(R.id.fl_search_container);
        fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
        searchView = fragmentView.findViewById(R.id.searchview);
        searchView.setCancelTextColor(mContext.getResources().getColor(R.color.color_778591));
        searchView.setEditTextBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_windowBackgroundWhite), Theme.getColor(Theme.key_divider), AndroidUtilities.dp(50)));
        searchView.setHintText(LocaleController.getString("searchAttentionUser", R.string.searchAttentionUser));
        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
            @Override
            public void onStart(boolean focus) {
                if (focus) {
                    hideTitle(fragmentView);
                    fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    fl_search_cover.setVisibility(View.VISIBLE);

                } else {
                    showTitle(fragmentView);
                    fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
                    fl_search_cover.setVisibility(View.GONE);
                }
            }

            @Override
            public void onSearchExpand() {
                searching = true;
            }

            @Override
            public boolean canCollapseSearch() {

                searching = false;
                searchWas = false;
                listView.setAdapter(myAdapter);
                myAdapter.notifyDataSetChanged();
                return true;
            }

            @Override
            public void onSearchCollapse() {

                searching = false;
                searchWas = false;
            }

            @Override
            public void onTextChange(String text) {

                if (mysearchAdapter == null) {
                    return;
                }
                searchText = text;
                searchWas = true;
                if (text.length() != 0) {
                    if (listView != null) {
                        listView.setAdapter(mysearchAdapter);
                        mysearchAdapter.notifyDataSetChanged();
                    }
                    getFcPageList(0, text);
                } else {
                    if (searching) {
                        listView.setAdapter(mysearchAdapter);
                        mysearchAdapter.getData().clear();
                        mysearchAdapter.notifyDataSetChanged();
                    }
                }

            }

            @Override
            public void onActionSearch(String trim) {

            }
        });

    }


    @Override
    protected void initData() {
        getFcPageList(0, "");
    }

    /**
     * 搜索adapter
     */
    private class MysearchAdapter extends PageSelectionAdapter<FcUserInfoBean, PageHolder> {

        public MysearchAdapter(Context context) {

            super(context);
        }

        @NonNull
        @Override
        public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {


            View view = LayoutInflater.from(mContext).inflate(R.layout.item_attention_manage, parent, false);
            return new PageHolder(view, 0);

        }

        @Override
        public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull FcUserInfoBean item) {
            BackupImageView img_avatar = holder.itemView.findViewById(R.id.img_avatar);
            TextView tv_nick_name = holder.itemView.findViewById(R.id.tv_nick_name);
            TextView tv_gender_age = holder.itemView.findViewById(R.id.tv_gender_age);
            TextView tv_attention = holder.itemView.findViewById(R.id.tv_attention);
            if (Theme.getCurrentTheme().isLight()) {
                tv_nick_name.setTextColor(mContext.getResources().getColor(R.color.color_111111));
            } else {
                tv_nick_name.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            }
            tv_nick_name.setText(StringUtils.handleTextName(ContactsController.formatName(item.getFirstName(), item.getLastName()), 12));

            img_avatar.setRoundRadius(AndroidUtilities.dp(5));
            AvatarPhotoBean avatarPhotoBean = item.getPhoto();
            if (avatarPhotoBean != null) {
                int photoSize = avatarPhotoBean.getSmallPhotoSize();
                int localId = avatarPhotoBean.getSmallLocalId();
                long volumeId = avatarPhotoBean.getSmallVolumeId();
                if (photoSize != 0 && volumeId != 0 && avatarPhotoBean.getAccess_hash() != 0) {
                    TLRPC.TL_inputPeerUser inputPeer = new TLRPC.TL_inputPeerUser();
                    inputPeer.user_id = item.getUserId();
                    inputPeer.access_hash = item.getAccessHash();
                    ImageLocation imageLocation = new ImageLocation();
                    imageLocation.dc_id = 2;
                    imageLocation.photoPeer = inputPeer;
                    imageLocation.location = new TLRPC.TL_fileLocationToBeDeprecated();
                    imageLocation.location.local_id = localId;
                    imageLocation.location.volume_id = volumeId;
                    AvatarDrawable drawable = new AvatarDrawable();
                    img_avatar.setImage(imageLocation, "40_40", drawable, inputPeer);
                }
            }

            if (item.getSex() != 0) {
                tv_gender_age.setVisibility(View.VISIBLE);
                if (item.getSex() == 1) {
                    tv_gender_age.setSelected(true);
                } else {
                    tv_gender_age.setSelected(false);
                }
                tv_gender_age.setText(TimeUtils.getAgeByBirthday(new Date(item.getBirthday() * 1000L)) + "");
                tv_gender_age.setCompoundDrawablePadding(AndroidUtilities.dp(2));
            } else {
                tv_gender_age.setVisibility(View.GONE);
            }
//             canceledFocusUser 取消关注后的用户ID
            if (canceledFocusUser.size() > 0 && canceledFocusUser.contains(item.getUserId())) {
                tv_attention.setText(LocaleController.getString("attention", R.string.attention));
                tv_attention.setSelected(true);
            } else {

                tv_attention.setText(LocaleController.getString("attentioned", R.string.attentioned));
                tv_attention.setSelected(false);
            }
            tv_attention.setCompoundDrawablePadding(AndroidUtilities.dp(2));

        }

        @Override
        public void loadData(int page) {
            super.loadData(page);
            getFcPageList(page, searchText);

        }
    }


    private class MyAdapter extends PageSelectionAdapter<FcUserInfoBean, PageHolder> {

        public MyAdapter(Context context) {

            super(context);
        }

        @NonNull
        @Override
        public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_attention_manage, parent, false);
            return new PageHolder(view, 0);

        }

        @Override
        public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull FcUserInfoBean item) {
            BackupImageView img_avatar = holder.itemView.findViewById(R.id.img_avatar);
            TextView tv_nick_name = holder.itemView.findViewById(R.id.tv_nick_name);
            TextView tv_gender_age = holder.itemView.findViewById(R.id.tv_gender_age);
            TextView tv_attention = holder.itemView.findViewById(R.id.tv_attention);
            if (Theme.getCurrentTheme().isLight()) {
                tv_nick_name.setTextColor(mContext.getResources().getColor(R.color.color_111111));
            } else {
                tv_nick_name.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            }
            tv_nick_name.setText(StringUtils.handleTextName(ContactsController.formatName(item.getFirstName(), item.getLastName()), 12));

            img_avatar.setRoundRadius(AndroidUtilities.dp(5));
            AvatarPhotoBean avatarPhotoBean = item.getPhoto();
            if (avatarPhotoBean != null) {
                int photoSize = avatarPhotoBean.getSmallPhotoSize();
                int localId = avatarPhotoBean.getSmallLocalId();
                long volumeId = avatarPhotoBean.getSmallVolumeId();
                if (photoSize != 0 && volumeId != 0 && avatarPhotoBean.getAccess_hash() != 0) {
                    TLRPC.TL_inputPeerUser inputPeer = new TLRPC.TL_inputPeerUser();
                    inputPeer.user_id = item.getUserId();
                    inputPeer.access_hash = item.getAccessHash();
                    ImageLocation imageLocation = new ImageLocation();
                    imageLocation.dc_id = 2;
                    imageLocation.photoPeer = inputPeer;
                    imageLocation.location = new TLRPC.TL_fileLocationToBeDeprecated();
                    imageLocation.location.local_id = localId;
                    imageLocation.location.volume_id = volumeId;
                    AvatarDrawable drawable = new AvatarDrawable();
                    img_avatar.setImage(imageLocation, "40_40", drawable, inputPeer);
                }
            }

            if (item.getSex() != 0) {
                tv_gender_age.setVisibility(View.VISIBLE);
                if (item.getSex() == 1) {
                    tv_gender_age.setSelected(true);
                } else {
                    tv_gender_age.setSelected(false);
                }
                tv_gender_age.setText(TimeUtils.getAgeByBirthday(new Date(item.getBirthday() * 1000L)) + "");
                tv_gender_age.setCompoundDrawablePadding(AndroidUtilities.dp(2));
            } else {
                tv_gender_age.setVisibility(View.GONE);
            }
//             canceledFocusUser 取消关注后的用户ID
            if (canceledFocusUser.size() > 0 && canceledFocusUser.contains(item.getUserId())) {
                tv_attention.setText(LocaleController.getString("attention", R.string.attention));
                tv_attention.setSelected(false);
            } else {
                tv_attention.setText(LocaleController.getString("attentioned", R.string.attentioned));
                tv_attention.setSelected(true);
            }
            tv_attention.setCompoundDrawablePadding(AndroidUtilities.dp(2));

        }

        @Override
        public void loadData(int page) {
            super.loadData(page);
            getFcPageList(page, "");
        }
    }

    /**
     * 获取列表数据
     */
    private void getFcPageList(int pageNo, String UserName) {
        Observable<BResponse<ResponseFcAttentionUsertBeanV1>> observable = ApiFactory.getInstance().getApiMomentForum().getFollowedUserList(pageNo * Constants.PAGE_SIZE, Constants.PAGE_SIZE, UserName);
        RxHelper.getInstance().sendRequest(TAG, observable, response -> {
            if (response != null && response.isState()) {
                //请求成功
                ResponseFcAttentionUsertBeanV1 mFclistBeanList = response.Data;

                if (null != response.Data && !searchWas) {
                    myAdapter.addData(mFclistBeanList.Users);
                } else {
                    fl_search_cover.setVisibility(View.GONE);
                    mysearchAdapter.addData(mFclistBeanList.Users);
                }
            }

        }, throwable -> {
//            myAdapter.showError(LocaleController.getString("friendscircle_home_request_fail",R.string.friendscircle_home_request_fail));
            if (!searchWas) {
                myAdapter.showError(RxHelper.getInstance().getErrorInfo(throwable));
            } else {
                if (actionBar.getVisibility() == View.INVISIBLE) {
                    showTitle(fragmentView);
                    searchView.cancelFocus();
                    fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
                    fl_search_cover.setVisibility(View.GONE);
                }
                myAdapter.showError(LocaleController.getString("request_fialed", R.string.fc_request_fialed));
            }
        });
    }

    /**
     * 关注
     *
     * @param
     */
    protected void doFollow(int position, FcUserInfoBean fcUserInfoBean) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("FollowUID", fcUserInfoBean.getUserId())
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doFollow(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, responseNoData -> {
            if (responseNoData != null) {
                if (responseNoData.isState()) { //请求成功
                    FcToastUtils.show(responseNoData.Message);
                    myAdapter.notifyItemChanged(position);
                    if (canceledFocusUser.contains(fcUserInfoBean.getUserId())) {
                        canceledFocusUser.remove(canceledFocusUser.indexOf(fcUserInfoBean.getUserId()));
                    }
//                    updateLocalFocusStatus(mResponseFcAttentionUsertBean.getFocusId(), true);
                    if (searchWas) {
                        mysearchAdapter.notifyDataSetChanged();
                    } else {
                        myAdapter.notifyDataSetChanged();
                    }
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcFollowStatusUpdate, TAG, (long) fcUserInfoBean.getUserId(), true);

                } else {//请求失败
                    FcToastUtils.show(responseNoData.Message);
                }
            } else {
                FcToastUtils.show(R.string.friendscircle_attention_user_fail);
            }
        }, throwable -> FcToastUtils.show(R.string.friendscircle_attention_user_fail));
    }

    /**
     * 当前界面取消关注后的用户的id
     */
    public ArrayList<Integer> canceledFocusUser = new ArrayList<>();

    /**
     * 取消关注
     */

    protected void doCancelFocusUser(int position, FcUserInfoBean fcUserInfoBean) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("FollowUID", fcUserInfoBean.getUserId())
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doCancelFollowed(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, responseNoData -> {
            if (responseNoData != null) {
                if (responseNoData.isState()) { //请求成功
                    myAdapter.notifyItemChanged(position);
                    FcToastUtils.show(responseNoData.Message);
                    if (!canceledFocusUser.contains(fcUserInfoBean.getUserId())) {
                        canceledFocusUser.add(fcUserInfoBean.getUserId());
                    }
//                    updateLocalFocusStatus(mResponseFcAttentionUsertBean.getFocusId(), false);
                    if (searchWas) {
                        mysearchAdapter.notifyDataSetChanged();
                    } else {
                        myAdapter.notifyDataSetChanged();
                    }
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcFollowStatusUpdate, TAG, (long) fcUserInfoBean.getUserId(), false);

                } else {//请求失败
                    FcToastUtils.show(responseNoData.Message);
                }
            } else {
                FcToastUtils.show(R.string.friendscircle_attention_user_cancel_fail);
            }
        }, throwable -> FcToastUtils.show(R.string.friendscircle_attention_user_cancel_fail));
    }

}



