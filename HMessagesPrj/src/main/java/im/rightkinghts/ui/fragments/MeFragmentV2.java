package im.rightkinghts.ui.fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.blankj.utilcode.util.AppUtils;
import com.blankj.utilcode.util.ScreenUtils;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.network.OSSChat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.tgnet.TLRPCFriendsHub;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.MediaActivity;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.StickersActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.CombinedDrawable;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.McShareDialog;
import im.rightkinghts.ui.hcells.IndexTextCell2;
import im.rightkinghts.ui.hui.cdnvip.CdnVipCenterActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcAlbumActivity;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.mine.MryLanguageSelectActivity;
import im.rightkinghts.ui.hui.mine.MryThemeActivity;
import im.rightkinghts.ui.hui.mine.NewUserInfoActivity;
import im.rightkinghts.ui.hui.mine.PrivacyAndSafeActivity;
import im.rightkinghts.ui.hui.mine.QrCodeActivity;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.sliding.SlidingLayout;
import im.rightkinghts.ui.settings.DataAndStoreSettingActivity;
import im.rightkinghts.ui.settings.NoticeAndSoundSettingActivity;
import im.rightkinghts.ui.wallet.WalletActivity;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/9/26 21:15
 * Description: 个人界面
 */
public class MeFragmentV2 extends BaseFmts implements NotificationCenter.NotificationCenterDelegate {

    private RecyclerListView listView;
    private ListAdapter listAdapter;
    private LinearLayoutManager layoutManager;

    private int avatarRow = -1;
    private int avatarEmptyRow = -1;
    private int pcLoginRow = -1;
    //数字货币
    private int digitalcurrency = -1;
    //直播收益
    private int liveIncomeRow = -1;
    private int digitalcurrencyEmptyRow = -1;

    //抖音cdn vip
    private int cdnVipRow = -1;
    private int cdnVipEmptyRow = -1;

    private int newWalletRow = -1;
    private int newWalletEmptyRow = -1;
    private int gamesCenterEmptyRow = -1;
    private int notifyRow = -1;
    private int privacyRow = -1;
    private int dataRow = -1;
    private int appearanceRow = -1;
    private int langRow = -1;
    private int dataEmptyRow = -1;

    private int faqRow = -1;
    private int aboutRow = -1;
    private int inviteFriends = -1;
    private int serviceRow = -1;
    private int serviceEmptyRow = -1;

    private int rowCount;
    private BackupImageView avatarImage;
    private String TAG = MeFragmentV2.class.getSimpleName();
    private RespFcUserStatisticsBean fcActionCountBean;
    private TLRPC.UserFull userFull;

