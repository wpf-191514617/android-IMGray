package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.media.ThumbnailUtils;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcEntitysBean;
import com.bjz.comm.net.bean.FcMediaBean;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespTopicBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.premission.PermissionManager;
import com.bjz.comm.net.premission.observer.PermissionObserver;
import com.bjz.comm.net.utils.AppPreferenceUtil;
import com.bjz.comm.net.utils.RxHelper;
import com.blankj.utilcode.util.SizeUtils;
import com.google.android.exoplayer2.util.Log;
import com.google.gson.Gson;
import com.socks.library.KLog;
import com.zhy.http.okhttp.OkHttpUtils;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.PublishMenuAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method.MethodContext;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.AtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.FlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagFlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.publishFriendCirclerecycleview.AddPictureRecyclerView;
import im.rightkinghts.ui.hui.friendscircle_v1.view.publishFriendCirclerecycleview.AddPictureTouchAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.publishFriendCirclerecycleview.BottomDeleteDragListener;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryRoundButtonDrawable;
import im.rightkinghts.ui.hviews.dialogs.Util;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import io.reactivex.Observable;
import im.rightkinghts.javaBean.fc.FriendsCirclePublishBean;
import im.rightkinghts.javaBean.fc.PublishFcBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.ImageLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ImageUtils;
import im.rightkinghts.messenger.utils.TaskQueue;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method.AtUserMethod;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hviews.MryTextView;
import okhttp3.MediaType;
import okhttp3.RequestBody;

/**
 * Copyright (C), 2021,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2019/11/30
 * @last-modify-date: 2021/1/6 16:16
 * @description: 朋友圈发布页面
 * 其中，“提醒谁看”、“位置”、“话题”，“谁可以看”的数据和显示逻辑，请查看{@link PublishMenuAdapter.Menu}
 */
public class FcPublishActivity extends CommFcActivity implements ChooseAtContactsActivity.ContactsActivityDelegate, PermissionObserver, NotificationCenter.NotificationCenterDelegate {
    @BindView(R.id.et_content)
    EditText etContent;
    @BindView(R.id.biv_video)
    ImageView bivVideo;
    @BindView(R.id.rl_container)
    RelativeLayout rlContainer;
    @BindView(R.id.biv_video_h)
    ImageView bivVideoH;
    //列表菜单，如：提醒谁看，定位，话题，谁可以看等
    @BindView(R.id.rvMenu)
    RecyclerListView rvMenu;

    private AddPictureRecyclerView addpicturerecycleview_photo;
    private ConstraintLayout constraintBottomParent;
    private ImageView ivBottmTrash;
    private TextView tvBottomTrash;
    private RelativeLayout rl_multimedia;
    private TagFlowLayout tagflow_topics;
    private TagAdapter tagadapter;
    private byte PUBLISH_BUTTON = 1, ATTACH_TYPE_NONE = 0, ATTACH_TYPE_IMAGE = 1, ATTACH_TYPE_VIDEO = 2;
    private int imgWidth;//图片宽
    //    private PhotosListAdapter adapter = null;
    private Adapter adapter = null;
    private ImageSelectorActivity imageSelectorAlert;
    private ArrayList<MediaController.PhotoEntry> photoEntries = new ArrayList<>();
    private MediaController.PhotoEntry photoEntryVideo = null;
    private AlertDialog progressDialog = null;
    private int miVideoWidth, miVideoHeight;
    private String mStrContent = null;
    private byte mbytAttachType = ATTACH_TYPE_NONE;
    private TreeMap<String, String> mMapPhotos = new TreeMap<>();  // 原图压缩路径 --- 缩略图路径
    private TaskQueue<String[]> mTaskQueue = new TaskQueue<>();  // 任务队列
    private static final String TAG = FcPublishActivity.class.getSimpleName();
    private boolean isPublishing = false;//是否正在发布
    /**
     * 所需的所有权限信息
     */
    private static final String[] NEEDED_PERMISSIONS = new String[]{
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
    };
    private static final int REQUEST_LOCATION_PERMISSIONS = 0x001;//请求定位权限
    private MethodContext methodContext;
    private ArrayList<HashMap.Entry<String, String>> photoList;
    private ArrayList<FcMediaBean> mMediasList = new ArrayList<>();
    private int currentSelectMediaType = ImageSelectorActivity.SELECT_TYPE_NONE;

    private MryTextView publishItemView;
    private int maxContentLen = 2000;

    private HashMap<Object, Object> selectedPhotos;//进入发布前已选择的图片或视频
    private ArrayList<Object> selectedPhotosOrder;

    private PublishFcBean unPublishFcBean;//上此未发布的朋友圈内容

    //列表菜单adapter，如：提醒谁看，定位，话题，谁可以看等
    private PublishMenuAdapter menuAdapter;

    private ImagePreSelectorActivity preSelectorActivity;


    public FcPublishActivity() {
    }

    public FcPublishActivity(PublishFcBean publishFcBean) {
        this.unPublishFcBean = publishFcBean;
    }

