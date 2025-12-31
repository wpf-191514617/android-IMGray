package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Html;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespTopicBean;
import com.bjz.comm.net.bean.RespTopicTypeBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.utils.RxHelper;
import com.tablayout.SlidingTabLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import io.reactivex.Observable;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.decoration.TopDecorationWithSearch;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/9/18 10:43
 * @last-modify-date: 2020/9/18 10:43
 * @description: 添加话题界面
 */
public class AddTopicActivity extends CommFcActivity implements NotificationCenter.NotificationCenterDelegate {

    private static final String TAG = "AddTopicActivity";
    private MrySearchView searchView;
    private FrameLayout fl_search_container;
    private RecyclerListView listView;
    private MysearchAdapter mysearchAdapter;

    private FrameLayout fl_search_cover;
    private FrameLayout container;

    private SlidingTabLayout tabLayout;
    private LinearLayout content_container;

    private ViewPager vp_container;
    private MryEmptyView emptyViewDialog;

    private List<AddTopicFragment> addTopicFragmentList;
    private AddTopicAdapter addTopicAdapter;

    private List<RespTopicTypeBean> topicTypes;
    private boolean searchWas;
    private boolean searching;

    //    保存已经选中的条目
    private HashMap<String, RespTopicBean.Item> cacheSelectedHashmap;

    private String query;
    private List<RespTopicBean.Item> respTopicBeans;
    //  搜索的时候传入0
    private long TopicTypeID = 0;

    public AddTopicActivity(HashMap<String, RespTopicBean.Item> cacheSelectedHashmap) {

        if (null == cacheSelectedHashmap) {

            this.cacheSelectedHashmap = new HashMap<>();

        } else {
            this.cacheSelectedHashmap = cacheSelectedHashmap;
        }
    }

    @Override
    public boolean onFragmentCreate() {
//         关闭滑动返回
        swipeBackEnabled = false;
        addTopicFragmentList = new ArrayList<>();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.selectedTopicSuccess);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.selectedTopicSuccess);
    }


    @Override
    public void didReceivedNotification(int id, int account, Object... args) {

        notifyTopicSelectChanged();

    }


    @Override
    protected int getLayoutRes() {

        return R.layout.activity_add_topic;
    }

    @Override
    protected void initView() {

        initActionBar();
        initEmptyView();
        initTablayoutAndViewPagber();
        initSearchView();
        initListView();

    }

    private void initEmptyView() {
        emptyViewDialog = new MryEmptyView(getParentActivity());
        emptyViewDialog.setEmptyResId(R.mipmap.img_empty_default);
        emptyViewDialog.setErrorResId(R.mipmap.img_empty_default);
        emptyViewDialog.attach(this);
        emptyViewDialog.setOnEmptyClickListener(isEmptyButton -> {
            if (null != emptyViewDialog) emptyViewDialog.showLoading();
            getFcTopicList();
            return false;
        });
        emptyViewDialog.showLoading();

    }

    private void initTablayoutAndViewPagber() {

        tabLayout = fragmentView.findViewById(R.id.tabLayout);
        vp_container = fragmentView.findViewById(R.id.vp_container);
        tabLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tabLayout.setTextSelectColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tabLayout.setTextUnselectColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        vp_container.setAdapter(addTopicAdapter = new AddTopicAdapter(mContext, getParentActivity().getSupportFragmentManager()));
        tabLayout.setViewPager(vp_container);

    }

    private void initActionBar() {

        actionBar.setAllowOverlayTitle(true);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("addtopic", R.string.addtopic));
        actionBar.setDelegate(visible -> actionBar.getBackButton().setVisibility(visible ? View.VISIBLE : View.GONE));