    private int pressCount;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateRows();

        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.cdnVipBuySuccess);
    }

    @SuppressLint({"RtlHardcoded", "SetTextI18n", "ApplySharedPref"})
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context context = getContext();

        SlidingLayout root = new SlidingLayout(context);
        fragmentView = root;
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        /*FrameLayout fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        root.addView(fragmentView, LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT);*/

        listView = new RecyclerListView(context);
        listView.setHasFixedSize(true);
        listView.setNestedScrollingEnabled(false);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        listView.setVerticalScrollBarEnabled(false);
        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        root.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));

        MryTextView tvVersion = new MryTextView(context);
        tvVersion.setTextSize(12);
        tvVersion.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        tvVersion.setText(LocaleController.getString(R.string.AppName) + "Android Client v" + AppUtils.getAppVersionName());
        root.addView(tvVersion, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, AndroidUtilities.dp(10)));
        tvVersion.setOnLongClickListener(v -> {
//            pressCount++;
//            if (pressCount >= 2) {
//                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
//                builder.setTitle(LocaleController.getString("DebugMenu", R.string.DebugMenu));
//                CharSequence[] items;
//                items = new CharSequence[]{
//                        LocaleController.getString("DebugSendLogs", R.string.DebugSendLogs),
//                        LocaleController.getString("DebugClearLogs", R.string.DebugClearLogs),
//                        BuildVars.LOGS_ENABLED ? LocaleController.getString("DebugMenuDisableLogs", R.string.DebugMenuDisableLogs) : LocaleController.getString("DebugMenuEnableLogs", R.string.DebugMenuEnableLogs),
//                };
//                builder.setItems(items, (dialog, which) -> {
//                    if (which == 0) {
//                        sendLogs();
//                    } else if (which == 1) {
//                        FileLog.cleanupLogs();
//                    } else if (which == 2) {
//                        BuildVars.LOGS_ENABLED = !BuildVars.LOGS_ENABLED;
//                        SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
//                        sharedPreferences.edit().putBoolean("logsEnabled", BuildVars.LOGS_ENABLED).commit();
//                    }
//                });
//                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
//                showDialog(builder.create());
//            }
            LogUpLoad.uploadLogFile(getUserConfig().clientUserId);
            return true;
        });

        listAdapter = new ListAdapter(context);
        listView.setAdapter(listAdapter);

        listView.setOnItemClickListener((view, position) -> {
            if (position == avatarRow) {
                //presentFragment(new MrySettingActivity());
            } else if (position == newWalletRow) {
                presentFragment(new WalletActivity());
            } else if (position == notifyRow) {
                presentFragment(new NoticeAndSoundSettingActivity());
            } else if (position == privacyRow) {
                presentFragment(new PrivacyAndSafeActivity());
            } else if (position == dataRow) {
                presentFragment(new DataAndStoreSettingActivity());
            } else if (position == appearanceRow) {
                presentFragment(new MryThemeActivity(MryThemeActivity.THEME_TYPE_BASIC));
            } else if (position == langRow) {
                presentFragment(new MryLanguageSelectActivity());
            } else if (position == aboutRow) {
                presentFragment(new AboutAppActivity());
            } else if (position == inviteFriends) {
                McShareDialog mcShareDialog = new McShareDialog(context, MeFragmentV2.this);
                mcShareDialog.setUser(getUserConfig().getCurrentUser());
                mcShareDialog.initData();
            } else if (position == serviceRow) {
                getServerUrl();
            }
            //数字钱包
            else if (position == digitalcurrency) {
            } else if (position == liveIncomeRow) {
//                presentFragment(new LiveIncomeActivity());
            } else if (position == cdnVipRow) {
                presentFragment(new CdnVipCenterActivity());
            } else if (position == pcLoginRow) {
                //presentFragment(new AboutPcLoginActivity());
                ToastUtils.show("Developing...");
            } else if (position == faqRow) {
                ToastUtils.show("Developing...");
                //presentFragment(new FeedbackActivity());
            } else {
                if (position != gamesCenterEmptyRow || position != dataEmptyRow || position != serviceEmptyRow) {
                    return;
                }
                ToastUtils.show(R.string.NotSupport);
            }
        });
        return root;
    }

    private void getServerUrl() {
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
        OSSChat.getInstance().sendOSSRequest(new OSSChat.OSSChatCallback() {
            @Override
            public void onSuccess(String url) {
                progressDialog.dismiss();
                Log.d("bond", "客服链接 = " + url);
//                presentFragment(DiscoveryJumpToPage.toPage("联系客服", url));
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.putExtra(android.provider.Browser.EXTRA_CREATE_NEW_TAB, true);
                intent.putExtra(android.provider.Browser.EXTRA_APPLICATION_ID, getParentActivity().getPackageName());
                getParentActivity().startActivity(intent);
            }

            @Override
            public void onFail() {
                progressDialog.dismiss();
                ToastUtils.show("获取客服链接失败");
            }
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MessagesController.getInstance(currentAccount).loadUserInfo(UserConfig.getInstance(currentAccount).getCurrentUser(), true, classGuid);
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onResumeForBaseFragment() {
        super.onResumeForBaseFragment();
        if (!BuildVars.DEBUG_VERSION) {
            getFcLocation();
        }
        getActionCount();
        if (listAdapter != null && !isFirstTimeInThisPage()) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private boolean isRequestActionCount = false;//是否在请求数据

    /**
     * 获取顶部数据统计
     */
    private void getActionCount() {
        /*if (getUserConfig().getCurrentUser() != null && !isRequestActionCount) {
            isRequestActionCount = true;
            Observable<BResponse<RespFcUserStatisticsBean>> observable = ApiFactory.getInstance().getApiMomentForum().getActionCount(getUserConfig().getCurrentUser().id);
            RxHelper.getInstance().sendRequest(TAG, observable, new Consumer<BResponse<RespFcUserStatisticsBean>>() {
                @Override
                public void accept(BResponse<RespFcUserStatisticsBean> response) throws Exception {
                    isRequestActionCount = false;
                    if (response != null && response.isState()) {
                        fcActionCountBean = response.Data;
                        if (listAdapter != null) {
                            listAdapter.notifyDataSetChanged();
                        }
                    }
                }
            }, new Consumer<Throwable>() {
                @Override
                public void accept(Throwable throwable) throws Exception {
                    isRequestActionCount = false;
                }
            });
        }*/
    }

    private void updateRows() {
        avatarRow = -1;
        avatarEmptyRow = -1;
        newWalletRow = -1;
        gamesCenterEmptyRow = -1;
        digitalcurrency = -1;
        digitalcurrencyEmptyRow = -1;
        liveIncomeRow = -1;
        notifyRow = -1;
        privacyRow = -1;
        dataRow = -1;
        appearanceRow = -1;
        langRow = -1;
        dataEmptyRow = -1;
        aboutRow = -1;
        serviceRow = -1;
        serviceEmptyRow = -1;

        rowCount = 0;

        avatarRow = rowCount++;
        avatarEmptyRow = rowCount++;

        if (BuildVars.WALLET_ENABLE){
            newWalletRow = rowCount++;
            newWalletEmptyRow = rowCount++;
        }


        //pcLoginRow = rowCount++;
        /**
         * 2021/03/02去掉数字货币和直播收益功能
         */
        /*if (getMessagesController().enableDigitCoin) {
            digitalcurrency = rowCount++;
        }
        liveIncomeRow = rowCount++;
        digitalcurrencyEmptyRow = rowCount++;*/

        /*cdnVipRow = rowCount++;
        cdnVipEmptyRow = rowCount++;*/

        privacyRow = rowCount++;
        notifyRow = rowCount++;
        /*appearanceRow = rowCount++;*/
        langRow = rowCount++;
        /*dataRow = rowCount++;*/
        dataEmptyRow = rowCount++;

        //faqRow = rowCount++;
        /*inviteFriends = rowCount++;*/
        if (BuildVars.ENABLE_ME_ONLINE_SERVICE) {
//            serviceRow = rowCount++;
        }
        if (BuildVars.ENABLE_ME_ABOUT_APP) {
            aboutRow = rowCount++;
        }
        if (BuildVars.ENABLE_ME_ONLINE_SERVICE) {
//            serviceEmptyRow = rowCount++;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (avatarImage != null) {
            avatarImage.setImageDrawable(null);
        }
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.cdnVipBuySuccess);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.updateInterfaces) {
            int mask = (Integer) args[0];
            if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0 || (mask & MessagesController.UPDATE_MASK_NAME) != 0) {
                if (listAdapter != null) {
                    listAdapter.notifyItemChanged(avatarRow);
                }
            }
        } else if (id == NotificationCenter.userFullInfoDidLoad) {
            int userId = (int) args[0];
            if (userId == UserConfig.getInstance(currentAccount).getClientUserId()) {
                userFull = (TLRPC.UserFull) args[1];
                NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
                if (listAdapter != null) {
                    listAdapter.notifyItemChanged(avatarRow);
                }
            }
        }
        //cdn vip购买或者续费成功
        else if (id == NotificationCenter.cdnVipBuySuccess) {
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
            MessagesController.getInstance(currentAccount).loadFullUser(UserConfig.getInstance(currentAccount).getCurrentUser(), classGuid, true);
        }
    }

    private void saveImage(File file) {
        new Thread(() -> {
            Bitmap bitmap = null;
            try {
                if (file.exists())
                    file.delete();
                while (avatarImage.getImageReceiver().getBitmap() == null) {
                    Thread.sleep(10);
                }
                bitmap = avatarImage.getImageReceiver().getBitmap();
                //File file = new File(AndroidUtilities.getCacheDir().getPath() + File.separator + "user_avatar.jpg");
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                out.flush();
                out.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void notifyUpdateWalletRow() {
        if (listAdapter != null) {
            updateRows();
            listAdapter.notifyDataSetChanged();
        }
    }

    /**
     * get friend circle base url
     * 获取朋友圈接口主域名
     */
    private void getFcLocation() {
        TLRPCFriendsHub.TL_GetOtherConfig req = new TLRPCFriendsHub.TL_GetOtherConfig();
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                FileLog.e("get friend hub base url failed" + error.text);
            } else {
                TLRPCFriendsHub.TL_OtherConfig result = (TLRPCFriendsHub.TL_OtherConfig) response;
                try {
                    if (result.data != null && !TextUtils.isEmpty(result.data.data)) {
                        JSONObject jsonObject = new JSONObject(result.data.data);
                        int payTurn = jsonObject.getInt("PayTurn");
                        if ((payTurn == 1) != BuildVars.WALLET_ENABLE) {
//                            BuildVars.WALLET_ENABLE = payTurn == 1;
                            AndroidUtilities.runOnUIThread(() -> notifyUpdateWalletRow());
                        }
                    }
                } catch (Exception e) {
                }
            }
        });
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
                    avatarImage.getLocationInWindow(coords);
                    PhotoViewer.PlaceProviderObject object = new PhotoViewer.PlaceProviderObject();
                    object.viewX = coords[0];
                    object.viewY = coords[1] - (Build.VERSION.SDK_INT >= 21 ? 0 : AndroidUtilities.statusBarHeight);
                    object.parentView = avatarImage;
                    object.imageReceiver = avatarImage.getImageReceiver();
                    object.dialogId = UserConfig.getInstance(currentAccount).getClientUserId();
                    object.thumb = object.imageReceiver.getBitmapSafe();
                    object.size = -1;
                    object.radius = avatarImage.getImageReceiver().getRoundRadius();
                    object.scale = avatarImage.getScaleX();
                    return object;
                }
            }
            return null;
        }

        @Override
        public void willHidePhotoViewer() {
            avatarImage.getImageReceiver().setVisible(true, true);
        }
    };


    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    IndexTextCell2 cell = (IndexTextCell2) holder.itemView;
                    if (position == pcLoginRow) {
                        cell.setTextAndIcon("PC版登录", R.mipmap.fmt_me_pc, R.mipmap.icon_arrow_right, true);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == digitalcurrency) {
                        cell.setTextAndIcon(LocaleController.getString("digitalcurrency", R.string.digitalcurrency), R.drawable.fmt_mev2_digitalcurrency, R.mipmap.icon_arrow_right, true);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == liveIncomeRow) {
                        cell.setTextAndIcon(LocaleController.getString("LiveIncome", R.string.LiveIncome), R.drawable.fmt_live_income, R.mipmap.icon_arrow_right, false);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == cdnVipRow) {
                        cell.setTextAndIcon(LocaleController.getString("OpenCdnVip", R.string.OpenCdnVip), R.drawable.fmt_live_income, R.mipmap.icon_arrow_right, false);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == notifyRow) {
                        cell.setTextAndIcon(LocaleController.getString("NotificationsAndSounds", R.string.NotificationsAndSounds), R.drawable.fmt_mev2_notify, R.mipmap.icon_arrow_right, true);
                    } else if (position == privacyRow) {
                        cell.setTextAndIcon(LocaleController.getString("PrivacySettings", R.string.PrivacySettings), R.drawable.fmt_mev2_privacy, R.mipmap.icon_arrow_right, true);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == appearanceRow) {
                        cell.setTextAndIcon(LocaleController.getString("Appearance", R.string.Appearance), R.drawable.fmt_mev2_theme, R.mipmap.icon_arrow_right, true);
                    } else if (position == dataRow) {
                        cell.setTextAndIcon(LocaleController.getString("DataSettings", R.string.DataSettings), R.drawable.fmt_mev2_data, R.mipmap.icon_arrow_right, false);
                    } else if (position == langRow) {
                        cell.setTextAndIcon(LocaleController.getString("LanguageSetting", R.string.LanguageSetting), R.drawable.fmt_mev2_lang, R.mipmap.icon_arrow_right, false);
                        cell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == faqRow) {
                        cell.setTextAndIcon(LocaleController.getString("faq", R.string.faq), R.drawable.fmt_mev2_faq, R.mipmap.icon_arrow_right, true);
//                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == aboutRow) {
                        cell.setTextAndIcon(LocaleController.getString("AboutApp", R.string.AboutApp), R.drawable.fmt_mev2_about, R.mipmap.icon_arrow_right, false);
                        cell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == serviceRow) {
                        cell.setTextAndIcon(LocaleController.getString("OnlineService", R.string.OnlineService), R.drawable.fmt_mev2_service, R.mipmap.icon_arrow_right, true);
//                        cell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == inviteFriends) {
                        cell.setTextAndIcon(LocaleController.getString("MeInviteFriends", R.string.MeInviteFriends), R.drawable.fmt_mev2_friends, R.mipmap.icon_arrow_right, true);
                    }
                    break;
                }
                case 2: {
                    IndexTextCell2 cell = (IndexTextCell2) holder.itemView;
                    if (newWalletRow == holder.getAdapterPosition()) {
                        cell.setTextAndIcon(LocaleController.getString("WalletCenter", R.string.WalletCenter),R.mipmap.fmt_me_wallet, R.mipmap.icon_arrow_right, false);
                        cell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else {
                        ((IndexTextCell2) holder.itemView).setTextAndIcon(LocaleController.getString("WalletCenter", R.string.WalletCenter),
                                R.mipmap.fmt_me_wallet, R.mipmap.icon_arrow_right, false);
                    }
                    break;
                }
                case 3: {
                    ((IndexTextCell2) holder.itemView).setTextAndIcon(LocaleController.getString("GameCenter", R.string.GameCenter), R.mipmap.fmt_me_games, R.mipmap.icon_arrow_right, false);
                    break;
                }
                case 4: {
                    View sectionCell = holder.itemView;
                    sectionCell.setTag(position);
                    Drawable drawable;
                    if (position == serviceEmptyRow) {
                        drawable = Theme.getThemedDrawable(mContext, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow);
                    } else {
                        drawable = Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow);
                    }
                    CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray)), drawable);
                    combinedDrawable.setFullsize(true);