    public FcPublishActivity(ImagePreSelectorActivity preSelectorActivity, HashMap<Object, Object> selectedPhotos, ArrayList<Object> selectedPhotosOrder, int currentSelectMediaType) {
        this.preSelectorActivity = preSelectorActivity;
        this.selectedPhotos = selectedPhotos;
        this.selectedPhotosOrder = selectedPhotosOrder;
        this.currentSelectMediaType = currentSelectMediaType;
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_friendscircle_publishv1;
    }

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.selectedTopicSuccessToPublish);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.selectedTopicSuccessToPublish);
        super.onFragmentDestroy();

    }

    @Override
    protected void initView() {
        initActionBar();
        useButterKnife();
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        addpicturerecycleview_photo = fragmentView.findViewById(R.id.addpicturerecycleview_photo);
        constraintBottomParent = fragmentView.findViewById(R.id.constraintBottomParent);
        ivBottmTrash = fragmentView.findViewById(R.id.ivBottmTrash);
        tvBottomTrash = fragmentView.findViewById(R.id.tvBottomTrash);
        rl_multimedia = fragmentView.findViewById(R.id.rl_multimedia);
        tvBottomTrash.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        tagflow_topics = fragmentView.findViewById(R.id.tagflow_topics);
        setTopicsInfo(tagflow_topics);

        rl_multimedia.bringToFront();
        addpicturerecycleview_photo.bringToFront();
        adapter = new Adapter(mContext, getParentActivity());
        addpicturerecycleview_photo.setAdapter(adapter);
        addpicturerecycleview_photo.setLayoutManager(new GridLayoutManager(mContext, 3));
        adapter.setOnItemClickListener((data, isAddPictureItem) -> {
            if (isAddPictureItem) {
                openAttachMenu();
            }
        });

        addpicturerecycleview_photo.setDragListener(new BottomDeleteDragListener<SendMessagesHelper.SendingMediaInfo, Holder>() {
            @Override
            public boolean stateIsInSpecialArea(boolean isInArea, boolean isFingerUp, int position) {
                ivBottmTrash.setSelected(isInArea);
                constraintBottomParent.setSelected(isInArea);
                if (isInArea) {
                    tvBottomTrash.setText(LocaleController.getString("griptodelete", R.string.griptodelete));
                    //当图片被清空时，则重新赋值，避免拍摄视频需要退出后重新进入
                    if (isFingerUp) {
                        if (adapter != null && photoEntries.size() > 0) {
//                            adapter.removeItem(position);
//                            adapter.notifyItemRangeRemoved(position, adapter.getItemCount());
                            photoEntries.remove(position);
                        }
                    }
                } else {
                    tvBottomTrash.setText(LocaleController.getString("dragtheretodelete", R.string.dragtheretodelete));
                }
                return false;
            }


            @Override
            public boolean canDrag(Holder viewHolder, int position, @Nullable SendMessagesHelper.SendingMediaInfo sendingMediaInfo) {
                return viewHolder.getItemViewType() != AddPictureTouchAdapter.VIEW_TYPE_ADD_ITEM;
            }

            @Override
            public void onPreDrag() {
                doTransAniAfterGone(constraintBottomParent, true);
                AndroidUtilities.hideKeyboard(etContent);
            }

            @Override
            public void onDraging() {
            }

            @Override
            public void onReleasedDrag() {
                doTransAniAfterGone(constraintBottomParent, false);
                setPublishButtonStatus();
            }
        });
        etContent.setHint(LocaleController.getString("friendscircle_publish_content_tip", R.string.friendscircle_publish_content_tip));
        initListenter();
        if (Theme.getCurrentTheme().isDark()) {
            etContent.setTextColor(mContext.getResources().getColor(R.color.white));
            etContent.setHintTextColor(mContext.getResources().getColor(R.color.white));
        } else {
            etContent.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            etContent.setHintTextColor(mContext.getResources().getColor(R.color.color_D5D5D5));
        }
        methodContext = new MethodContext();
        methodContext.setMethod(AtUserMethod.INSTANCE);
        methodContext.init(etContent);
        etContent.addTextChangedListener(new TextWatcher() {
            private int beforeCount;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                beforeCount = s.toString().length();

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String setMsg = s.toString();
                if (setMsg.length() >= beforeCount && etContent.getSelectionEnd() > 0 && setMsg.charAt(etContent.getSelectionEnd() - 1) == '@') {
                    // 输入@跳转联系人选择界面
                    Bundle args = new Bundle();
                    ChooseAtContactsActivity chooseAtContactsActivity = new ChooseAtContactsActivity(args);
                    chooseAtContactsActivity.setDelegate(FcPublishActivity.this);
                    presentFragment(chooseAtContactsActivity, false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                setPublishButtonStatus();
            }
        });

        //初始化菜单列表
        menuAdapter = new PublishMenuAdapter(getParentActivity(), 1)
                .setOnItemClickListener((view, type) -> {
                    switch (type) {
                        case 0: {
                            ToastUtils.show("developing");
                            break;
                        }
                        case 1: {
                            checkPermission();
                            break;
                        }
                        case 2: {
                            if (menuAdapter != null) {
                                PublishMenuAdapter.Menu menu = menuAdapter.getMenu(2);
                                if (menu != null) {
                                    presentFragment(new AddTopicActivity(((PublishMenuAdapter.MenuTopic) menu).topicMap));
                                }
                            }
                            break;
                        }
                        case 3: {
                            ToastUtils.show("developing");
                            break;
                        }
                    }
                })
                .setMenuUserItemClickListener((view, type) -> {
                    // TODO: 2021/1/7 提醒谁看待实现
                });
        rvMenu.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        rvMenu.setAdapter(menuAdapter);
    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.drawable.ic_fc_back);
        ((ImageView) actionBar.getBackButton()).setColorFilter(Theme.getCurrentTheme().isLight() ? 0xff999999 : Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.SRC_IN);
        actionBar.setTitle(LocaleController.getString("friendscircle_publish_title", R.string.friendscircle_publish_title));
        actionBar.setDelegate(visible -> actionBar.getBackButton().setVisibility(visible ? View.VISIBLE : View.GONE));
//        确定按钮
        MryTextView btnPublic = new MryTextView(mContext);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{mContext.getResources().getColor(R.color.color_87DFFA), mContext.getResources().getColor(R.color.color_2ECEFD)});

        btnPublic.setText(LocaleController.getString("publish", R.string.publish));
        btnPublic.setTextSize(13);
        btnPublic.setTextColor(mContext.getResources().getColor(R.color.color_80FFFFFF));
        btnPublic.setGravity(Gravity.CENTER);
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(50));
        gradientDrawable.setShape(GradientDrawable.RECTANGLE);
        btnPublic.setBackground(gradientDrawable);
        FrameLayout.LayoutParams layoutParams = LayoutHelper.createFrame(56, 25);
        layoutParams.rightMargin = AndroidUtilities.dp(15);
        layoutParams.topMargin = AndroidUtilities.dp(6);
        ActionBarMenu menu = actionBar.createMenu();
        publishItemView = (MryTextView) menu.addItemView(1, btnPublic, layoutParams);
    }

    @Override
    protected void initData() {
        if (unPublishFcBean != null) {//上次
            loadUnPublishData();
        } else if (selectedPhotos != null && selectedPhotos.size() > 0) {//检查是否已选择了图片或视频
            dealSelectPhotoResult(selectedPhotos, selectedPhotosOrder);
            setPublishButtonStatus();
        }
    }

    /**
     * 加载上次未发布朋友圈内容
     */
    private void loadUnPublishData() {
        //设置文字
        String content = unPublishFcBean.getContent();
        if (!TextUtils.isEmpty(content)) {
            etContent.setText(content);
            ArrayList<FcEntitysBean> entitys = unPublishFcBean.getEntitys();
            for (FcEntitysBean fcEntitysBean : entitys) {
                if (fcEntitysBean != null) {
                    Editable text = etContent.getText();
                    if (text instanceof SpannableStringBuilder) {
                        AtUserSpan insertAtUserSpan = new AtUserSpan(fcEntitysBean.getUserID(), fcEntitysBean.getNickName(), fcEntitysBean.getUserName(), fcEntitysBean.getShowName(), fcEntitysBean.getAccessHash());
                        Spannable spannable = methodContext.newSpannable(insertAtUserSpan);
                        text.replace(fcEntitysBean.getOffsetStart(), fcEntitysBean.getOffsetEnd(), spannable);
                    }
                }
            }
        }
        //设置图片
        HashMap<Integer, MediaController.PhotoEntry> selectedPhotos = unPublishFcBean.getSelectedPhotos();
        ArrayList<Integer> selectedPhotosOrder = unPublishFcBean.getSelectedPhotosOrder();
        if (selectedPhotos != null && !selectedPhotos.isEmpty() && selectedPhotosOrder != null && !selectedPhotosOrder.isEmpty()) {
            HashMap<Object, Object> sMap = new HashMap<>();
            ArrayList<Object> sOrder = new ArrayList<>();
            Iterator<Map.Entry<Integer, MediaController.PhotoEntry>> iterator = selectedPhotos.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Integer, MediaController.PhotoEntry> next = iterator.next();
                if (next != null) {
                    sMap.put(next.getKey(), next.getValue());
                    sOrder.add(next.getKey());
                }
            }
            this.selectedPhotos = sMap;
            this.selectedPhotosOrder = sOrder;
            this.currentSelectMediaType = unPublishFcBean.getCurrentSelectMediaType();
            dealSelectPhotoResult(this.selectedPhotos, this.selectedPhotosOrder);
        }
        //设置定位