//        确定按钮
        MryTextView mryTextView = new MryTextView(mContext);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{mContext.getResources().getColor(R.color.color_87DFFA), mContext.getResources().getColor(R.color.color_2ECEFD)});

        mryTextView.setText(LocaleController.getString("sure", R.string.sure));
        mryTextView.setTextSize(13);
        mryTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        mryTextView.setGravity(Gravity.CENTER);
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(50));
        gradientDrawable.setShape(GradientDrawable.RECTANGLE);
        mryTextView.setBackground(gradientDrawable);
        FrameLayout.LayoutParams layoutParams = LayoutHelper.createFrame(63, 30);
        layoutParams.rightMargin = AndroidUtilities.dp(15);
        layoutParams.topMargin = AndroidUtilities.dp(6);
        actionBar.createMenu().addItemView(1, mryTextView, layoutParams);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {

                if (id == -1 || id == 1) {

                    getAccountInstance().getNotificationCenter().getInstance(currentAccount).postNotificationName(NotificationCenter.selectedTopicSuccessToPublish, cacheSelectedHashmap);
                    finishFragment();
                }
            }
        });

    }

    private void initListView() {

        container = fragmentView.findViewById(R.id.container);
        content_container = fragmentView.findViewById(R.id.content_container);
        listView = fragmentView.findViewById(R.id.listView);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        listView.setLayoutManager(new GridLayoutManager(mContext, 2));
        listView.addItemDecoration(new TopDecorationWithSearch(60, true));
        mysearchAdapter = new MysearchAdapter(mContext);
        listView.setAdapter(mysearchAdapter);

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
        listView.setOnItemClickListener((view, position) -> {
            RespTopicBean.Item selectedtopic = mysearchAdapter.getData().get(position);
            String key = selectedtopic.ID + "" + selectedtopic.TypeID;
            if (null == cacheSelectedHashmap.get(key)) {

                if (cacheSelectedHashmap.size() >= 3) {
                    FcToastUtils.show(LocaleController.getString("selcetthreetopic", R.string.selcetthreetopic));
                } else {
                    cacheSelectedHashmap.put(key, selectedtopic);

                    getAccountInstance().getNotificationCenter().getInstance(currentAccount).postNotificationName(NotificationCenter.selectedTopicSuccess);
                }
            } else {
                cacheSelectedHashmap.remove(key);
                getAccountInstance().getNotificationCenter().getInstance(currentAccount).postNotificationName(NotificationCenter.selectedTopicSuccess);
            }
            mysearchAdapter.notifyDataSetChanged();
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
        searchView.setHintText(LocaleController.getString("searchTopic", R.string.searchTopic));
        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
            @Override
            public void onStart(boolean focus) {
                if (focus) {

                    hideTitle(fragmentView);
                    fl_search_container.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    fl_search_cover.setVisibility(View.VISIBLE);

                } else {
                    if (actionBar.getVisibility() == View.INVISIBLE) {
                        showTitle(fragmentView);
                    }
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
                listView.setAdapter(mysearchAdapter);
                mysearchAdapter.notifyDataSetChanged();
                return true;
            }

            @Override
            public void onSearchCollapse() {

                searching = false;
                searchWas = false;
                listView.setVisibility(View.GONE);
                content_container.setVisibility(View.VISIBLE);
            }

            @Override
            public void onTextChange(String text) {

                if (mysearchAdapter == null) {
                    return;
                }
                query = text;
                if (text.length() != 0) {
                    searchWas = true;
                    dosearchtopic();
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

        getFcTopicList();
    }


    private class MysearchAdapter extends PageSelectionAdapter<RespTopicBean.Item, PageHolder> {


        public MysearchAdapter(Context context) {
            super(context);

        }

        @NonNull
        @Override
        public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {

            View view = LayoutInflater.from(mContext).inflate(R.layout.item_fc_topic, parent, false);

            return new PageHolder(view);
        }


        @Override
        public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull RespTopicBean.Item item) {

            RecyclerListView.LayoutParams layoutParams = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70));

            if (position % 2 == 0) {
                layoutParams.topMargin = AndroidUtilities.dp(15);
                layoutParams.leftMargin = AndroidUtilities.dp(15);
                layoutParams.rightMargin = AndroidUtilities.dp(10);
            } else {
                layoutParams.rightMargin = AndroidUtilities.dp(15);
                layoutParams.topMargin = AndroidUtilities.dp(15);
            }

            if (getItemCount() % 2 == 0) {
                if (position == getItemCount() - 1 || position == getItemCount() - 2) {
                    layoutParams.bottomMargin = AndroidUtilities.dp(15);
                }
            } else {
                if (position == getItemCount() - 1) {
                    layoutParams.bottomMargin = AndroidUtilities.dp(15);
                }

            }

            holder.itemView.setLayoutParams(layoutParams);

            if (null == cacheSelectedHashmap.get(item.ID + "" + item.TypeID)) {

                holder.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

            } else {

                holder.itemView.setBackground(DrawableUtils.createLayerDrawable(mContext.getResources().getColor(R.color.color_F0FCFF), mContext.getResources().getColor(R.color.color_2ECEFD), 0));
            }

            MryTextView tv_title = holder.itemView.findViewById(R.id.tv_title);
            MryTextView tv_subtitle = holder.itemView.findViewById(R.id.tv_subtitle);
            MryTextView tv_tag = holder.itemView.findViewById(R.id.tv_tag);


            tv_title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            tv_subtitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            tv_tag.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));

            tv_title.setText(Html.fromHtml(String.format(LocaleController.getString("topictitle", R.string.topictitle), item.TopicName)));

            tv_subtitle.setText(item.Subtitle);

            if (item.Tag == 1) {
                tv_tag.setText(LocaleController.getString("fc_new", R.string.fc_new));
                tv_tag.setBackground(DrawableUtils.getGradientDrawable(new float[]{AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0}
                        , mContext.getResources().getColor(R.color.color_FFFD8A94), mContext.getResources().getColor(R.color.color_FFFD6FCB)));
            } else if (item.Tag == 2) {
                tv_tag.setText(LocaleController.getString("fc_recommend", R.string.fc_recommend));
                tv_tag.setBackground(DrawableUtils.getGradientDrawable(new float[]{AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0}
                        , mContext.getResources().getColor(R.color.color_FF50F7FD), mContext.getResources().getColor(R.color.color_FF2ED2FE)));
            } else {
                tv_tag.setVisibility(View.GONE);
            }
        }

        @Override
        public void loadData(int page) {
            super.loadData(page);
            getTopics(page);
        }
    }


    /**
     * 搜索
     */
    private void dosearchtopic() {

        content_container.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
        fl_search_cover.setVisibility(View.GONE);
        mysearchAdapter.notifyDataSetChanged();
        getTopics(0);
    }


    /**
     * 获取添加话题类型
     */
    protected void getFcTopicList() {
        Observable<BResponse<ArrayList<RespTopicTypeBean>>> observable = ApiFactory.getInstance().getApiMomentForum().getFcTopicList();
        RxHelper.getInstance().sendRequest(TAG, observable, responseData -> {
            if (responseData != null) {
                if (responseData.isState() && responseData.Data != null) { //请求成功
                    topicTypes = responseData.Data;
                    for (RespTopicTypeBean topicTypes : topicTypes) {
                        addTopicFragmentList.add(new AddTopicFragment(topicTypes, cacheSelectedHashmap));
                    }
                    emptyViewDialog.showContent();
                    //有fragment才进行刷新
                    if (addTopicFragmentList.size() > 0) {
                        addTopicAdapter.notifyDataSetChanged();
                        tabLayout.notifyDataSetChanged();
                    }
                } else {
                    //请求失败
                    emptyViewDialog.showEmpty();
                    FcToastUtils.show(responseData.Message);
                }
            } else {
                emptyViewDialog.showError(LocaleController.getString("fc_request_fialed", R.string.fc_request_fialed));
                FcToastUtils.show("请求失败");
            }
        }, throwable -> emptyViewDialog.showError(LocaleController.getString("fc_request_fialed", R.string.fc_request_fialed)));
    }


    private class AddTopicAdapter extends FragmentStatePagerAdapter {

        private Context mContext;

        public AddTopicAdapter(Context context, FragmentManager fm) {
            super(fm);
            this.mContext = context;
        }

        @Override
        public Fragment getItem(int position) {

            return addTopicFragmentList.get(position) == null ? null : addTopicFragmentList.get(position);
        }

        @Override
        public int getCount() {

            return (topicTypes == null) ? 0 : topicTypes.size();
        }

        @Override
        public CharSequence getPageTitle(int position) {

            return (topicTypes == null) ? "" : topicTypes.get(position).TopicTypeName;

        }
    }

    private void notifyTopicSelectChanged() {

        for (AddTopicFragment fragment : addTopicFragmentList) {
            fragment.setselectedItemCount(cacheSelectedHashmap);
        }
    }


    private void getTopics(int pageNo) {
        Observable<BResponse<RespTopicBean>> observable = ApiFactory.getInstance().getApiMomentForum().getFcTopic(TopicTypeID, query, pageNo * Constants.PAGE_SIZE, Constants.PAGE_SIZE);
        RxHelper.getInstance().sendRequest(TAG, observable, response -> {
            if (response != null && response.isState()) {
                if (response.Data != null) {
                    respTopicBeans = response.Data.getTopics();
                    mysearchAdapter.addData(respTopicBeans);
                } else {
                    mysearchAdapter.showEmpty();
                }
            } else {
                mysearchAdapter.showError(LocaleController.getString("request_fialed", R.string.fc_request_fialed));
            }

        }, throwable -> {
            mysearchAdapter.showError(LocaleController.getString("request_fialed", R.string.fc_request_fialed));
        });
    }

    @Override
    public boolean onBackPressed() {

        getAccountInstance().getNotificationCenter().getInstance(currentAccount).postNotificationName(NotificationCenter.selectedTopicSuccessToPublish, cacheSelectedHashmap);
        return super.onBackPressed();
    }
}
