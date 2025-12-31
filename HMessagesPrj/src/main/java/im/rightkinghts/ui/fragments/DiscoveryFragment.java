package im.rightkinghts.ui.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONObject;
import com.bjz.comm.net.utils.RxHelper;
import com.blankj.utilcode.util.ScreenUtils;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC2;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.ChannelCreateActivity;
import im.rightkinghts.ui.ProxyListActivity;
import im.rightkinghts.ui.WebviewActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.ShadowSectionCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.banner.Banner;
import im.rightkinghts.ui.components.banner.adapter.BannerAdapter;
import im.rightkinghts.ui.components.banner.indicator.RectangleIndicator;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hcells.IndexTextCell;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.chats.CreateGroupActivity;
import im.rightkinghts.ui.hui.chats.NewChatActivity;
import im.rightkinghts.ui.hui.chats.StartChatActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsActivity;
import im.rightkinghts.ui.hui.discovery.ActionIntroActivity;
import im.rightkinghts.ui.hui.discovery.NearPersonAndGroupActivity;
import im.rightkinghts.ui.hui.discovery.QrScanActivity;
import im.rightkinghts.ui.hui.discoveryweb.DiscoveryJumpToPage;
import im.rightkinghts.ui.hui.friendscircle.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.FriendsCircleActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcAlbumActivity;
import im.rightkinghts.ui.hui.hotGroup.HotGroupRecommendActivity;
import im.rightkinghts.ui.hviews.sliding.SlidingLayout;

/**
 * Copyright (C), 2019,
 *
 * @author : J
 * @create-date: 2019/9/26 21:15
 * @description: 发现界面
 */
public class DiscoveryFragment extends BaseFmts implements Constants {

    private onRefreshMainInterface mainInterface;

    public DiscoveryFragment(onRefreshMainInterface mainInterface){
        this.mainInterface = mainInterface;
    }
    private static final String TAG = "DiscoveryFragment";

    private RecyclerListView listView;
    private ListAdapter listAdapter;
    private boolean hasGps;

    private int startSectionRow = -1;
    //轮播图
    private int bannerStartRow = -1;
    private int bannerRow = -1;
    private int bannerEndRow = -1;
    //朋友圈
    private int friendsHubRow = -1;
    private int friendsHubEmptyRow = -1;
    //扫描二维码
    private int scanRow = -1;
    //附近的人
    private int nearbyRow = -1;
    private int nearbyEmptyRow = -1;
    //游戏中心
    private int gameCenterRow = -1;
    private int gameCenterEmptyRow = -1;
    //小程序
    private int miniProgramRow = -1;
    private int lastSectionRow = -1;
    //我的相册
    private int album = -1;
    private int albumEmptyRow = -1;
    //热群推荐
    private int recommendChannel = -1;
    private int recommendChannelEmptyRow = -1;
    //recyclerView的itemCount
    private int rowCount;

    private int extraDataStartRow = -1;
    private int extraDataEndRow = -1;

    private int extraDataReqToken;

