package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespTopicBean;
import com.bjz.comm.net.bean.RespTopicTypeBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.utils.RxHelper;
import com.blankj.utilcode.util.SpanUtils;

import java.util.HashMap;
import java.util.List;

import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import io.reactivex.Observable;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/9/18 11:25
 * @last-modify-date: 2020/9/18 11:25
 * @description: 话题界面
 */
public class AddTopicFragment extends BaseFmts {

    private static final String TAG = "AddTopicFragment";
    private RecyclerListView listView;
    private MyAdapter myAdapter;
    private GridLayoutManager gridLayoutManager;
    private final String TOPICTYPEID = "TOPICTYPEID";
    private long TopicTypeID;
    private String TopicName = "";
    //    key 用 ID+TypeID;
    private HashMap<String, RespTopicBean.Item> cacheSelectedHashmap;

    private List<RespTopicBean.Item> respTopicBeans;
    private FrameLayout frame_container;


    public AddTopicFragment(RespTopicTypeBean TopicTypes, HashMap<String, RespTopicBean.Item> cacheSelectedHashmap) {
        this.cacheSelectedHashmap = cacheSelectedHashmap;
        Bundle args = new Bundle();
        args.putLong(TOPICTYPEID, TopicTypes.TopicTypeID);
        setArguments(args);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TopicTypeID = getArguments().getLong(TOPICTYPEID);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentView = inflater.inflate(R.layout.fragment_fc_add_topic, null);
        frame_container = fragmentView.findViewById(R.id.frame_container);
        listView = fragmentView.findViewById(R.id.listview);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        listView.setLayoutManager(gridLayoutManager = new GridLayoutManager(context, 2));
        listView.setAdapter(myAdapter = new MyAdapter(context));
        myAdapter.emptyAttachView(frame_container);
        myAdapter.showLoading();
        listView.setOnItemClickListener((view, position) -> {
            RespTopicBean.Item selectedtopic = respTopicBeans.get(position);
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
        });
        return fragmentView;
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        getTopics(0);
    }

    @Override
    protected void onVisible() {
        super.onVisible();
    }


    private class MyAdapter extends PageSelectionAdapter<RespTopicBean.Item, PageHolder> {

        public MyAdapter(Context context) {
            super(context);
        }

        @NonNull
        @Override
        public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_fc_topic, parent, false);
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
//          最后两个数据设置bottomMargin ，总条数是单双？ 单 只设置一个 双 设置两个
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
                if (Theme.getCurrentTheme().isLight()) {
                    holder.itemView.setBackground(DrawableUtils.createLayerDrawable(context.getResources().getColor(R.color.color_F0FCFF), context.getResources().getColor(R.color.color_2ECEFD), 0));
                } else {
                    holder.itemView.setBackground(DrawableUtils.createLayerDrawable(AndroidUtilities.alphaColor(0.1f, 0xffF0FCFF), context.getResources().getColor(R.color.color_2ECEFD), 0));
//                    holder.itemView.setBackground(DrawableUtils.createLayerDrawable(
//                            AndroidUtilities.alphaColor(0.1f, Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)),
//                            context.getResources().getColor(R.color.color_2ECEFD), 0));
                }
            }

            MryTextView tv_title = holder.itemView.findViewById(R.id.tv_title);
            MryTextView tv_subtitle = holder.itemView.findViewById(R.id.tv_subtitle);
            MryTextView tv_tag = holder.itemView.findViewById(R.id.tv_tag);

            tv_subtitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            tv_tag.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));

            SpanUtils.with(tv_title)
                    .append("#")
                    .setForegroundColor(0xff2ECEFD)
                    .append(item.TopicName)
                    .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                    .create();

            tv_subtitle.setText(item.Subtitle);

            if (item.Tag == 1) {
                tv_tag.setText(LocaleController.getString("fc_new", R.string.fc_new));
                tv_tag.setBackground(DrawableUtils.getGradientDrawable(new float[]{AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0}
                        , context.getResources().getColor(R.color.color_FFFD8A94), context.getResources().getColor(R.color.color_FFFD6FCB)));
            } else if (item.Tag == 2) {
                tv_tag.setText(LocaleController.getString("fc_recommend", R.string.fc_recommend));
                tv_tag.setBackground(DrawableUtils.getGradientDrawable(new float[]{AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0}
                        , context.getResources().getColor(R.color.color_FF50F7FD), context.getResources().getColor(R.color.color_FF2ED2FE)));
            } else {
                tv_tag.setVisibility(View.GONE);
            }
        }
    }

    private void getTopics(int pageNo) {
        Observable<BResponse<RespTopicBean>> observable = ApiFactory.getInstance().getApiMomentForum().getFcTopic(TopicTypeID, TopicName, pageNo * Constants.PAGE_SIZE, Constants.PAGE_SIZE);
        RxHelper.getInstance().sendRequest(TAG, observable, response -> {
            if (response != null && response.isState()) {
                if (response.Data != null) {
                    respTopicBeans = response.Data.getTopics();
                    myAdapter.addData(respTopicBeans);
                } else {
                    myAdapter.showEmpty();
                }
            }
        }, throwable -> {
            myAdapter.showError(LocaleController.getString("request_fialed", R.string.fc_request_fialed));
        });
    }

    public void setselectedItemCount(HashMap<String, RespTopicBean.Item> cacheSelectedHashmap) {
        this.cacheSelectedHashmap = cacheSelectedHashmap;
        if (myAdapter != null) {
            myAdapter.notifyDataSetChanged();
        }
    }

}