//                    sectionCell.setBackgroundDrawable(combinedDrawable);
                    break;
                }
                case 1:
                    FrameLayout frameLayout = holder.itemView.findViewById(R.id.containerLayout);
//                    frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
//                    frameLayout.findViewById(R.id.containerTop).setBackground(context.getResources().getDrawable(R.drawable.me_containerytop_bg));
//                    frameLayout.setBackground(context.getResources().getDrawable(R.drawable.me_containerytop_bg));

                    LinearLayout linearLayout = holder.itemView.findViewById(R.id.ll_fmt_nav_container);
                    linearLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(6), Theme.getColor(Theme.key_windowBackgroundWhite)));

                    ImageView ivHeaderQRCode = holder.itemView.findViewById(R.id.ivHeaderQRCode);

//                    FrameLayout flAvatarContainer = holder.itemView.findViewById(R.id.flAvatarContainer);
//                    flAvatarContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8f), 0xfffffdea));
                    avatarImage = holder.itemView.findViewById(R.id.bivHeaderAvatar);
                    TextView tvUsername = holder.itemView.findViewById(R.id.tvUsername);
//                    TextView tvUserphone = holder.itemView.findViewById(R.id.tvUserphone);

                    TextView tvDynamic = holder.itemView.findViewById(R.id.tv_dynamic);
                    TextView tvFocus = holder.itemView.findViewById(R.id.tv_focus);
                    TextView tvLikes = holder.itemView.findViewById(R.id.tv_likes);
                    TextView tvFans = holder.itemView.findViewById(R.id.tv_fans);
                    tvDynamic.setText(LocaleController.getString("Dynamic", R.string.firendscircle_dynamic));
                    tvFocus.setText(LocaleController.getString("Focus", R.string.firendscircle_attention));
                    tvLikes.setText(LocaleController.getString("Likes", R.string.firendscircle_get_zan));
                    tvFans.setText(LocaleController.getString("Fans", R.string.firendscircle_fans));
                    TextView tvDynamicNum = holder.itemView.findViewById(R.id.tv_dynamic_num);
                    TextView tvFocusNum = holder.itemView.findViewById(R.id.tv_focus_num);
                    TextView tvLikesNum = holder.itemView.findViewById(R.id.tv_likes_num);
                    TextView tvFansNum = holder.itemView.findViewById(R.id.tv_fans_num);

                    RelativeLayout walletLayout = holder.itemView.findViewById(R.id.rlWalletLayout);
                    FrameLayout albumLayout = holder.itemView.findViewById(R.id.flAlbumLayou);
                    FrameLayout collectionLayout = holder.itemView.findViewById(R.id.flCollectionLayou);
                    FrameLayout emojiLayout = holder.itemView.findViewById(R.id.flEmojiLayout);
                    TextView tvWalletText = holder.itemView.findViewById(R.id.tvWalletText);
                    tvWalletText.setText(LocaleController.getString("Wallet", R.string.Wallet));
                    TextView tvAlbumText = holder.itemView.findViewById(R.id.tvAlbumText);
                    tvAlbumText.setText(LocaleController.getString("Album", R.string.Album));
                    TextView tvCollectionText = holder.itemView.findViewById(R.id.tvCollectionText);
                    tvCollectionText.setText(LocaleController.getString("Collection", R.string.Collection));
                    TextView tvStickerText = holder.itemView.findViewById(R.id.tvStickerText);
                    View parentUserName = holder.itemView.findViewById(R.id.parentUserName);
                    parentUserName.setOnClickListener(v -> presentFragment(new NewUserInfoActivity()));