//        PoiInfo locationInfo = unPublishFcBean.getLocationInfo();
//        if (locationInfo != null) {
//            doAfterChooseLocationSuccess(locationInfo);
//        }
        //设置话题
        HashMap<String, RespTopicBean.Item> topic = unPublishFcBean.getTopic();
        if (menuAdapter != null) {
            menuAdapter.updateTopicRow(topic);
            tagadapter.setData(menuAdapter.getTopicRowRespTopicsList());
            tagadapter.notifyDataChanged();
        }
        //检查按钮状态
        setPublishButtonStatus();
    }

    public static void doTransAniAfterGone(final View view, final boolean show) {
        if (null == view) return;
        TranslateAnimation t;
        if (show) {
            t = new TranslateAnimation(0, 0, 0, SizeUtils.dp2px(-60));
        } else {
            t = new TranslateAnimation(0, 0, SizeUtils.dp2px(-60), 0);
        }
        t.setFillAfter(true);
        t.setDuration(300);
        t.setRepeatCount(0);
        t.setRepeatMode(Animation.REVERSE);
        t.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                if (show) view.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                if (!show) {
                    view.setVisibility(View.GONE);
                    view.clearAnimation();
                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });
        view.startAnimation(t);
    }


    public void initListenter() {
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(final int id) {
                if (id == -1) {
                    if (publishItemView.isSelected()) {
                        exitProcess();
                    } else {
                        finishFragment();
                    }
                } else if (id == PUBLISH_BUTTON) { //发布点击
                    if (isPublishing) {
                        return;
                    }

                    if ((photoEntryVideo == null || photoEntryVideo.path.equals("")) && photoEntries.size() == 0 && TextUtils.isEmpty(etContent.getText().toString().trim())) {
                        FcToastUtils.show(LocaleController.getString("friendscircle_publish_tips_empty_content", R.string.friendscircle_publish_tips_empty_content));
                        return;
                    }
                    mMapPhotos.clear();     //清除缩略图
                    mMediasList.clear();    //清除已经上传的包
                    OkHttpUtils.getInstance().cancelTag("upload");
                    currentUploadIndex = 0;
                    if (!isNetworkConnected(mContext)) {
                        FcToastUtils.show(LocaleController.getString("error_net", R.string.error_net));
                        return;
                    }
                    if (TextUtils.isEmpty(etContent.getText().toString().trim()) && (photoEntryVideo == null || photoEntryVideo.path.equals("")) && photoEntries.size() <= 0) {
                        return;
                    }

                    Editable text = etContent.getText();
                    if (!TextUtils.isEmpty(text.toString().trim())) {
                        mStrContent = text.toString().trim();
                    }

                    if (mStrContent != null && mStrContent.length() > maxContentLen) {
                        WalletDialog walletDialog = WalletDialogUtil.showWalletDialog(FcPublishActivity.this, "提示", "你输入的内容不能超过2000个字符", "我知道了", false, null);
                        walletDialog.getPositiveButton().setTextColor(Color.parseColor("#FF2ECEFD"));
                        return;
                    }

                    if (photoEntryVideo != null && !photoEntryVideo.path.equals("")) {   //有视频要处理
                        try {
                            if (progressDialog == null) {
                                progressDialog = new AlertDialog(getParentActivity(), 3);
                            }
                            progressDialog.show();
                            progressDialog.setOnDismissListener(dialog -> OkHttpUtils.getInstance().getOkHttpClient().dispatcher().cancelAll());
                        } catch (Exception e) {
                        }
                        mbytAttachType = ATTACH_TYPE_VIDEO;
                        processVideo();
                        if (mMapPhotos.size() > 0) {
                            String[] arr = new String[2];
                            arr[0] = photoEntryVideo.path;
                            arr[1] = mMapPhotos.get(photoEntryVideo.path);
                            mTaskQueue.inputQueue(arr);
                            //startUploadFile(photoEntryVideo.path, mMapPhotos.get(photoEntryVideo.path));
                            readyUpload();
                        }
                    } else if (photoEntries.size() > 0) { //有图片需要处理
                        try {
                            if (progressDialog == null) {
                                progressDialog = new AlertDialog(getParentActivity(), 3);
                            }
                            progressDialog.show();
                            progressDialog.setOnDismissListener(dialog -> OkHttpUtils.getInstance().getOkHttpClient().dispatcher().cancelAll());
                        } catch (Exception e) {
                        }
                        mbytAttachType = ATTACH_TYPE_IMAGE;
                        processPhotos(mMapPhotos);          //线程中处理，以免主线程操作，导致dialog弹出延迟
                    } else {
                        if (TextUtils.isEmpty(etContent.getText().toString().trim())) {
                            FcToastUtils.show(LocaleController.getString("friendscircle_publish_tips_empty_content", R.string.friendscircle_publish_tips_empty_content));
                            return;
                        }
                        try {
                            if (progressDialog == null) {
                                progressDialog = new AlertDialog(getParentActivity(), 3);
                            }
                            progressDialog.show();
                            progressDialog.setOnDismissListener(dialog -> RxHelper.getInstance().unSubscribeTask(TAG));
                        } catch (Exception e) {
                        }
                        mbytAttachType = ATTACH_TYPE_NONE;
                        sendDataToServer();
                    }
                }
            }
        });

        etContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    /**
     * 当前上传到服务器的缩略图的index
     */
    private int currentUploadIndex = 0;

    /**
     * 发布朋友圈 {@link #initListenter()}
     * {@link #uploadThumb(String, FcMediaBean)}
     */
    private void sendDataToServer() {
        isPublishing = true;
        FriendsCirclePublishBean publishBean = new FriendsCirclePublishBean();
        publishBean.setUserID(getUserConfig().getCurrentUser().id);
        publishBean.setPermission(1);

        String replaceStr = mStrContent;
        ArrayList<FCEntitysRequest> atUserBeanList = new ArrayList<>();
        Editable text = etContent.getText();
        AtUserSpan[] spans = text.getSpans(0, text.length(), AtUserSpan.class);
        if (spans.length > 1) {//当插入多个@好友，需要重新排序
            Arrays.sort(spans, (o1, o2) -> text.getSpanStart(o1) - text.getSpanStart(o2));
        }
        for (AtUserSpan atUserSpan : spans) {
//            KLog.e(TAG, atUserSpan.toString() + "," + text.getSpanStart(atUserSpan) + "," + text.getSpanEnd(atUserSpan));//设置entity
            FCEntitysRequest fcEntitysRequest = new FCEntitysRequest("@" + atUserSpan.getNickName(), atUserSpan.getUserID(), atUserSpan.getAccessHash());
            atUserBeanList.add(fcEntitysRequest);

            if (!TextUtils.isEmpty(atUserSpan.getUserName())) {//替换字符串
                String s = "@" + atUserSpan.getNickName() + "(" + atUserSpan.getUserName() + ")";
                if (replaceStr.contains(s)) {
                    replaceStr = replaceStr.replace(s, "@" + atUserSpan.getNickName());
                }
            }
        }
        if (atUserBeanList.size() > 0) {
            publishBean.setEntitys(atUserBeanList);
        }
        publishBean.setContent(replaceStr);

        //添加媒体文件
        if (mMediasList != null && mMediasList.size() > 0) {
            if (mMediasList.size() > 1) {
                for (int i = 0; i < mMediasList.size(); i++) {
                    mMediasList.get(i).setSeq(i);
                }
            }
            publishBean.setMedias(mMediasList);
            publishBean.setContentType(mMediasList.get(0).getExt());
        }

        if (menuAdapter != null) {
            //获取定位信息
//            PoiInfo locationInfo = menuAdapter.getLocationRowLocationInfo();
//            if (locationInfo != null) {
//                LatLng ll = locationInfo.getLocation();
//                String name = locationInfo.getName();
//                if (!TextUtils.isEmpty(name) && ll != null && ll.latitude != 0.0d && ll.longitude != 0.0d) {
//                    publishBean.setLatitude(ll.latitude);
//                    publishBean.setLongitude(ll.longitude);
//                    String city = locationInfo.getCity();
//                    String address = locationInfo.getAddress();
//                    publishBean.setLocationName(name);
//                    publishBean.setLocationCity(city);
//                    publishBean.setLocationAddress(address);
//                }
//            }
//
//            //添加话题
//            publishBean.setTopics(menuAdapter.getTopicRowTopicsBeanList());
        }


        Gson gson = new Gson();
        String json = gson.toJson(publishBean);
        Log.d("publish", "json ：" + json);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=utf-8"), json);
        Observable<BResponse<RespFcListBean>> observable = ApiFactory.getInstance().getApiMomentForum().publish(requestBody);
        RxHelper.getInstance().sendRequest(TAG, observable, response -> {
            try {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("image_select_tip", R.string.image_select_tip));
                builder.setOutSideCancel(false);
                if (response.isState()) {
                    RespFcListBean data = response.Data;
                    if (data != null && data.getForumID() > 0) {
                        if (data.getMedias() != null && data.getMedias().size() != 0) {
                            data.getMedias().get(0).setHeight(miVideoHeight);
                            data.getMedias().get(0).setWidth(miVideoWidth);
                            data.setComments(new ArrayList<>());
//                            data.setLikeds(new ArrayList<>());
                        }
                        setPublishBack(data);
                        FcToastUtils.show(R.string.friendscircle_publish_success);
                        finishFragment();
                    } else {
                        isPublishing = false;
                        FcDialogUtil.publishError(FcPublishActivity.this, dialog -> {
                        }, null);
                    }
                } else {
                    builder.setMessage(response.Message);
                    builder.setNegativeButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> {
                    });
                    showDialog(builder.create());
                    isPublishing = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
                resetData();
                FcDialogUtil.publishError(FcPublishActivity.this, dialog -> {
                }, null);
            }
        }, throwable -> {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            resetData();
            FcDialogUtil.publishError(FcPublishActivity.this, dialog -> {
            }, null);
        });
    }

    /**
     * 设置返回数据
     *
     * @param data
     */
    private void setPublishBack(RespFcListBean data) {
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcPublishSuccess, TAG, data);
    }

    private void resetData() {
        isPublishing = false;
        mbytAttachType = ATTACH_TYPE_NONE;
        mTaskQueue.cleanQueue();
        mMapPhotos.clear();
    }

    @Override
    public void onResume() {
        super.onResume();
        getLocationController().startLocationLookupForPeopleNearby(false);
    }

    @Override
    public void onPause() {
        super.onPause();
        getLocationController().startLocationLookupForPeopleNearby(true);
    }

    protected void processPhotos(Map<String, String> map) {
        Thread a = new Thread(new Runnable() {
            @Override
            public void run() {

                Bitmap bitmap = null;
                String strPath = "", strCache = "", strThumb = "", strPhoto = "";
                if (photoEntries != null) {
                    if (photoEntries.size() == 1 && photoEntries.get(0).path.toLowerCase().endsWith(".gif")) {//gif图
                        strPath = photoEntries.get(0).path;
                        if (!TextUtils.isEmpty(strPath)) {
                            map.put(strPath, strPath);
                        }
                    } else {
                        for (int i = 0; i < photoEntries.size(); i++) {
                            strThumb = "";
                            strPhoto = "";
                            strPath = photoEntries.get(i).path;
                            bitmap = ImageLoader.loadBitmap(strPath, null, AndroidUtilities.getPhotoSize(), AndroidUtilities.getPhotoSize(), true);
                            if (bitmap == null) {
                                bitmap = ImageLoader.loadBitmap(strPath, null, 800, 800, true);
                            }
                            TLRPC.PhotoSize size = ImageLoader.scaleAndSaveImage(bitmap, 500, 500, 80, true);   //缩略图
                            if (size != null) {
                                strCache = (size.location.volume_id != Integer.MIN_VALUE ? FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE) : FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE)).getPath();
                                strThumb = strCache + "/" + size.location.volume_id + "_" + size.location.local_id + ".jpg";
                            }
                            size = ImageLoader.scaleAndSaveImage(bitmap, AndroidUtilities.getPhotoSize(), AndroidUtilities.getPhotoSize(), 80, false, 101, 101);
                            if (size != null) {
                                strCache = (size.location.volume_id != Integer.MIN_VALUE ? FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE) : FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE)).getPath();
                                strPhoto = strCache + "/" + size.location.volume_id + "_" + size.location.local_id + ".jpg";
                            }
                            if (!strPhoto.equals("")) {
                                KLog.e(TAG, "添加map == " + strPhoto);
                                map.put(strPhoto, strThumb);
                            }
                            if (bitmap != null) {
                                bitmap.recycle();
                            }
                        }
                    }
                }
                bitmap = null;
                Message msg = Message.obtain();
                msg.what = 1;//Message类有属性字段arg1、arg2、what...
                mHandler.sendMessage(msg);
            }
        });
        a.start();
    }

    PublishHandler mHandler = new PublishHandler(FcPublishActivity.this);

    @Override
    public void didSelectContact(TLRPC.User user) {
        if (user != null && !TextUtils.isEmpty(user.first_name)) {
            String nickName = user.first_name.trim();
            Editable text = etContent.getText();
            if (text instanceof SpannableStringBuilder) {
                int index = text.toString().indexOf("@", etContent.getSelectionEnd() - 1);
                if (index != -1) {
                    text.delete(index, index + 1);
                }

                AtUserSpan insertAtUserSpan = new AtUserSpan(user.id, nickName, user.username, "@" + nickName, user.access_hash);
                AtUserSpan[] spans = text.getSpans(0, text.length(), AtUserSpan.class);
                Arrays.sort(spans, (o1, o2) -> text.getSpanStart(o1) - text.getSpanStart(o2));
                for (AtUserSpan result : spans) {
                    if (TextUtils.equals(result.getShowName(), insertAtUserSpan.getShowName())) {
                        if (result.getUserID() == insertAtUserSpan.getUserID()) {
                            insertAtUserSpan.setShowName(result.getShowName());
                        } else {
                            insertAtUserSpan.setShowName(insertAtUserSpan.getShowName() + (TextUtils.isEmpty(insertAtUserSpan.getUserName()) ? "" : "(" + insertAtUserSpan.getUserName() + ")"));
                        }
                    } else if (result.getUserID() == insertAtUserSpan.getUserID()) {
                        insertAtUserSpan.setShowName(result.getShowName());
                    }

                }
                etContent.getText().insert(etContent.getSelectionStart(), methodContext.newSpannable(insertAtUserSpan)).insert(etContent.getSelectionStart(), " ");
            }
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        //添加话题返回结果
        if (id == NotificationCenter.selectedTopicSuccessToPublish) {
            if (menuAdapter != null) {
                menuAdapter.updateTopicRow((HashMap<String, RespTopicBean.Item>) args[0]);
                tagadapter.setData(menuAdapter.getTopicRowRespTopicsList());
                tagadapter.notifyDataChanged();
            }
            setPublishButtonStatus();
        }

    }

    static class PublishHandler extends Handler {
        private final WeakReference<FcPublishActivity> mActivity;

        public PublishHandler(FcPublishActivity activity) {
            mActivity = new WeakReference<FcPublishActivity>(activity);
        }

        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == 1) {
                if (mActivity.get().mMapPhotos.size() > 0) {
                    mActivity.get().readyUpload();
                }
            }
        }
    }

    private void processVideo() {
        Bitmap thumb = ThumbnailUtils.createVideoThumbnail(photoEntryVideo.path, MediaStore.Video.Thumbnails.MINI_KIND);
        if (thumb != null) {
            TLRPC.PhotoSize size = ImageLoader.scaleAndSaveImage(thumb, 500, 500, 90, true);
            if (size != null) {
                String strCache = (size.location.volume_id != Integer.MIN_VALUE ? FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE) : FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE)).getPath();
                mMapPhotos.put(photoEntryVideo.path, strCache + "/" + size.location.volume_id + "_" + size.location.local_id + ".jpg");
                KLog.d(photoEntryVideo.path + "----缩略图----" + strCache + "/" + size.location.volume_id + "_" + size.location.local_id + ".jpg");
            }
            thumb.recycle();
        }
        thumb = null;
    }

    private void openAttachMenu() {
        if (getParentActivity() == null) {
            return;
        }
        createChatAttachView();
        if (adapter.getData().size() == 0) {
            imageSelectorAlert.setCurrentSelectMediaType(ImageSelectorActivity.SELECT_TYPE_NONE);
        } else if (currentSelectMediaType == ImageSelectorActivity.SELECT_TYPE_IMG) {
            imageSelectorAlert.setCurrentSelectMediaType(currentSelectMediaType);
        }
        imageSelectorAlert.loadGalleryPhotos();
        imageSelectorAlert.setMaxSelectedPhotos(9 - adapter.getData().size(), true);
        imageSelectorAlert.init();
        imageSelectorAlert.setCancelable(false);
        showDialog(imageSelectorAlert);
    }

    /**
     * 设置按钮状态
     */
    private void setPublishButtonStatus() {
        if (TextUtils.isEmpty(etContent.getText().toString())
                && (photoEntryVideo == null || photoEntryVideo.path.equals(""))
                && photoEntries.size() <= 0
                && (menuAdapter == null || menuAdapter.getMenuLocation() == null || !menuAdapter.getMenuLocation().hasAddress())
                && (menuAdapter == null || menuAdapter.getTopicRowTopicsBeanList().isEmpty())) {
            publishItemView.setSelected(false);
            publishItemView.setTextColor(mContext.getResources().getColor(R.color.color_80FFFFFF));
        } else {
            publishItemView.setSelected(true);
            publishItemView.setTextColor(mContext.getResources().getColor(R.color.white));
        }
    }

    private void createChatAttachView() {
        if (getParentActivity() == null) {
            return;
        }
        if (imageSelectorAlert == null) {
            imageSelectorAlert = new ImageSelectorActivity(getParentActivity(), this, false) {
                @Override
                public void dismissInternal() {
                    if (imageSelectorAlert.isShowing()) {
                        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);
//                        if (chatActivityEnterView.getVisibility() == View.VISIBLE && fragmentView != null) {
//                            fragmentView.requestLayout();
//                        }
                        for (int i = 0; i < photoEntries.size(); i++) {
                            if (photoEntries.get(i).isVideo) {
                                super.dismissInternal();
                                return;
                            }
                        }
                        if (adapter.getData().size() > 0) {
                            setPublishButtonStatus();
                            adapter.notifyDataSetChanged();
                        }

                    }
                    addpicturerecycleview_photo.setVisibility(View.VISIBLE);
                    rlContainer.setVisibility(View.GONE);
                    super.dismissInternal();
                }
            };
            if (preSelectorActivity != null) {
                imageSelectorAlert.setImagePreSelectorActivity(preSelectorActivity);
            }
            imageSelectorAlert.setDelegate(new ImageSelectorActivity.ChatAttachViewDelegate() {
                @Override
                public void didPressedButton(int button, boolean arg, boolean notify, int scheduleDate) {
                    if (getParentActivity() == null || imageSelectorAlert == null) {
                        return;
                    }

                    if (button == 8 || button == 7 || button == 4 && !imageSelectorAlert.getSelectedPhotos().isEmpty()) {
                        if (button != 8) {
                            imageSelectorAlert.dismiss();
                        }
                        HashMap<Object, Object> selectedPhotos = imageSelectorAlert.getSelectedPhotos();
                        ArrayList<Object> selectedPhotosOrder = imageSelectorAlert.getSelectedPhotosOrder();
                        if (!selectedPhotos.isEmpty() && !selectedPhotosOrder.isEmpty()) {
                            dealSelectPhotoResult(selectedPhotos, selectedPhotosOrder);
                        }
                        if (imageSelectorAlert != null) {
                            currentSelectMediaType = imageSelectorAlert.getCurrentSelectMediaType();
                        }
                        return;
                    } else if (imageSelectorAlert != null) {
                        imageSelectorAlert.dismissWithButtonClick(button);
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
                    fragmentView.requestLayout();
                }
            });
        }
    }

    /**
     * 显示选择的图片或视频
     *
     * @param selectedPhotos
     * @param selectedPhotosOrder
     */
    private void dealSelectPhotoResult(HashMap<Object, Object> selectedPhotos, ArrayList<Object> selectedPhotosOrder) {
        if (!selectedPhotos.isEmpty() && !selectedPhotosOrder.isEmpty()) {
            for (int a = 0; a < selectedPhotosOrder.size(); a++) {
                Object o = selectedPhotosOrder.get(a);
                MediaController.PhotoEntry photoEntry = (MediaController.PhotoEntry) selectedPhotos.get(o);
                if (photoEntry != null) {
                    SendMessagesHelper.SendingMediaInfo info = new SendMessagesHelper.SendingMediaInfo();
                    MediaController.PhotoEntry photoEntry1 = new MediaController.PhotoEntry(photoEntry.bucketId, photoEntry.imageId, photoEntry.dateTaken, photoEntry.path, photoEntry.orientation, photoEntry.isVideo);
                    if (photoEntry.imagePath != null) {
                        photoEntry1.orientation = 0;
                        info.path = photoEntry.imagePath;
                    } else if (photoEntry.path != null) {
                        info.path = photoEntry.path;
                    }
                    photoEntry1.path = info.path;

                    info.isVideo = photoEntry.isVideo;
                    info.caption = photoEntry.caption != null ? photoEntry.caption.toString() : null;
                    info.entities = photoEntry.entities;
                    info.masks = !photoEntry.stickers.isEmpty() ? new ArrayList<>(photoEntry.stickers) : null;
                    info.ttl = photoEntry.ttl;
                    info.videoEditedInfo = photoEntry.editedInfo;
                    info.canDeleteAfter = photoEntry.canDeleteAfter;

                    photoEntries.add(photoEntry1);
                    if (photoEntry.isVideo) {
                        showVideo(photoEntry);
                    } else {
                        if (info.path.toLowerCase().endsWith("gif")) {
                            adapter.setMaxCount(1);
                        } else {
                            adapter.setMaxCount(9);
                        }
                        adapter.addItem(info);
                    }
                    photoEntry.reset();
                }
            }
        }
    }

    private void showVideo(MediaController.PhotoEntry photoEntry) {
        addpicturerecycleview_photo.setVisibility(View.INVISIBLE);
        rlContainer.setVisibility(View.VISIBLE);
        if (photoEntryVideo == null) {
            photoEntryVideo = new MediaController.PhotoEntry(photoEntry.bucketId, photoEntry.imageId, photoEntry.dateTaken, photoEntry.path, photoEntry.orientation, photoEntry.isVideo);
            photoEntryVideo.editedInfo = photoEntry.editedInfo;
        }
        if (photoEntry.editedInfo != null) {
            photoEntryVideo.path = photoEntry.editedInfo.originalPath;
            if (photoEntry.editedInfo.rotationValue == 90 || photoEntry.editedInfo.rotationValue == 270) {
                miVideoWidth = photoEntry.editedInfo.resultHeight;
                miVideoHeight = photoEntry.editedInfo.resultWidth;
            } else {
                miVideoWidth = photoEntry.editedInfo.resultWidth;
                miVideoHeight = photoEntry.editedInfo.resultHeight;
            }
        } else {
            photoEntryVideo.path = photoEntry.path;
            miVideoWidth = 0;
            miVideoHeight = 0;
        }
        if (miVideoWidth != 0) {
            float aspectRatio = miVideoWidth * 1.0f / miVideoHeight;
            if (aspectRatio > 1) {  //横屏视频
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) rlContainer.getLayoutParams();
                layoutParams.width = AndroidUtilities.dp(239);
                layoutParams.height = AndroidUtilities.dp(180);
                bivVideo.setVisibility(View.GONE);
                bivVideoH.setVisibility(View.VISIBLE);
                ImageUtils.LoadRoundedCornerImg(getParentActivity(), bivVideoH, photoEntryVideo.path, AndroidUtilities.dp(10));
            } else {
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) rlContainer.getLayoutParams();
                layoutParams.width = AndroidUtilities.dp(213);
                layoutParams.height = AndroidUtilities.dp(300);
                bivVideo.setVisibility(View.VISIBLE);
                bivVideoH.setVisibility(View.GONE);
                ImageUtils.LoadRoundedCornerImg(getParentActivity(), bivVideo, photoEntryVideo.path, AndroidUtilities.dp(10));
            }
        }
        //ImageUtils.LoadNormalImg(getParentActivity(), bivVideo, photoEntryVideo.path, true, 0);
        setPublishButtonStatus();
    }

    private void exitProcess() {
        FcDialogUtil.exitPublish(FcPublishActivity.this, dialog -> {
            saveUnPublishData();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    finishFragment();
                }
            }, 1200);
        }, dialog -> {
            finishFragment();
        });
    }

    /**
     * 保存未发布内容
     */
    private void saveUnPublishData() {
        PublishFcBean publishBean = new PublishFcBean();
        publishBean.setPermission(1);
        ArrayList<FcEntitysBean> atUserBeanList = new ArrayList<>();
        Editable text = etContent.getText();
        AtUserSpan[] spans = text.getSpans(0, text.length(), AtUserSpan.class);
        if (spans.length > 1) {//当插入多个@好友，需要重新排序
            Arrays.sort(spans, (o1, o2) -> text.getSpanStart(o1) - text.getSpanStart(o2));
        }
        for (AtUserSpan atUserSpan : spans) {
            FcEntitysBean fcEntitysBean = new FcEntitysBean(atUserSpan.getUserID(), atUserSpan.getNickName(), atUserSpan.getUserName(), atUserSpan.getShowName(), atUserSpan.getAccessHash(), text.getSpanStart(atUserSpan), text.getSpanEnd(atUserSpan));
            atUserBeanList.add(fcEntitysBean);
        }
        if (atUserBeanList.size() > 0) {
            publishBean.setEntitys(atUserBeanList);
        }

        if (!TextUtils.isEmpty(text.toString().trim())) {
            publishBean.setContent(text.toString().trim());
        }

        //获取定位信息
        if (menuAdapter != null) {
//            PoiInfo locationInfo = menuAdapter.getLocationRowLocationInfo();
//            if (locationInfo != null) {
//                publishBean.setLocationInfo(locationInfo);
//            }
        }

        //添加媒体文件
        HashMap<Integer, MediaController.PhotoEntry> selectedPhotos = new HashMap<>();
        ArrayList<Integer> selectedPhotosOrder = new ArrayList<>();
        if (photoEntryVideo != null && !TextUtils.isEmpty(photoEntryVideo.path)) {
            selectedPhotos.put(photoEntryVideo.imageId, photoEntryVideo);
            selectedPhotosOrder.add(photoEntryVideo.imageId);
        } else if (photoEntries != null && photoEntries.size() > 0) {
            for (MediaController.PhotoEntry photoEntry : photoEntries) {
                selectedPhotos.put(photoEntry.imageId, photoEntry);
                selectedPhotosOrder.add(photoEntry.imageId);
            }
        }
        if (selectedPhotos.size() > 0) {
            publishBean.setSelectedPhotos(selectedPhotos);
            publishBean.setSelectedPhotosOrder(selectedPhotosOrder);
            publishBean.setCurrentSelectMediaType(currentSelectMediaType);
        }

        //添加话题
        if (menuAdapter != null) {
            PublishMenuAdapter.Menu menu = menuAdapter.getMenu(2);
            if (menu != null) {
                publishBean.setTopic(((PublishMenuAdapter.MenuTopic) menu).topicMap);
            }
        }
//        FcDBHelper.getInstance().insert(publishBean);
        String s = new Gson().toJson(publishBean);
        AppPreferenceUtil.putString("PublishFcBean", s);
    }

    @Override
    public boolean onBackPressed() {
        if (publishItemView.isSelected()) {
            exitProcess();
            return false;
        }
        return super.onBackPressed();
    }

    @OnClick({R.id.biv_video, R.id.biv_video_h, R.id.iv_close})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.biv_video:
            case R.id.biv_video_h:
                if (photoEntries != null) {
                    if (imageSelectorAlert == null) {
                        createChatAttachView();
                    }
                    photoEntries.clear();
                    photoEntries.add(photoEntryVideo);
                    imageSelectorAlert.previewSelectedPhotos(0, (ArrayList) photoEntries);
                }
                break;
            case R.id.iv_close:
                FcDialogUtil.isDeleteThisVideo(FcPublishActivity.this, dialog -> {
                    photoEntries.clear();
                    adapter.notifyDataSetChanged();
                    rlContainer.setVisibility(View.GONE);
                    addpicturerecycleview_photo.setVisibility(View.VISIBLE);
                    photoEntryVideo.path = "";
                    setPublishButtonStatus();
                }, null);
                break;

        }
    }

    /**
     * 检查所有权限
     */
    private void checkPermission() {
        PermissionManager.getInstance(mContext).requestPermission(this, REQUEST_LOCATION_PERMISSIONS, NEEDED_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionSuccess(int flag) {
        if (flag == REQUEST_LOCATION_PERMISSIONS) {
//            FcChooseLocationActivity friendsCircleSearchLocationActivity = new FcChooseLocationActivity();
//            friendsCircleSearchLocationActivity.setFcChooseLocationListener(this);
//            presentFragment(friendsCircleSearchLocationActivity);//跳转选择定位
        }
    }

    @Override
    public void onRequestPermissionFail(int flag) {

    }

    public class Adapter extends AddPictureTouchAdapter<SendMessagesHelper.SendingMediaInfo, Holder> {
        int screenWidth;

        public Adapter(@NonNull Context context, Activity mActivity) {
            super(context);
            screenWidth = Util.getScreenWidth(mActivity);
        }

        @Override
        public int getItemViewType(int position) {
            if (!checkIsFull()) {
                if (getData() != null && getDataCount() >= 1 && position == 0 && getData().get(0).path.toLowerCase().endsWith("gif")) {
                    return VIEW_TYPE_NORMAL;
                } else {
                    return (getItemCount() != 0 && position == getItemCount() - 1) ? VIEW_TYPE_ADD_ITEM : VIEW_TYPE_NORMAL;
                }
            } else {
                return VIEW_TYPE_NORMAL;
            }
        }

        @Override
        public int getItemCount() {
            if (getDataCount() < 9) {
                if (getData() != null && getDataCount() == 1 && getData().get(0).path.toLowerCase().endsWith("gif")) {//gif
                    return getDataCount();
                } else {//普通图片
                    return getDataCount() + 1;
                }
            } else {
                return getDataCount();
            }
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_friendscircle_publishv1, parent, false);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = AndroidUtilities.dp(5);
            lp.topMargin = AndroidUtilities.dp(5);
            lp.rightMargin = AndroidUtilities.dp(5);
            lp.bottomMargin = AndroidUtilities.dp(5);
            view.setMinimumHeight(AndroidUtilities.dp(115));
            view.setLayoutParams(lp);
            return new Holder(view);
        }

        @Override
        protected void onBindViewHolder(@NonNull Holder holder, int position, @Nullable SendMessagesHelper.SendingMediaInfo data, boolean isAddPictureItem) {
            CardView rl_take_photos = holder.itemView.findViewById(R.id.rl_take_photos);
            rl_take_photos.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundGrayText)));
            ImageView iv_photo = holder.itemView.findViewById(R.id.iv_photo);
            ViewGroup.LayoutParams lp = (ViewGroup.LayoutParams) rl_take_photos.getLayoutParams();
            lp.width = (screenWidth - AndroidUtilities.dp(30) - AndroidUtilities.dp(20)) / 3;
            lp.height = lp.width;
            rl_take_photos.setLayoutParams(lp);
            if (isAddPictureItem) {
                iv_photo.setVisibility(View.GONE);
            } else {
                iv_photo.setVisibility(View.VISIBLE);
                GlideUtils.getInstance().loadLocal(data.path, mContext, iv_photo, R.drawable.shape_fc_default_pic_bg);
                iv_photo.setOnClickListener(v -> {
                    if (imageSelectorAlert == null) {
                        createChatAttachView();
                    }
                    imageSelectorAlert.previewSelectedPhotos(position, (ArrayList) photoEntries);
                });
            }

        }
    }

    public static class Holder extends RecyclerView.ViewHolder {

        public Holder(@NonNull View itemView) {
            super(itemView);
        }
    }

    public boolean isNetworkConnected(Context context) {
        if (context != null) {
            ConnectivityManager mConnectivityManager = (ConnectivityManager) context
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo mNetworkInfo = mConnectivityManager.getActiveNetworkInfo();
            if (mNetworkInfo != null) {
                return mNetworkInfo.isAvailable();
            }
        }
        return false;
    }

    /**
     * 准备上传
     */
    private void readyUpload() {
        if (mbytAttachType == ATTACH_TYPE_VIDEO) {//上传视频 ATTACH_TYPE_VIDEO
            uploadSource(photoEntryVideo.path, mMapPhotos.get(photoEntryVideo.path));
        } else {//上传文件 ATTACH_TYPE_IMAGE
            KLog.d("-----------上" + mMapPhotos.size());
            photoList = new ArrayList<>();
            for (Map.Entry<String, String> entry : mMapPhotos.entrySet()) {
                KLog.e(TAG, "添加list == " + entry.getKey());
                photoList.add(entry);
            }
            if (photoList.size() > 0) {
                Map.Entry<String, String> entry = photoList.get(0);
                uploadSource(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 新的上传逻辑2020、02、23
     *
     * @param sourcePath 源文件 压缩了的
     * @param thumbPath  缩略图
     */
    private void uploadSource(String sourcePath, String thumbPath) {
        KLog.e(TAG, "上传 == " + sourcePath);
        uploadFile(sourcePath, new DataListener<BResponse<FcMediaResponseBean>>() {
            @Override
            public void onResponse(BResponse<FcMediaResponseBean> result) {
                if (result != null && result.isState()) { //请求成功
                    if (TextUtils.equals(sourcePath, thumbPath)) {//gif图
                        FcMediaBean mMediasBean = new FcMediaBean();
                        String servicePath = (String) result.Data.getName();
                        mMediasBean.setSeq(0);
                        mMediasBean.setExt(3);
                        mMediasBean.setName(servicePath);
                        mMediasBean.setThum(servicePath);
                        mMediasList.add(mMediasBean);
                        sendDataToServer();
                    } else {
                        FcMediaBean mMediasBean = new FcMediaBean();
                        String servicePath = (String) result.Data.getName();
                        mMediasBean.setName(servicePath);
                        if (mMapPhotos.size() == 1 && sourcePath.endsWith(".mp4")) {//视频
                            mMediasBean.setSeq(0);
                            mMediasBean.setExt(2);
                            mMediasBean.setWidth(miVideoWidth);
                            mMediasBean.setHeight(miVideoHeight);
                        } else {//图片
                            mMediasBean.setExt(1);
                            mMediasBean.setName(servicePath);
                        }
                        uploadThumb(thumbPath, mMediasBean);
                    }
                } else {//请求失败
                    FcToastUtils.show(LocaleController.getString("error_server_data", R.string.error_server_data));
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                    }
                }
            }

            @Override
            public void onError(Throwable throwable) {
                FcToastUtils.show(RxHelper.getInstance().getErrorInfo(throwable));
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
            }
        });
    }

    /**
     * @param thumb       图片
     * @param mMediasBean 和包含了原有的数据
     */
    private void uploadThumb(String thumb, FcMediaBean mMediasBean) {
        uploadFile(thumb, new DataListener<BResponse<FcMediaResponseBean>>() {
            @Override
            public void onResponse(BResponse<FcMediaResponseBean> result) {
                if (result != null && result.isState()) { //请求成功
                    currentUploadIndex++;
                    String servicePath = (String) result.Data.getName();
                    mMediasBean.setThum(servicePath);
                    mMediasList.add(mMediasBean);
                    if (mMapPhotos.size() == currentUploadIndex) {
                        sendDataToServer();
                    } else if (photoList != null && currentUploadIndex < photoList.size()) {
                        if (photoList.size() > 0) {
                            Map.Entry<String, String> entry = photoList.get(currentUploadIndex);
                            uploadSource(entry.getKey(), entry.getValue());
                        }
                    }
                } else {//请求失败
                    FcToastUtils.show(LocaleController.getString("error_server_data", R.string.error_server_data));
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                    }
                }
            }

            @Override
            public void onError(Throwable throwable) {
                FcToastUtils.show(RxHelper.getInstance().getErrorInfo(throwable));
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
            }
        });
    }

    @Override
    public void getUploadUrlFailed(String msg) {
        super.getUploadUrlFailed(msg);
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    public void onUploadFileError(String msg) {
        FcToastUtils.show(msg);
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    /**
     * 设置话题
     *
     * @param viewTopics
     */
    private void setTopicsInfo(TagFlowLayout viewTopics) {
        viewTopics.removeAllViews();
        viewTopics.setVisibility(View.VISIBLE);
        viewTopics.setAdapter(tagadapter = new TagAdapter<RespTopicBean.Item>(new ArrayList<>()) {
            @Override
            public View getView(FlowLayout parent, int position, RespTopicBean.Item value) {
                MryTextView tv = (MryTextView) LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_child_view_topics, null);
                MryRoundButtonDrawable bg = new MryRoundButtonDrawable();
                bg.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundGray)));
                bg.setIsRadiusAdjustBounds(true);
                bg.setStrokeWidth(0);
                tv.setBackground(bg);
                tv.setTextColor(Theme.key_windowBackgroundWhiteBlackText);
                SpannableStringBuilder stringBuilder = new SpannableStringBuilder(value.TopicName);
                stringBuilder.insert(0, "# ");
                stringBuilder.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), 0, 1, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                tv.setText(stringBuilder);
                return tv;
            }
        });
    }
}