    private Delegate delegate;
    private final static int refresh = 5;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            hasGps = ApplicationLoader.applicationContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS);
        } catch (Throwable e) {
            hasGps = false;
        }
        updateRow();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        FrameLayout frameLayout = new FrameLayout(context);
        fragmentView = frameLayout;
        actionBar = createActionBar();
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("Discovery", R.string.Discovery));
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(refresh, "刷新");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == refresh){
                    if (mainInterface != null){
                        mainInterface.onRefreshMain();
                    }
                }
            }
        });

        frameLayout.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        SlidingLayout root = new SlidingLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        frameLayout.addView(root, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView = new RecyclerListView(context);
        listView.setClipToPadding(false);
        listView.setClipChildren(false);
        listView.setVerticalScrollBarEnabled(false);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        root.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        View headerShadow = new View(context);
        headerShadow.setBackground(getResources().getDrawable(R.drawable.header_shadow).mutate());
        frameLayout.addView(headerShadow, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, 1));

        listAdapter = new ListAdapter(context);
        listView.setAdapter(listAdapter);

        listView.setOnItemClickListener((view, position) -> {
            if (position == nearbyRow && hasGps) {
                if (Build.VERSION.SDK_INT >= 23) {
                    Activity activity = getParentActivity();
                    if (activity != null) {
                        if (activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                            presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_NEARBY_LOCATION_ACCESS));
                            return;
                        }
                    }
                }
                boolean enabled = true;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    LocationManager lm = (LocationManager) ApplicationLoader.applicationContext.getSystemService(Context.LOCATION_SERVICE);
                    enabled = lm.isLocationEnabled();
                } else if (Build.VERSION.SDK_INT >= 19) {
                    try {
                        int mode = Settings.Secure.getInt(ApplicationLoader.applicationContext.getContentResolver(), Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF);
                        enabled = (mode != Settings.Secure.LOCATION_MODE_OFF);
                    } catch (Throwable e) {
                        FileLog.e(e);
                    }
                    //presentFragment(new PeopleNearbyActivity());
                    presentFragment(new NearPersonAndGroupActivity());
                } else if (position == miniProgramRow) {
                } else if (position == scanRow) {
                    presentFragment(new QrScanActivity());

                } else if ((Integer) view.getTag() == position) {//分割线

                } else {
                    ToastUtils.show(R.string.NotSupport);
                }


                if (!enabled) {
                    presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_NEARBY_LOCATION_ENABLED));
                    return;
                }
                presentFragment(new NearPersonAndGroupActivity());
            } else if (position == miniProgramRow) {
            } else if (position == friendsHubRow) {
                presentFragment(new FriendsCircleActivity());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.userFriendsCircleUpdate);
            } else if (position == gameCenterRow) {
//                presentFragment(new MiniGamePageHomeActivity());
            } else if (position == scanRow) {
                presentFragment(new QrScanActivity());
            } else if (position == album) {
                //跳转到我的相册
                presentFragment(new FcAlbumActivity());
//            }
//            else if ((Integer) view.getTag() == position) {//分割线
            }
            //热群推荐
            else if (position == recommendChannel) {
                if (getUserConfig().isClientActivated()) {
                    presentFragment(new HotGroupRecommendActivity());
                }
            }
            //动态配置
            else if (extraDataStartRow != -1 && position > extraDataStartRow && position < extraDataEndRow) {
                final int cpo = position - extraDataStartRow - 1;
                if (delegate != null && delegate.getDiscoveryPageData() != null) {
                    if (BuildVars.ENABLE_SHOW_MINI_PROGRAM_VERIFICATION_CODE) {
                        showInputDialog(cpo);
                    }else {
                        gotoDiscoveryJumpToPage(cpo);
                    }

                }
            } else if (view instanceof ShadowSectionCell /*(Integer) view.getTag() == position*/) {//分割线

            } else {
                ToastUtils.show(R.string.NotSupport);
            }
        });
        return fragmentView;
    }

    private void gotoDiscoveryJumpToPage(int cpo) {
        if (cpo >= 0 && cpo < delegate.getDiscoveryPageData().getS().size()) {
            TLRPC2.TL_DiscoveryPageSetting_SM s = delegate.getDiscoveryPageData().getS().get(cpo);
            if (s == null) return;
            if (TextUtils.isEmpty(s.getUrl())) {
                getExtraDataLoginUrl(s);
            } else {
                if (!TextUtils.isEmpty(s.getUrl()) && (s.getUrl().startsWith("http:") || s.getUrl().startsWith("https:"))) {
                    presentFragment(DiscoveryJumpToPage.toPage(s.getTitle(), s.getUrl()));
                } else {
                    ToastUtils.show(R.string.CancelLinkExpired);
                }
            }
        }
    }

    EditText editText;
    //显示一个带输入框的弹窗
    private void showInputDialog(int cpo) {
        /*@setView 装入一个EditView
         */
        editText = new EditText(context);
        editText.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundGrayText));
        editText.setInputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        AlertDialog.Builder inputDialog = new AlertDialog.Builder(context);
        inputDialog.setTitle("输入小程序码").setView(editText);
        inputDialog.setNegativeButton("取消",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
//                        gotoDiscoveryJumpToPage(cpo);
                    }
                });
        inputDialog.setPositiveButton("确定",null);
        AlertDialog dialog = inputDialog.create();
        if (dialog != null) {
            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
        }
        dialog.show();

        //拿到按钮并判断是否是POSITIVEBUTTON，然后我们自己实现监听
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input = editText.getText().toString();
                if (input.equals("")) {
                    Toast.makeText(context, "内容不能为空！" + input, Toast.LENGTH_LONG).show();
                    return;
                } else {
                    TL_paymentTrans(dialog,cpo);
                }
            }
        });
    }
    private im.rightkinghts.ui.actionbar.AlertDialog progressDialog;
    private void needShowProgress() {
        progressDialog = new im.rightkinghts.ui.actionbar.AlertDialog(context, 3);
        progressDialog.setCanCancel(true);
        progressDialog.show();
    }

    private void TL_paymentTrans(AlertDialog dialog,int cpo){
        TLRPC2.TL_DiscoveryPageSetting_SM s = delegate.getDiscoveryPageData().getS().get(cpo);
        if (s == null) return;
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.TL_paymentTrans();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("businessKey", "check_communication_code");
        jsonObject.put("tag", BuildVars.COMPANY_TAG);
        jsonObject.put("link", s.getUrl());
        jsonObject.put("code", editText.getText().toString().trim());
        req.data.data = jsonObject.toJSONString();
        needShowProgress();
        Log.e("debug", "request===" + jsonObject.toJSONString());
        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(UserConfig.selectedAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                Log.e("debug", "password_setting response===" + JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));

                progressDialog.dismiss();
                JSONObject data = (JSONObject) JSONObject.parse(JSONObject.toJSONString(((TLRPCWallet.TL_paymentTransResult) response).data));
                JSONObject resp = (JSONObject) JSONObject.parse(data.getString("data"));
                //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码
                if (resp.getInteger("code") == 0) {
                    //让AlertDialog消失
                    dialog.cancel();
                    gotoDiscoveryJumpToPage(cpo);
                } else if (resp.getInteger("code") == 400) {
                    ToastUtils.show("验证码错误");
                } else {
                    ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error) +resp.getString("codeMsg") );
                }
            } else {
                progressDialog.dismiss();
                ToastUtils.show(LocaleController.getString("text_system_error", R.string.text_system_error)+error.text);
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
    }

    private void updateRow() {
        rowCount = 0;
//        startSectionRow = rowCount++;

        bannerStartRow = rowCount++;
        if (delegate != null && delegate.getDiscoveryPageData() != null && delegate.getDiscoveryPageData().getG().size() > 0) {
            bannerRow = rowCount++;
            bannerEndRow = rowCount++;
        }
//        friendsHubRow = rowCount++;
//        friendsHubEmptyRow = rowCount++;

//        recommendChannel = rowCount++;
//        recommendChannelEmptyRow = rowCount++;

        scanRow = rowCount++;

        if (delegate != null && delegate.getDiscoveryPageData() != null && delegate.getDiscoveryPageData().getS().size() > 0) {
            extraDataStartRow = rowCount++;
            rowCount += delegate.getDiscoveryPageData().getS().size();
            extraDataEndRow = rowCount++;
        }
//        if (hasGps) {
//            nearbyRow = rowCount++;
//        }
//        nearbyEmptyRow = rowCount++;

//        gameCenterRow = rowCount++;
//        gameCenterEmptyRow = rowCount++;
//        miniProgramRow = rowCount++;

//        album = rowCount++;
//        albumEmptyRow = rowCount++;

        lastSectionRow = rowCount++;
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    /**
     * 获取额外数据链接
     */
    private void getExtraDataLoginUrl(TLRPC2.TL_DiscoveryPageSetting_SM s) {
        if (s == null || TextUtils.isEmpty(s.getTitle()) || extraDataReqToken != 0) return;
        TLRPC2.TL_GetLoginUrl req = new TLRPC2.TL_GetLoginUrl();
        req.app_code = s.getTitle();
        extraDataReqToken = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLRPC2.TL_LoginUrlInfo) {
                TLRPC2.TL_LoginUrlInfo res = (TLRPC2.TL_LoginUrlInfo) response;
                String url = res.url;
                if (!TextUtils.isEmpty(url) && (url.startsWith("http:") || url.startsWith("https:"))) {
                    presentFragment(DiscoveryJumpToPage.toPage(s.getTitle(), url));
                } else {
                    ToastUtils.show(R.string.CancelLinkExpired);
                }
            } else {
                ToastUtils.show(R.string.FailedToGetLink);
                FileLog.e("DiscoveryFragment getExtraDataLoginUrl error: " + (error != null ? "errCode:" + error.code + ", errText:" + error.text : "error is null"));
            }
            extraDataReqToken = 0;
        }));
    }

    public void setDelegate(Delegate delegate) {
        this.delegate = delegate;
    }

    @Override
    public void onResume() {
        super.onResume();
        /*getBannerData();*/
    }

    @Override
    public void onDestroy() {
        RxHelper.getInstance().unSubscribeTask(getClass().getSimpleName());
        if (extraDataReqToken != 0) {
            getConnectionsManager().cancelRequest(extraDataReqToken, false);
            extraDataReqToken = 0;
        }
        super.onDestroy();
    }


    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    if (position == friendsHubRow) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("FriendHub", R.string.FriendHub), R.drawable.fmt_discoveryv2_friends_hub, R.mipmap.icon_arrow_right, false);
                        /*friendsCricleView = (IndexTextCell) holder.itemView;
                        if (itemFcUser != null) {
                            friendsCricleView.setShowPointView(itemFcUser, true);
                        }*/
                    } else if (position == scanRow) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("Scan", R.string.Scan), R.drawable.fmt_discoveryv2_scan, R.mipmap.icon_arrow_right, false);
                    } else if (position == nearbyRow) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("PeopleNearby", R.string.PeopleNearby), R.drawable.fmt_discoveryv2_nearby, R.mipmap.icon_arrow_right, false);
                    } else if (position == miniProgramRow) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("MiniProgram", R.string.MiniProgram), R.mipmap.fmt_discovery_mini_program, R.mipmap.icon_arrow_right, false);
                    } else if (position == gameCenterRow) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("GameCenter", R.string.GameCenter), R.mipmap.fmt_discovery_games, R.mipmap.icon_arrow_right, false);
                    } else if (position == album) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("MyAlbum", R.string.MyAlbum), R.drawable.fmt_discoveryv2_album, R.mipmap.icon_arrow_right, false);
                    } else if (position == recommendChannel) {
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("HotChannelRecommend", R.string.HotChannelRecommend), R.mipmap.ic_fire, R.mipmap.icon_arrow_right, false);
                    } else if (position > extraDataStartRow && position < extraDataEndRow) {
                        final int cpo = position - extraDataStartRow - 1;
                        if (delegate != null && delegate.getDiscoveryPageData() != null) {
                            if (cpo >= 0 && cpo < delegate.getDiscoveryPageData().getS().size()) {
                                try {
                                    TLRPC2.TL_DiscoveryPageSetting_SM item = delegate.getDiscoveryPageData().getS().get(cpo);
                                    ((IndexTextCell) holder.itemView).setTextAndIcon(item.getTitle(), item.getLogo(), AndroidUtilities.dp(7), 0, cpo == extraDataEndRow - 1);
                                } catch (Exception ignore) {
                                }
                            }
                        }
                    }
                    break;
                }
                case 1: {
//                    View sectionCell = holder.itemView;
//                    sectionCell.setTag(position);
//                    Drawable drawable;
//                    if (position == lastSectionRow) {
//                        drawable = Theme.getThemedDrawable(mContext, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow);
//                    } else {
//                        drawable = Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow);
//                    }
//                    CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray)), drawable);
//                    combinedDrawable.setFullsize(true);
//                    sectionCell.setBackgroundDrawable(combinedDrawable);
                    View view = new View(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(10));
                    view.setLayoutParams(layoutParams);
                    break;
                }
                case 3: {
                    View view = new View(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(15));
                    view.setLayoutParams(layoutParams);
                    break;
                }
                case 2: {
                    Banner<TLRPC2.TL_DiscoveryPageSetting_GM, BannerAdapter<TLRPC2.TL_DiscoveryPageSetting_GM, PageHolder>> banner = (Banner<TLRPC2.TL_DiscoveryPageSetting_GM, BannerAdapter<TLRPC2.TL_DiscoveryPageSetting_GM, PageHolder>>) holder.itemView;
                    BannerAdapter<TLRPC2.TL_DiscoveryPageSetting_GM, PageHolder> adapter = banner.getAdapter();
                    if (banner.getAdapter() == null) {
                        adapter = new BannerAdapter<TLRPC2.TL_DiscoveryPageSetting_GM, PageHolder>(null) {
                            @Override
                            public PageHolder onCreateHolder(ViewGroup parent, int viewType) {
                                ImageView iv = new ImageView(getParentActivity());
                                iv.setScaleType(ImageView.ScaleType.FIT_XY);
                                RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
//                                lp.leftMargin = AndroidUtilities.dp(15);
//                                lp.rightMargin = AndroidUtilities.dp(15);
                                iv.setLayoutParams(lp);
                                return new PageHolder(iv);
                            }

                            @Override
                            public void onBindView(PageHolder holder, TLRPC2.TL_DiscoveryPageSetting_GM data, int position, int size) {
                                ImageView iv = (ImageView) holder.itemView;
                                GlideUtils.getInstance().load(data.getPic(), iv.getContext(), iv, R.mipmap.banner_discovery1);
                            }
                        };
                        banner.setAdapter(adapter);
                    }
                    banner.setOnBannerListener((data, position1) -> presentFragment(new WebviewActivity(data.getUrl(), null)));
                    if (delegate != null && delegate.getDiscoveryPageData() != null) {
                        adapter.setDatas(delegate.getDiscoveryPageData().getG());
                    }
                    adapter.notifyDataSetChanged();
                    break;
                }
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == friendsHubRow || position == scanRow || position == nearbyRow ||
                    position == gameCenterRow || position == miniProgramRow || position == album
                    || position == recommendChannel || (extraDataStartRow > 0 && position > extraDataStartRow && position < extraDataEndRow);
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == 1 || viewType == 3) {
                view = viewType == 1 ? new ShadowSectionCell(mContext) : new ShadowSectionCell(mContext, 15);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            } else if (viewType == 2) {
                Banner banner = new Banner<>(getContext());
                banner.setBannerRound(AndroidUtilities.dp(10));
                banner.setLoopTime(6000);
                int padding = AndroidUtilities.dp(2);
                RectangleIndicator indicator = new RectangleIndicator(getContext());
                indicator.setPadding(padding, padding, padding, padding);
                indicator.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.alphaColor(0.5f, 0xffffffff)));
                banner.setIndicator(indicator)
                        .setIndicatorNormalWidth(AndroidUtilities.dp(6))
                        .setIndicatorHeight(AndroidUtilities.dp(6))
                        .setIndicatorSpace(AndroidUtilities.dp(5))
                        .setIndicatorSelectedWidth(AndroidUtilities.dp(15))
                        .setIndicatorRadius(AndroidUtilities.dp(6))
                        .setIndicatorSelectedColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton))
                        .setIndicatorNormalColor(0xffffffff);
                int h = (int) (((float) ScreenUtils.getScreenWidth() - (float) AndroidUtilities.dp(30)) / (690f / 200f));
                RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
                lp.leftMargin = AndroidUtilities.dp(15);
                lp.rightMargin = AndroidUtilities.dp(15);
                banner.setLayoutParams(lp);
                banner.setClipToPadding(false);
                banner.setClipChildren(false);
                view = banner;
            } else {
                view = new IndexTextCell(mContext);
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            if (position == friendsHubEmptyRow || position == nearbyEmptyRow || position == gameCenterEmptyRow
                    || position == lastSectionRow || position == startSectionRow || position == albumEmptyRow
                    || position == recommendChannelEmptyRow || position == extraDataStartRow || position == extraDataEndRow) {
                return 1;
            } else if (position == bannerRow) {
                return 2;
            } else if (position == bannerStartRow || position == bannerEndRow) {
                return 3;
            } else {
                return 0;
            }
        }
    }


    public interface Delegate {
        TLRPC2.TL_DiscoveryPageSetting getDiscoveryPageData();
    }
}