//                    View ivCdnVipFlag = holder.itemView.findViewById(R.id.ivCdnVipFlag);
                    tvStickerText.setText(LocaleController.getString("Sticker", R.string.Sticker));
                    walletLayout.setVisibility(getMessagesController().enableWallet ? View.VISIBLE : View.GONE);

                    TLRPC.User user = UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser();
                    if (user == null) {
                        return;
                    }
//                    AvatarDrawable avatarDrawable = new AvatarDrawable();
//                    avatarDrawable.setTextSize(AndroidUtilities.dp(16));
//                    avatarDrawable.setInfo(user);
                    Drawable drawable = getResources().getDrawable(R.drawable.ic_head_def);
                    tvUsername.setText(UserObject.getName(user));
                    int unMaxWidth = ScreenUtils.getScreenWidth() - AndroidUtilities.dp(197);
                    if (unMaxWidth > 0) {
                        tvUsername.setMaxWidth(unMaxWidth);
                    }
//                    if (userFull instanceof TLRPCContacts.CL_userFull_v1 && ((TLRPCContacts.CL_userFull_v1) userFull).getExtendBean().cdnVipIsAvailable()) {
//                        ivCdnVipFlag.setVisibility(View.VISIBLE);
//                    } else {
//                        ivCdnVipFlag.setVisibility(View.GONE);
//                    }
//                    tvUserphone.setVisibility(TextUtils.isEmpty(user.username) ? View.GONE : View.VISIBLE);
//                    if (!TextUtils.isEmpty(user.username)) {
//                        tvUserphone.setText(user.username);
//                    }
                    avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
                    avatarImage.getImageReceiver().setCurrentAccount(currentAccount);
//                    avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                    avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", drawable, user);
//                    holder.itemView.setOnClickListener(v -> presentFragment(new UserInfoActivity()));
                    holder.itemView.setOnClickListener(v -> presentFragment(new NewUserInfoActivity()));
                    avatarImage.setOnClickListener(v -> {
                        TLRPC.User user1 = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
                        if (user1 != null && user1.photo != null && user1.photo.photo_big != null) {
                            PhotoViewer.getInstance().setParentActivity(getParentActivity());
                            if (user1.photo.dc_id != 0) {
                                user1.photo.photo_big.dc_id = user1.photo.dc_id;
                            }
                            PhotoViewer.getInstance().openPhoto(user1.photo.photo_big, provider);
                        }

                    });

                    File file = new File(AndroidUtilities.getCacheDir().getPath() + File.separator + "user_avatar.jpg");
                    if ((user.photo instanceof TLRPC.TL_userProfilePhoto))
                        saveImage(file);
                    else {
                        if (file.exists())
                            file.delete();
                    }
                    ivHeaderQRCode.setOnClickListener(v -> {
                        QrCodeActivity qrCodeActivity = new QrCodeActivity(getUserConfig().getClientUserId());
                        presentFragment(qrCodeActivity);
                    });

                    if (fcActionCountBean != null) {
                        tvDynamicNum.setText(Integer.toString(fcActionCountBean.getForumCount()));
                        tvFocusNum.setText(Integer.toString(fcActionCountBean.getFollowCount()));
                        tvLikesNum.setText(Integer.toString(fcActionCountBean.getThumbCount()));
                        tvFansNum.setText(Integer.toString(fcActionCountBean.getFansCount()));
                    }

                    walletLayout.setBackground(Theme.getSelectorDrawable(false));
                    albumLayout.setBackground(Theme.getSelectorDrawable(false));
                    collectionLayout.setBackground(Theme.getSelectorDrawable(false));
                    emojiLayout.setBackground(Theme.getSelectorDrawable(false));

                    walletLayout.setOnClickListener(v -> {
//                        presentFragment(new WalletMainActivity());
                    });
                    albumLayout.setOnClickListener(v -> {
//                        ToastUtils.show("Developing...");
                        presentFragment(new FcAlbumActivity());
                    });
                    collectionLayout.setOnClickListener(v -> {
//                        ToastUtils.show("Developing...");

                        /*Bundle args = new Bundle();
                        args.putInt("user_id", UserConfig.getInstance(currentAccount).getClientUserId());
                        presentFragment(new ChatActivity(args));*/

                        Bundle args = new Bundle();
                        args.putLong("dialog_id", UserConfig.getInstance(currentAccount).getClientUserId());
                        MediaActivity fragment = new MediaActivity(args, new int[]{-1, -1, -1, -1, -1});
                        TLRPC.ChatFull chatFull = getMessagesController().getChatFull(UserConfig.getInstance(currentAccount).getClientUserId());
                        fragment.setChatInfo(chatFull);
                        presentFragment(fragment);

                    });
                    emojiLayout.setOnClickListener(v -> presentFragment(new StickersActivity(MediaDataController.TYPE_IMAGE)));
                    break;
                default:
                    break;
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == avatarRow || position == pcLoginRow || position == aboutRow
                    || position == notifyRow || position == privacyRow || position == dataRow || position == digitalcurrency || position == cdnVipRow || position == faqRow
                    || position == appearanceRow || position == langRow || position == serviceRow || position == newWalletRow;
        }

        @SuppressLint("InflateParams")
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 0: {
                    view = new IndexTextCell2(mContext, AndroidUtilities.dp(1));
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 1:
                    view = LayoutInflater.from(mContext).inflate(R.layout.fmt_header_layout, null, false);
                    View ivQrcode = view.findViewById(R.id.ivHeaderQRCode);
//                    if (ivQrcode != null) {
//                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//                        lp.rightMargin = AndroidUtilities.dp(16);
//                        lp.topMargin = ActionBar.getCurrentActionBarHeight();
//                        lp.gravity = Gravity.TOP | Gravity.END;
//                        ivQrcode.setLayoutParams(lp);
//                    }
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(284)));
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(220)));
                    break;
                case 2: {
                    view = new IndexTextCell2(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT,
                            RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 3: {
                    view = new IndexTextCell2(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 4:
                    view = new View(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(10));
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            if (position == avatarRow) {
                return 1;
            } else if (position == newWalletRow) {
                return 2;
            } else if (position == gamesCenterEmptyRow || position == dataEmptyRow || position == serviceEmptyRow || position == newWalletEmptyRow
                    || position == digitalcurrencyEmptyRow || position == avatarEmptyRow || position == cdnVipEmptyRow) {
                return 4;
            } else {
                return 0;
            }
        }
    }


    @Override
    protected void onDialogDismiss(Dialog dialog) {
        super.onDialogDismiss(dialog);
        pressCount = 0;
    }

    private void sendLogs() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setCanCancel(false);
        progressDialog.show();
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File sdCard = ApplicationLoader.applicationContext.getExternalFilesDir(null);
                File dir = new File(sdCard.getAbsolutePath() + "/logs");

                File zipFile = new File(dir, "logs.zip");
                if (zipFile.exists()) {
                    zipFile.delete();
                }

                File[] files = dir.listFiles();

                boolean[] finished = new boolean[1];

                BufferedInputStream origin = null;
                ZipOutputStream out = null;
                try {
                    FileOutputStream dest = new FileOutputStream(zipFile);
                    out = new ZipOutputStream(new BufferedOutputStream(dest));
                    byte[] data = new byte[1024 * 64];

                    for (int i = 0; i < files.length; i++) {
                        FileInputStream fi = new FileInputStream(files[i]);
                        origin = new BufferedInputStream(fi, data.length);

                        ZipEntry entry = new ZipEntry(files[i].getName());
                        out.putNextEntry(entry);
                        int count;
                        while ((count = origin.read(data, 0, data.length)) != -1) {
                            out.write(data, 0, count);
                        }
                        if (origin != null) {
                            origin.close();
                            origin = null;
                        }
                    }
                    finished[0] = true;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (origin != null) {
                        origin.close();
                    }
                    if (out != null) {
                        out.close();
                    }
                }

                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.dismiss();
                    } catch (Exception ignore) {

                    }
                    if (finished[0]) {
                        Uri uri;
                        if (Build.VERSION.SDK_INT >= 24) {
                            uri = FileProvider.getUriForFile(getParentActivity(), BuildConfig.APPLICATION_ID + ".provider", zipFile);
                        } else {
                            uri = Uri.fromFile(zipFile);
                        }

                        Intent i = new Intent(Intent.ACTION_SEND);
                        if (Build.VERSION.SDK_INT >= 24) {
                            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        }
                        i.setType("message/rfc822");
                        i.putExtra(Intent.EXTRA_EMAIL, "");
                        i.putExtra(Intent.EXTRA_SUBJECT, "Logs from " + LocaleController.getInstance().formatterStats.format(System.currentTimeMillis()));
                        i.putExtra(Intent.EXTRA_STREAM, uri);
                        getParentActivity().startActivityForResult(Intent.createChooser(i, "Select email application."), 500);
                    } else {
                        ToastUtils.show(R.string.ErrorOccurred);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 联系客服操作
     */
    public static void performService(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        int currentAccount = fragment.getCurrentAccount();
        final SharedPreferences preferences = MessagesController.getMainSettings(currentAccount);
        int uid = preferences.getInt("support_id", 0);
        TLRPC.User supportUser = null;
        if (uid != 0) {
            supportUser = MessagesController.getInstance(currentAccount).getUser(uid);
            if (supportUser == null) {
                String userString = preferences.getString("support_user", null);
                if (userString != null) {
                    try {
                        byte[] datacentersBytes = Base64.decode(userString, Base64.DEFAULT);
                        if (datacentersBytes != null) {
                            SerializedData data = new SerializedData(datacentersBytes);
                            supportUser = TLRPC.User.TLdeserialize(data, data.readInt32(false), false);
                            if (supportUser != null && supportUser.id == 333000) {
                                supportUser = null;
                            }
                            data.cleanup();
                        }
                    } catch (Exception e) {
                        FileLog.e(e);
                        supportUser = null;
                    }
                }
            }
        }
        if (supportUser == null) {
            final AlertDialog progressDialog = new AlertDialog(fragment.getParentActivity(), 3);
            progressDialog.setCanCancel(true);
            progressDialog.show();
            TLRPC.TL_help_getSupport req = new TLRPC.TL_help_getSupport();
            int requestToken = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                if (error == null) {
                    final TLRPC.TL_help_support res = (TLRPC.TL_help_support) response;
                    AndroidUtilities.runOnUIThread(() -> {
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putInt("support_id", res.user.id);
                        SerializedData data = new SerializedData();
                        res.user.serializeToStream(data);
                        editor.putString("support_user", Base64.encodeToString(data.toByteArray(), Base64.DEFAULT));
                        editor.apply();
                        data.cleanup();
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(res.user);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, true, true);
                        MessagesController.getInstance(currentAccount).putUser(res.user, false);
                        Bundle args = new Bundle();
                        args.putInt("user_id", res.user.id);
                        fragment.presentFragment(new ChatActivity(args));
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                    });
                }
            });
            if (progressDialog != null) {
                progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(UserConfig.selectedAccount).cancelRequest(requestToken, true));
            }
        } else {
            MessagesController.getInstance(currentAccount).putUser(supportUser, true);
            Bundle args = new Bundle();
            args.putInt("user_id", supportUser.id);
            fragment.presentFragment(new ChatActivity(args));
        }
    }

}
