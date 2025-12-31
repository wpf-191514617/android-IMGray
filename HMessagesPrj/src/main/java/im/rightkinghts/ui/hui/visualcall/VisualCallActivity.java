package im.rightkinghts.ui.hui.visualcall;

import static com.ding.rtc.DingRtcEngine.DingRtcAudioTrack.DingRtcAudioTrackMic;
import static com.ding.rtc.DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackBoth;
import static com.ding.rtc.DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera;
import static com.ding.rtc.DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen;
import static org.webrtc.alirtcInterface.ALI_RTC_INTERFACE.TransportStatus.Network_Bad;
import static org.webrtc.alirtcInterface.ALI_RTC_INTERFACE.TransportStatus.Network_Disconnected;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.SoundPool;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ding.rtc.DingRtcAuthInfo;
import com.ding.rtc.DingRtcEngine;
import com.ding.rtc.DingRtcEngineEventListener;
import com.ding.rtc.DingRtcRemoteUserInfo;
import com.socks.library.KLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import ezy.assist.compat.SettingsCompat;
import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCCall;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.DragFrameLayout;
import im.rightkinghts.ui.hviews.dialogs.Util;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.helper.MryDeviceHelper;


/**
 * Copyright (C), 2019,
 * <p>
 * date: 2020/2/12
 * description: 视频电话
 */
public class VisualCallActivity extends Activity implements NotificationCenter.NotificationCenterDelegate {
    @BindView(R.id.img_operate_a)
    ImageView img_operate_a; //静音  切换语音
    @BindView(R.id.lin_operate_a)
    LinearLayout lin_operate_a; //静音  切换语音
    @BindView(R.id.txt_operate_a)
    ColorTextView txt_operate_a;

    @BindView(R.id.img_operate_b)
    ImageView img_operate_b;  //挂断
    @BindView(R.id.lin_operate_b)
    LinearLayout lin_operate_b; //挂断
    @BindView(R.id.txt_operate_b)
    ColorTextView txt_operate_b;

    @BindView(R.id.img_operate_c)
    ImageView img_operate_c;//免提  切换摄像头
    @BindView(R.id.lin_operate_c)
    LinearLayout lin_operate_c; //免提
    @BindView(R.id.txt_operate_c)
    ColorTextView txt_operate_c;

    @BindView(R.id.rel_video_user)
    RelativeLayout rel_video_user;//视频电话的用户信息
    @BindView(R.id.rel_voice_user)
    RelativeLayout rel_voice_user;//语音电话的用户信息


    @BindView(R.id.rel_visual_call_b)
    RelativeLayout rel_visual_call_b;//接听界面
    @BindView(R.id.img_pre_receive)
    ImageView img_pre_receive;//接听按钮

    @BindView(R.id.rel_visual_call_a)
    LinearLayout rel_visual_call_a;//拨打界面


    @BindView(R.id.txt_pre_change_to_voice)
    TextView txt_pre_change_to_voice;//切换到语音通话

    //    @BindView(R.id.sf_local_view)
//    SurfaceView mLocalView;//视频
    @BindView(R.id.chart_content_userlist)
    RecyclerView chartUserListView;//视频

    @BindView(R.id.chart_video_container)
    DragFrameLayout chart_video_container;//视频


    protected Context mContext;
    @BindView(R.id.txt_tip)
    TextView txtTip;
    @BindView(R.id.chr_visualcall_time)
    Chronometer chrVisualcallTime;
    @BindView(R.id.txt_visualcall_status)
    ColorTextView txtVisualcallStatus;
    @BindView(R.id.ll_big_window)
    LinearLayout llBigWindow;

    protected SurfaceView surfaceView = null;
    @BindView(R.id.img_video_user_head)
    BackupImageView imgVideoUserHead;
    @BindView(R.id.img_user_head)
    BackupImageView imgUserHead;
    @BindView(R.id.txt_video_name)
    TextView txtVideoName;
    @BindView(R.id.txt_call_name)
    TextView txtCallName;
    @BindView(R.id.txt_video_status)
    ColorTextView txtVideoStatus;
    @BindView(R.id.txt_call_status)
    ColorTextView txtCallStatus;
    @BindView(R.id.ll_big_remote_view)
    LinearLayout llBigRemoteView;
    //    @BindView(R.id.sf_small_view)
//    SurfaceView sfSmallView;
    @BindView(R.id.ll_small_remote_view)
    LinearLayout llSmallRemoteView;
    @BindView(R.id.img_visualcall)
    ImageView imgVisualcall;
    /**
     * 1是拨打
     * 2是接听
     * 3是正在通话
     */
    private int VisualCallType = 1;
    protected SoundPool soundPool;
    DynamicPoint dynamicPoint;
    ArrayList<TLRPC.InputPeer> mUserArray;
    TLRPC.InputPeer ChannelPeer;
    private boolean misConnect = false;

    /**
     * 类型  1是语音   2是视频
     */
    private int callStyle = 2;

//    private boolean isOpenVoice = true;


    /**
     * SDK提供的对音视频通话处理的引擎类
     */
    private DingRtcEngine mAliRtcEngine;

    private String mUsername;
    private String mChannel = "0001";
    private boolean mIsAudioCapture = true;//是否音频采集
    private boolean mIsAudioPlay = true;//是否音频播放

    private RTCAuthInfo mRtcAuthInfo = new RTCAuthInfo();

    private long mlStart = 0, mlTipShow, mlLastClickTime = 0;

    protected byte mbytLocalPos = 1;  //本地预览在 0大窗口  1小窗口
    protected DingRtcEngine.DingRtcVideoCanvas aliVideoCanvasBig;
    protected DingRtcEngine.DingRtcVideoCanvas aliVideoCanvasSmall;
    protected int spConnectingId;
    protected boolean mBlnReceiveFeedBack = false;   //是否收到对方反馈
    private byte mbytIsForeground = 1, mbytExit = 0;  //前台
    private Timer timer = new Timer();
    private TimerTask timerTask = null;
    private byte REQUEST_CANCEL = -2 /*发起方已取消*/, VISUAL_CALL_BUSY = -3, REQUEST_NO_ANSWER = -4 /*对方无应答*/, REQUEST_NETWORK_ERROR = -5;
    private int miCallReceiverId = -1;
    private boolean mblnResetNoAnswer = false, mblnUnProcessChooseVoiceTip = false;
    private CallNetWorkReceiver callNetWorkReceiver;
    private byte mbytLastClickIndex = -1;    //上次点击按钮的索引
    private boolean mblnOtherIsPc = false;
    private byte mbytFPacketRecCount = 0;

    /**
     * 界面的显示
     */
    private void changeStatusView() {
        KLog.d("--------haha callStyle" + callStyle + "   VisualCallType" + VisualCallType);

        if (callStyle == 1) { //语音
            //关闭视频流
            if (mAliRtcEngine != null && mAliRtcEngine.isLocalVideoStreamPublished()) {
                KLog.d("--------关闭视频");
                mAliRtcEngine.publishLocalVideoStream(false);
            }


//            chartUserListView.setVisibility(View.GONE);
            chart_video_container.setVisibility(View.GONE);
            if (mLocalView != null) {
                mLocalView.setVisibility(View.GONE);
            }
            rel_video_user.setVisibility(View.GONE);
            rel_voice_user.setVisibility(View.VISIBLE);
            txt_pre_change_to_voice.setVisibility(View.GONE);

            if (VisualCallType == 1) {//拨打方
                rel_visual_call_b.setVisibility(View.GONE);
                rel_visual_call_a.setVisibility(View.VISIBLE);

                lin_operate_a.setVisibility(View.VISIBLE);
                lin_operate_c.setVisibility(View.GONE);
                if (mIsAudioPlay) {//有声音
                    img_operate_a.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_no_voice));
                } else {//静音
                    img_operate_a.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_no_voice_selected));
                }
//                if (mAliRtcEngine != null) {
//                    if (mAliRtcEngine.isSpeakerphoneEnabled()) {//免提
//                        img_operate_c.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visual_hands_free_selected));
//                    } else {//听筒
//                        img_operate_c.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_hands_free));
//                    }
//                }
                img_operate_c.setVisibility(View.INVISIBLE);
                txt_operate_b.setText(LocaleController.getString("Cancel", R.string.Cancel));

            } else if (VisualCallType == 2) {//接听方
                rel_visual_call_b.setVisibility(View.VISIBLE);
                rel_visual_call_a.setVisibility(View.GONE);

                img_pre_receive.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_receive_common));


            } else {//进行中
                rel_visual_call_b.setVisibility(View.GONE);
                rel_visual_call_a.setVisibility(View.VISIBLE);
                img_operate_c.setVisibility(View.VISIBLE);
                lin_operate_a.setVisibility(View.VISIBLE);
                lin_operate_c.setVisibility(View.VISIBLE);
                lin_operate_b.setVisibility(View.VISIBLE);
                chrVisualcallTime.setVisibility(View.VISIBLE);
                txtCallStatus.setVisibility(View.GONE);
                txt_operate_b.setText(LocaleController.getString("Str_visualcall_cancel", R.string.Str_visualcall_cancel));
                txt_operate_a.setText(LocaleController.getString(R.string.Str_visualcall_no_voice));
                txt_operate_c.setText(LocaleController.getString(R.string.Str_visualcall_hands_free));

                if (mIsAudioCapture) {//有声音
                    img_operate_a.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_no_voice));
                } else {//静音
                    img_operate_a.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_no_voice_selected));
                }
                if (mAliRtcEngine != null) {
                    if (mAliRtcEngine.isSpeakerphoneEnabled()) {//免提
                        img_operate_c.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visual_hands_free_selected));
                    } else {//听筒
                        img_operate_c.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_hands_free));
                    }
                }

            }


        } else {//视频电话
//            chartUserListView.setVisibility(View.VISIBLE);
            chart_video_container.setVisibility(View.VISIBLE);
            if (mLocalView != null) {
                mLocalView.setVisibility(View.VISIBLE);
            }
            rel_video_user.setVisibility(View.VISIBLE);
            rel_voice_user.setVisibility(View.GONE);
            //txt_pre_change_to_voice.setVisibility(View.VISIBLE);

            if (mAliRtcEngine != null && !mAliRtcEngine.isLocalVideoStreamPublished()) {
                KLog.d("--------打开视频");
                mAliRtcEngine.publishLocalAudioStream(true);
            }

            if (VisualCallType == 1) { //拨打方
                rel_visual_call_b.setVisibility(View.GONE);
                rel_visual_call_a.setVisibility(View.VISIBLE);

                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) txt_pre_change_to_voice.getLayoutParams();
                //设置各个方向上的间距
                params.setMargins(0, 0, 0, (int) Util.dp2px(mContext, 200));
                //改变控件的属性
                params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
                params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                txt_pre_change_to_voice.setLayoutParams(params);


                rel_video_user.setVisibility(View.VISIBLE);
                rel_voice_user.setVisibility(View.GONE);
                lin_operate_a.setVisibility(View.GONE);
                lin_operate_b.setVisibility(View.VISIBLE);
                lin_operate_c.setVisibility(View.GONE);
            } else if (VisualCallType == 2) {//接收方
                rel_visual_call_b.setVisibility(View.VISIBLE);

                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) txt_pre_change_to_voice.getLayoutParams();
                //设置各个方向上的间距
                params.setMargins(0, 0, (int) Util.dp2px(mContext, 34), (int) Util.dp2px(mContext, 213));
                //改变控件的属性
                params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
                params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                txt_pre_change_to_voice.setLayoutParams(params);

                rel_visual_call_a.setVisibility(View.GONE);

                img_pre_receive.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_video_receive));

            } else {//正在视频通话
                KLog.d("---------ai ");
                rel_visual_call_b.setVisibility(View.GONE);
                rel_visual_call_a.setVisibility(View.VISIBLE);
                chart_video_container.setVisibility(View.VISIBLE);

                txt_pre_change_to_voice.setVisibility(View.GONE);
                rel_video_user.setVisibility(View.GONE);
                rel_voice_user.setVisibility(View.GONE);
                lin_operate_a.setVisibility(View.VISIBLE);
                lin_operate_b.setVisibility(View.VISIBLE);
                lin_operate_c.setVisibility(View.VISIBLE);
                //切换语音
                img_operate_a.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_to_voice));
                txt_operate_a.setText(LocaleController.getString("Str_visualcall_to_voice", R.string.Str_visualcall_to_voice));
                //挂断
                img_operate_b.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_cancel_common));
                txt_operate_b.setText(LocaleController.getString("Str_visualcall_cancel", R.string.Str_visualcall_cancel));

                //切换摄像头
                img_operate_c.setBackgroundDrawable(mContext.getResources().getDrawable(R.drawable.visualcall_camera));
                txt_operate_c.setText(LocaleController.getString("Str_visualcall_change_camera", R.string.Str_visualcall_change_camera));


            }

        }
    }

    protected void regNetWorkReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        callNetWorkReceiver = new CallNetWorkReceiver();
        registerReceiver(callNetWorkReceiver, filter);
        callNetWorkReceiver.setCallBack(new CallNetWorkReceiver.NetWorkStateCallBack() {
            @Override
            public void onNetWorkConnected() {
                if (!mChannel.equals("0001"))
                    sendKeepLivePacket(mChannel);
            }

            @Override
            public void onNetWorkDisconnected() {

            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ApplicationLoader.mbytAVideoCallBusy = 2;
        setFullScreen();
        setContentView(R.layout.activity_visualcall);
        ButterKnife.bind(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ConnectionsManager.getInstance(UserConfig.selectedAccount).setAppPaused(false, false);

        mContext = this;
        dynamicPoint = new DynamicPoint();
        initRing();
        chart_video_container.setY(AndroidUtilities.statusBarHeight);
        mRtcAuthInfo.data = new RTCAuthInfo.RTCAuthInfo_Data();
        mUsername = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id + "";
        callStyle = getIntent().getIntExtra("CallType", 2);
        //setHeadImage(getIntent().getIntExtra("uid", -1));
        ArrayList<Integer> userIdArray = (ArrayList<Integer>) getIntent().getSerializableExtra("ArrayUser");
        ArrayList<Integer> channelIdArray = (ArrayList<Integer>) getIntent().getSerializableExtra("channel");
        KLog.d("---------VisualCallType" + VisualCallType + "   callStyle" + callStyle);
        mUserArray = new ArrayList<>();
        if (userIdArray != null && !userIdArray.isEmpty()) {
            for (int i : userIdArray) {
                mUserArray.add(AccountInstance.getInstance(UserConfig.selectedAccount).getMessagesController().getInputPeer(i));
            }
            miCallReceiverId = userIdArray.get(0);
            setHeadImage();
        }
        if (callStyle == 2)
            dynamicPoint.animForWaitting(LocaleController.getString("visual_call_video_waiting", R.string.visual_call_video_waiting), txtVideoStatus);
        else
            dynamicPoint.animForWaitting(LocaleController.getString("visual_call_waiting", R.string.visual_call_waiting), txtCallStatus);

        regNotification();
        initRTCEngineAndStartPreview();
        txtTip.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Color.parseColor("#CB2D2D2D")));
        mUserListAdapter = new ChartUserAdapter();
        mUserListAdapter.setOnSubConfigChangeListener(mOnSubConfigChangeListener);
        if (channelIdArray.isEmpty())
            ChannelPeer = null;
        else {
            ChannelPeer = AccountInstance.getInstance(UserConfig.selectedAccount).getMessagesController().getInputPeer(channelIdArray.get(0));
        }
        if (mGrantPermission)
            sendCallRequest();
        changeStatusView();

        chrVisualcallTime.setOnChronometerTickListener(chronometer -> {
            long time = SystemClock.elapsedRealtime() - chronometer.getBase();
            int h = (int) (time / 3600000);
            int m = (int) (time - h * 3600000) / 60000;
            int s = (int) (time - h * 3600000 - m * 60000) / 1000;
            if (h > 0)
                m = h * 60 + m;
            String mm = m < 10 ? "0" + m : m + "";
            String ss = s < 10 ? "0" + s : s + "";
            String timeFormat = mm + ":" + ss;
            chronometer.setText(timeFormat);
        });
        chart_video_container.setVisibility(View.GONE);
        if (mGrantPermission) {
            chart_video_container.postDelayed(() -> {
                if (!mBlnReceiveFeedBack && !mblnResetNoAnswer) {
                    processNoAnswer();
                }
            }, 35000);
            img_operate_a.postDelayed(() -> {
                if (!mBlnReceiveFeedBack && !mblnResetNoAnswer) {
                    processNoAnswerTip();
                }
            }, 15000);
        }
        regNetWorkReceiver();
        //ConnectionsManager.getInstance(UserConfig.selectedAccount).setAppPaused(false, false);
    }

    private void processNoAnswer() {
        //停止响铃
        if (spConnectingId != 0) {
            soundPool.stop(spConnectingId);
            spConnectingId = 0;
        }
        stopRtcAndService();
        int currentConnectionState = ConnectionsManager.getInstance(UserConfig.selectedAccount).getConnectionState();
        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {   //没网
            txtTip.setText(LocaleController.getString("visual_call_fail", R.string.visual_call_fail));
            //AVideoCallInterface.DiscardAVideoCall(mChannel, REQUEST_NETWORK_ERROR, callStyle == 2);//发取消的通知
        } else {
            txtTip.setText(LocaleController.getString("visual_call_no_answer_tip", R.string.visual_call_no_answer_tip));
        }
        AVideoCallInterface.DiscardAVideoCall(mChannel, REQUEST_NO_ANSWER, callStyle == 2);//发取消的通知
        txtTip.setVisibility(View.VISIBLE);
        setTipPos();
        txtVideoStatus.postDelayed(() -> finish(), 2000);
    }

    protected void processNoAnswerTip() {
        txtTip.setText(LocaleController.getString("visual_call_no_answer", R.string.visual_call_no_answer));
        txtTip.setVisibility(View.VISIBLE);
        setTipPos();
        txtCallStatus.postDelayed(() -> {
            if (!mBlnReceiveFeedBack)
                txtTip.setVisibility(View.GONE);
        }, 15000);
    }

    private void sendKeepLivePacket(String strId) {
        if (timerTask == null) {
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    ThreadUtils.runOnUiThread(() -> {
                        AVideoCallInterface.sendJumpPacket(strId, new AVideoCallInterface.AVideoRequestCallBack() {
                            @Override
                            public void onError(TLRPC.TL_error error) {

                            }

                            @Override
                            public void onSuccess(TLObject object) {
                                if (object instanceof TLRPCCall.TL_MeetModel) {
                                    TLRPCCall.TL_MeetModel model = (TLRPCCall.TL_MeetModel) object;
                                    if (model.id.equals(mChannel) && !model.video && callStyle == 2) {
                                        callStyle = 1;
                                        changeToVoice(false);
                                    }
                                }
                            }
                        });
                    });
                }
            };
            try {
                timer.schedule(timerTask, 14000, 14000);
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
    }

    private void sendCallRequest() {
//        int currentConnectionState = ConnectionsManager.getInstance(UserConfig.selectedAccount).getConnectionState();
//        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
//            if (bytCount < 15) {
//                bytCount++;
//                img_operate_b.postDelayed(this::sendCallRequest, 1000);
//            }else{
//                stopRtcAndService();
//                txtTip.setText(LocaleController.getString("visual_call_fail", R.string.visual_call_fail));
//                txtTip.setVisibility(View.VISIBLE);
//                setTipPos();
//                txtTip.postDelayed(this::finish, 2000);
//            }
//            return;
//        }

        AVideoCallInterface.StartAVideoCall(callStyle == 2, mUserArray, ChannelPeer, new AVideoCallInterface.AVideoRequestCallBack() {
            @Override
            public void onError(TLRPC.TL_error error) {
                if (error.text.equals("MUTUALCONTACTNEED")) {      //您和对方不是好友
                    txtTip.setText(LocaleController.getString("visual_call_no_friend_tip", R.string.visual_call_no_friend_tip));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                } else if (error.text.equals("VIDEO_RPC_ERROR")) {    //服务器错误
                    txtTip.setText(LocaleController.getString("visual_call_server_err", R.string.visual_call_server_err));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                } else if (error.text.equals("IS_BUSYING") || error.text.equals("FROM_IS_BLOCKED") || error.text.equals("TO_IS_BLOCKED")) {
                    stopRtcAndService();
                    if (spConnectingId != 0) {
                        soundPool.stop(spConnectingId);
                        spConnectingId = 0;
                    }
                    mBlnReceiveFeedBack = true;
                    switch (error.text) {
                        case "IS_BUSYING":      //对方正忙
                            txtTip.setText(LocaleController.getString(R.string.visual_call_other_calling));
                            break;
                        case "FROM_IS_BLOCKED":  //屏蔽对方
                            txtTip.setText(LocaleController.getString(R.string.visual_call_block_tip));
                            break;
                        case "TO_IS_BLOCKED":     //被对方屏蔽
                            txtTip.setText(LocaleController.getString(R.string.visual_call_blocked_tip));
                            break;
                    }
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    txtTip.postDelayed(VisualCallActivity.this::finish, 2000);
                }
            }

            @Override
            public void onSuccess(TLObject object) {
                TLRPCCall.TL_UpdateMeetCallWaiting res = (TLRPCCall.TL_UpdateMeetCallWaiting) object;
                KLog.d("call id === " + res.id);
                mChannel = res.id;
                mRtcAuthInfo.data.appid = res.appid;
                mRtcAuthInfo.data.token = res.token;
                mRtcAuthInfo.data.userid = String.valueOf(AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id);
                String[] strArr = new String[res.gslb.size()];
                int i = 0;
                for (String strServer : res.gslb) {
                    strArr[i] = strServer;
                    i++;
                }
                mRtcAuthInfo.data.gslb = strArr;
                if (res.data != null) {
                    try {
                        JSONObject jsonObject = new JSONObject(res.data.data);
                        mRtcAuthInfo.data.timestamp = jsonObject.getLong("time_stamp");
                        mRtcAuthInfo.data.setNonce(jsonObject.getString("nonce"));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                sendKeepLivePacket(mChannel);
            }
        });
    }

    private void initRing() {
        soundPool = new SoundPool(1, AudioManager.STREAM_VOICE_CALL, 0);
        spConnectingId = soundPool.load(this, R.raw.voip_ringback, 1);
        soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> soundPool.play(spConnectingId, 1, 1, 0, -1, 1));
    }

    private static final String TAG = VisualCallActivity.class.getName();

    /**
     * 设置被呼叫方头像和姓名
     */
    private void setHeadImage() {
        if (miCallReceiverId == -1)
            return;
        TLRPC.User user = MessagesController.getInstance(UserConfig.selectedAccount).getUser(miCallReceiverId);
        String strName = "";
        if (user != null)
            strName = user.first_name;
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setInfo(user);
        if (callStyle == 2) {
            imgVideoUserHead.setRoundRadius(AndroidUtilities.dp(70));
            imgVideoUserHead.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
            txtVideoName.setText(strName);
        } else if (callStyle == 1) {
            imgUserHead.setRoundRadius(AndroidUtilities.dp(70));
            imgUserHead.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
            txtCallName.setText(strName);
        }

    }


    private void initView() {
//        TextView finish = findViewById(R.id.tv_finish);
//        TextView joinChannel = findViewById(R.id.tv_join_channel);
        //mLocalView = findViewById(R.id.sf_local_view);
//        View parentView = findViewById(R.id.chart_parent);
//        if (AliRtcConstants.BRAND_OPPO.equalsIgnoreCase(Build.BRAND) && AliRtcConstants.MODEL_OPPO_R17.equalsIgnoreCase(
//                Build.MODEL)) {
//            parentView.setPadding(0, DensityUtils.dip2px(this, 20), 0, 0);
//        }
//        finish.setOnClickListener(this);
//        joinChannel.setOnClickListener(this);
        // 承载远程User的Adapter
        mUserListAdapter = new ChartUserAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        chartUserListView.setLayoutManager(layoutManager);
        chartUserListView.addItemDecoration(new BaseRecyclerViewAdapter.DividerGridItemDecoration(
                getResources().getDrawable(R.drawable.chart_content_userlist_item_divider)));
        DefaultItemAnimator anim = new DefaultItemAnimator();
        anim.setSupportsChangeAnimations(false);
        chartUserListView.setItemAnimator(anim);
        chartUserListView.setAdapter(mUserListAdapter);
        mUserListAdapter.setOnSubConfigChangeListener(mOnSubConfigChangeListener);
        chartUserListView.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View view) {
                Log.i(TAG, "onChildViewAttachedToWindow : " + view);

            }

            @Override
            public void onChildViewDetachedFromWindow(View view) {
                Log.i(TAG, "onChildViewDetachedFromWindow : " + view);
            }
        });

        changeStatusView();

    }


    private void joinChannel() {
        if (mAliRtcEngine == null) {
            return;
        }
        DingRtcAuthInfo userInfo = new DingRtcAuthInfo();
        userInfo.appId = mRtcAuthInfo.data.appid;
        userInfo.userId = mRtcAuthInfo.data.userid;
        userInfo.gslbServer = Arrays.toString(mRtcAuthInfo.data.gslb);
        userInfo.token = mRtcAuthInfo.data.token;
        userInfo.channelId = mChannel;
        /*
         *设置自动发布和订阅，只能在joinChannel之前设置
         *参数1    true表示自动发布；false表示手动发布
         *参数2    true表示自动订阅；false表示手动订阅
         */
//        mAliRtcEngine.setAutoPublish(true, true);
        // 加入频道
        mAliRtcEngine.joinChannel(userInfo, mUsername);

        Log.d("--------", "=======");
    }


    private ChartUserAdapter.OnSubConfigChangeListener mOnSubConfigChangeListener = new ChartUserAdapter.OnSubConfigChangeListener() {
        @Override
        public void onFlipView(String uid, int flag, boolean flip) {
            DingRtcRemoteUserInfo userInfo = mAliRtcEngine.getUserInfo(uid);
            switch (flag) {
                case AliRtcConstants.CAMERA:
                    if (userInfo != null) {
                        DingRtcEngine.DingRtcVideoCanvas cameraCanvas = userInfo.getCameraCanvas();
                        if (cameraCanvas != null) {
                            cameraCanvas.mirrorMode = flip ? DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled : DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllDisable;
                            mAliRtcEngine.setRemoteViewConfig(cameraCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                        }
                    }
                    break;
                case AliRtcConstants.SCREEN:
                    if (userInfo != null) {
                        DingRtcEngine.DingRtcVideoCanvas screenCanvas = userInfo.getScreenCanvas();
                        if (screenCanvas != null) {
                            screenCanvas.mirrorMode = flip ? DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled : DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllDisable;
                            mAliRtcEngine.setRemoteViewConfig(screenCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen);
                        }
                    }
                    break;
            }
        }

        @Override
        public void onShowVideoInfo(String uid, int flag) {
            DingRtcEngine.DingRtcVideoTrack track = DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo;
            switch (flag) {
                case AliRtcConstants.CAMERA:
                    track = DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera;
                    break;
                case AliRtcConstants.SCREEN:
                    track = DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen;
                    break;
            }
        }
    };

    private void openJoinChannelBeforeNeedParams() {
        if (mAliRtcEngine != null) {
            //开启音频采集
            if (mIsAudioCapture) {
                mAliRtcEngine.startAudioCapture();
                //mAliRtcEngine.muteLocalMic(false);
            } else {
                mAliRtcEngine.stopAudioCapture();
                //mAliRtcEngine.muteLocalMic(true);
            }
            //开启音频播放
            if (mIsAudioPlay) {
                mAliRtcEngine.startAudioPlayer();
            } else {
                mAliRtcEngine.stopAudioPlayer();
            }
//            mAliRtcEngine.enableEarBack(false);
            if (!mAliRtcEngine.isSpeakerphoneEnabled() && callStyle == 2) {
                mAliRtcEngine.enableSpeakerphone(true);
            }
        }
    }

    /**
     * 权限判断
     */
    private boolean mGrantPermission;


    private void initRTCEngineAndStartPreview() {
        if (this.checkPermission(Manifest.permission.CAMERA) || checkPermission(
                Manifest.permission.RECORD_AUDIO)) {
            setUpSplash();
            mGrantPermission = false;
            return;
        }

        mGrantPermission = true;
        // 防止初始化过多
        if (mAliRtcEngine == null) {

            //实例化,必须在主线程进行。
            mAliRtcEngine = DingRtcEngine.create(mContext.getApplicationContext(),"");
            mAliRtcEngine.subscribeAllRemoteAudioStreams(true);
            mAliRtcEngine.subscribeAllRemoteVideoStreams(true);
            mAliRtcEngine.setRemoteDefaultVideoStreamType(DingRtcEngine.DingRtcVideoStreamType.DingRtcVideoStreamTypeFHD);
            //设置事件的回调监听
            mAliRtcEngine.setRtcEngineEventListener(mEventListener);
            if(callStyle == 2) {
                mAliRtcEngine.publishLocalVideoStream(true);
                // 初始化本地视图
                initLocalView();
                //开启预览
                startPreview();
            }
            mAliRtcEngine.publishLocalAudioStream(true);
        }
    }

    private void startPreview() {
        if (mAliRtcEngine == null) {
            return;
        }
        try {
            mAliRtcEngine.startPreview();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 本地流播放view
     */
    private SurfaceView mLocalView;
    private SurfaceView sfSmallView;

    /**
     * 设置本地的预览视图的view
     */
    private void initLocalView() {
        //mLocalView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        mLocalView.setZOrderOnTop(false);
//        mLocalView.setZOrderMediaOverlay(false);
//        aliVideoCanvasBig = new DingRtcEngine.DingRtcVideoCanvas();
//        aliVideoCanvasBig.view = mLocalView;
//        aliVideoCanvasBig.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
//
//        //sfSmallView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        sfSmallView.setZOrderOnTop(true);
//        sfSmallView.setZOrderMediaOverlay(true);
//        aliVideoCanvasSmall = new DingRtcEngine.DingRtcVideoCanvas();
//        aliVideoCanvasSmall.view = sfSmallView;
//        aliVideoCanvasSmall.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
//
//        if (mAliRtcEngine != null) {
//            mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
//        }
        aliVideoCanvasBig = new DingRtcEngine.DingRtcVideoCanvas();
        mLocalView = mAliRtcEngine.createRenderSurfaceView(this);
        if (mLocalView == null) {
            Toast.makeText(getApplicationContext(), "创建画布失败", Toast.LENGTH_SHORT).show();
        } else {
            mLocalView.setZOrderMediaOverlay(true);
            aliVideoCanvasBig.view = mLocalView;
        }
        aliVideoCanvasBig.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;

//        mAliRtcEngine.setRemoteViewConfig(aliVideoCanvasBig, largeViewUid, DingRtcVideoTrackCamera);
        llBigWindow.addView(mLocalView);

        //sfSmallView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        sfSmallView.setZOrderOnTop(true);
        aliVideoCanvasSmall = new DingRtcEngine.DingRtcVideoCanvas();
        sfSmallView = mAliRtcEngine.createRenderSurfaceView(this);
        if (sfSmallView == null) {
            Toast.makeText(getApplicationContext(), "创建画布失败", Toast.LENGTH_SHORT).show();
        } else {
            sfSmallView.setZOrderOnTop(true);
            aliVideoCanvasSmall.view = sfSmallView;
        }
        aliVideoCanvasSmall.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
        String largeViewUid = getIntent().getStringExtra("user_id");
        mAliRtcEngine.setRemoteViewConfig(aliVideoCanvasSmall, largeViewUid, DingRtcVideoTrackCamera);
        chart_video_container.addView(sfSmallView);


        if (mAliRtcEngine != null) {
            mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
        }
    }


    @OnClick({R.id.img_operate_b, R.id.img_operate_a, R.id.img_operate_c, R.id.ll_big_window, R.id.txt_pre_change_to_voice, R.id.img_visualcall, R.id.chart_video_container})
    public void onclick(View mView) {

        switch (mView.getId()) {
            case R.id.img_operate_b://挂断
                Log.d("------------", "--" + mGrantPermission);
                if (img_operate_b.isEnabled()) {
                    if (VisualCallType == 3) {   //通话中
                        AVideoCallInterface.DiscardAVideoCall(mChannel, (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
                        txtTip.setText(LocaleController.getString("visual_call_over", R.string.visual_call_over));
                    } else if (VisualCallType == 1) {  //呼叫中
                        mBlnReceiveFeedBack = true;
                        AVideoCallInterface.DiscardAVideoCall(mChannel, REQUEST_CANCEL, callStyle == 2);
                        if (spConnectingId != 0) {
                            soundPool.stop(spConnectingId);
                            spConnectingId = 0;
                        }
                        txtTip.setText(LocaleController.getString("visual_call_cancel", R.string.visual_call_cancel));
                    }
                    setTipPos();
                    mChannel = "666";
                    stopRtcAndService();
                    img_operate_b.setBackgroundResource(R.drawable.visualcall_cancel);
                    img_operate_b.setEnabled(false);
                    txtTip.setVisibility(View.VISIBLE);
                    txtTip.postDelayed(this::finish, 2000);
                }
                break;
            case R.id.img_operate_a://静音操作   视频通话中是切换到语音通话
                if (mAliRtcEngine != null) {
                    if (callStyle == 2) {
                        if (VisualCallType == 3) {//视频通话中是切换到语音通话
                            callStyle = 1;
                            AVideoCallInterface.ChangeToVoiceCall(mChannel, callStyle == 2);
                            if (mAliRtcEngine.isLocalVideoStreamPublished()) {//是否打开了视频流
                                KLog.d("--------关闭视频流");
                                mAliRtcEngine.publishLocalVideoStream(false);;

                            }
                            changeToVoice(true);
                        }
                    } else {
                        if (mbytLastClickIndex != 0 || (System.currentTimeMillis() - mlLastClickTime > 500)) {
                            mlLastClickTime = System.currentTimeMillis();
                            mIsAudioCapture = !mIsAudioCapture;
                            if (mIsAudioCapture) { //有声音
                                mAliRtcEngine.publishLocalAudioStream(true);
                                img_operate_a.setBackgroundResource(R.drawable.visualcall_no_voice);
                            } else {//静音
                                img_operate_a.setBackgroundResource(R.drawable.visualcall_no_voice_selected);
                                mAliRtcEngine.publishLocalAudioStream(false);
                            }
                        }
                    }
                }
                mbytLastClickIndex = 0;
                break;
            case R.id.img_operate_c://免提操作      切换摄像头方向
                KLog.d("-------VisualCallType-" + VisualCallType + "   callStyle" + callStyle);
                if (VisualCallType == 3 && mAliRtcEngine != null) {// 正在通话中
                    if (mbytLastClickIndex != 1 || (System.currentTimeMillis() - mlLastClickTime > 500)) {
                        mlLastClickTime = System.currentTimeMillis();
                        if (callStyle == 2) { //视频
                            //切换摄像头方向
                            //0为后置摄像头，1为前置摄像头
                            if (mAliRtcEngine.switchCamera() == 0) {
                                KLog.d("----------设置成功");
                                if (mAliRtcEngine.getCurrentCameraDirection() == DingRtcEngine.DingRtcCameraDirection.CAMERA_REAR) {
                                    img_operate_c.setBackgroundResource(R.drawable.visualcall_camera_changed);

                                } else if (mAliRtcEngine.getCurrentCameraDirection() == DingRtcEngine.DingRtcCameraDirection.CAMERA_FRONT) {
                                    img_operate_c.setBackgroundResource(R.drawable.visualcall_camera);
                                }
                            }

                        } else { //语音
                            if (mAliRtcEngine.isSpeakerphoneEnabled()) {//免提
                                img_operate_c.setBackgroundResource(R.drawable.visualcall_hands_free);
                                mAliRtcEngine.enableSpeakerphone(false);
                            } else {//听筒
                                img_operate_c.setBackgroundResource(R.drawable.visual_hands_free_selected);
                                mAliRtcEngine.enableSpeakerphone(true);
                            }
                        }
                    }
                }
                mbytLastClickIndex = 1;
                break;
            case R.id.img_visualcall://小窗
                if (imgVisualcall.isEnabled()) {
                    if (SettingsCompat.canDrawOverlays(this)) {
                        ApplicationLoader.mbytAVideoCallBusy = 4;
                        startVideoService();
                    } else {
                        if (MryDeviceHelper.isOppo())
                            showPermissionErrorAlert(LocaleController.getString("PermissionPopWindowOppo", R.string.PermissionPopWindowOppo));
                        else
                            showPermissionErrorAlert(LocaleController.getString("PermissionPopWindow", R.string.PermissionPopWindow));
                    }
                }
                break;
            case R.id.txt_pre_change_to_voice://视频切换到语音
                if (mAliRtcEngine != null) {
                    callStyle = 1;
                    AVideoCallInterface.ChangeToVoiceCall(mChannel, callStyle == 2);
                    if (mAliRtcEngine.isLocalVideoStreamPublished()) {//是否打开了视频流
                        mAliRtcEngine.publishLocalVideoStream(false);;

                    }
                    changeToVoice(true);
                    reInstallTimer();
                }
                break;
            case R.id.chart_video_container:
                if (!chart_video_container.isDrag()) {
                    changeLocalPreview(null);
                }
                break;
            case R.id.ll_big_window:  //视频模式下点击大窗口隐藏/显示功能按钮
                if (callStyle == 2 && VisualCallType == 3) {
                    if (imgVisualcall.getVisibility() == View.GONE) {
                        imgVisualcall.setVisibility(View.VISIBLE);
                        lin_operate_b.setVisibility(View.VISIBLE);
                        lin_operate_c.setVisibility(View.VISIBLE);
                        lin_operate_a.setVisibility(View.VISIBLE);
                        chrVisualcallTime.setVisibility(View.VISIBLE);
                    } else {
                        imgVisualcall.setVisibility(View.GONE);
                        lin_operate_b.setVisibility(View.GONE);
                        lin_operate_c.setVisibility(View.GONE);
                        lin_operate_a.setVisibility(View.GONE);
                        chrVisualcallTime.setVisibility(View.GONE);
                    }
                }
                break;
        }
    }

    private boolean checkPermission(String permission) {
        try {
            int i = ActivityCompat.checkSelfPermission(mContext, permission);
            if (i != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        } catch (RuntimeException e) {
            return true;
        }
        return false;
    }

    @Override
    protected void onStop() {
        mbytIsForeground = (byte) (AndroidUtilities.isAppOnForeground(this) ? 1 : 0);
        super.onStop();
    }

    private void showPermissionErrorAlert(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
        builder.setMessage(message);
        builder.setNegativeButton(LocaleController.getString("PermissionOpenSettings", R.string.PermissionOpenSettings), (dialog, which) -> {
            try {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + ApplicationLoader.applicationContext.getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                FileLog.e(e);
            }
        });
        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);
        builder.show();
    }

    /**
     * 前台服务的Intent
     */
    private Intent mForeServiceIntent;
    Bundle mBundle = new Bundle();

    /**
     * 用户操作回调监听(回调接口都在子线程)
     */
    private DingRtcEngineEventListener mEventListener = new DingRtcEngineEventListener() {

        /**
         * 加入房间的回调
         * @param result 结果码
         */
        @Override
        public void onJoinChannelResult (int result, String channel, String userId, int elapsed){
            KLog.d("++++++++++成功加入房间");
            runOnUiThread(() -> {
                mAliRtcEngine.publishLocalAudioStream(true);
                if (result == 0) {
                    //开启前台服务
                    if (null == mForeServiceIntent) {
                        mForeServiceIntent = new Intent(mContext.getApplicationContext(),
                                ForegroundService.class);
                        mForeServiceIntent.putExtras(mBundle);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(mForeServiceIntent);
                    } else {
                        startService(mForeServiceIntent);
                    }
                }

            });
        }

        /**
         * 订阅成功的回调
         * @param s userid
         * @param i 结果码
         * @param aliRtcVideoTrack 视频的track
         * @param aliRtcAudioTrack 音频的track
         */
//        @Override
//        public void onSubscribeResult(String s, int i, DingRtcEngine.DingRtcVideoTrack aliRtcVideoTrack,
//                                      AliRtcEngine.AliRtcAudioTrack aliRtcAudioTrack) {
//            if (i == 0) {
//                updateRemoteDisplay(s, aliRtcVideoTrack);
//            }
//        }

        /**
         * 取消的回调
         * @param i 结果码
         * @param s userid
         */
//        @Override
//        public void onUnsubscribeResult(int i, String s) {
//            updateRemoteDisplay(s, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo);
//        }

        /**
         *
         * @param s                   对方id 1
         * @param upQuality           上行网络质量
         * @param downQuality         下行网络质量
         */
        @Override
        public void onNetworkQualityChanged(String s, DingRtcEngine.DingRtcNetworkQuality upQuality, DingRtcEngine.DingRtcNetworkQuality downQuality) {
            //KLog.d("-----------网络质量变化回调 = " + upQuality + "   1 = " + downQuality);
            runOnUiThread(() -> {
                if(upQuality.getValue() == Network_Disconnected.getValue() || downQuality.getValue() == Network_Disconnected.getValue()) {
                    mbytExit = 1;
                    if (VisualCallType == 3) {   //通话中
                        AVideoCallInterface.DiscardAVideoCall(mChannel, (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
                        txtTip.setText(LocaleController.getString("visual_call_stop", R.string.visual_call_stop));
                    } else if (VisualCallType == 1) {  //呼叫中
                        AVideoCallInterface.DiscardAVideoCall(mChannel, REQUEST_CANCEL, callStyle == 2);
                        if (spConnectingId != 0) {
                            soundPool.stop(spConnectingId);
                            spConnectingId = 0;
                        }
                        txtTip.setText(LocaleController.getString("visual_call_stop", R.string.visual_call_stop));
                    }
                    stopRtcAndService();
                    img_operate_b.setBackgroundResource(R.drawable.visualcall_cancel);
                    img_operate_b.setEnabled(false);
                    txtTip.setVisibility(View.VISIBLE);
                    txtTip.postDelayed(VisualCallActivity.this::finish, 2000);
                }
                if (mbytExit == 1)
                    return;
                if (callStyle == 2) {    //仅判断视频通话的网络状态
                    //显示对方网络质量
                    if (!s.equals(AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id)) {
                        if (upQuality.getValue() > Network_Bad.getValue()) {    //对方网络质量差提示 只判断对方上行网络状况
                            txtTip.setText(LocaleController.getString("visual_call_other_net_bad", R.string.visual_call_other_net_bad));
                            txtTip.setVisibility(View.VISIBLE);
                            mlTipShow = System.currentTimeMillis();
                        } else {
                            if (txtTip.getVisibility() == View.VISIBLE && System.currentTimeMillis() - mlTipShow > 2000) {    //对方网络质量较好则隐藏提示
                                txtTip.setVisibility(View.GONE);
                            }
                        }
                    } else {
                        //本地网络质量差提示     只判断本地下行网络状况
                        if (downQuality.getValue() > Network_Bad.getValue()) {
                            txtTip.setText(LocaleController.getString("visual_call_net_bad", R.string.visual_call_net_bad));
                            txtTip.setVisibility(View.VISIBLE);
                            mlTipShow = System.currentTimeMillis();
                        } else {
                            if (txtTip.getVisibility() == View.VISIBLE && System.currentTimeMillis() - mlTipShow > 2000)    //对方网络质量较好则隐藏提示
                                txtTip.setVisibility(View.GONE);
                        }
                    }
                }
            });
        }


        /**
         * 出现错误的回调
         * @param error 错误码
         */
        @Override
        public void onOccurError (int error, String message){
            //错误处理
            processOccurError(error);
        }


        /**
         * 连接丢失
         */
        @Override
        public void onConnectionLost() {
            runOnUiThread(() -> {
                txtTip.setText(LocaleController.getString("visual_call_network_disconnect", R.string.visual_call_network_disconnect));
                txtTip.setVisibility(View.VISIBLE);
            });
        }

        /**
         * 尝试恢复连接
         */
        @Override
        public void onTryToReconnect() {
            runOnUiThread(() -> {
                txtTip.setText(LocaleController.getString("visual_call_retry_connect", R.string.visual_call_retry_connect));
                txtTip.setVisibility(View.VISIBLE);
            });
        }

        /**
         * 连接已恢复
         */
        @Override
        public void onConnectionRecovery() {
            runOnUiThread(() -> txtTip.setVisibility(View.GONE));
        }

        //远端用户（通信模式）离开频道回调。
        @Override
        public void onRemoteUserOffLineNotify (String uid, DingRtcEngine.DingRtcUserOfflineReason reason){
            updateRemoteDisplay(uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo.getValue());
            removeRemoteUser(uid);
        }

        private void removeRemoteUser(String uid) {
            KLog.d("---------远端用户下线通知" + uid);
            runOnUiThread(() -> {
                mUserListAdapter.removeData(uid, true);
                if (!mChannel.equals("666")) {//如果是自己主动挂断，那么不处理SDK的停止发布回调
                    stopRtcAndService();
                    if (spConnectingId != 0) {
                        soundPool.stop(spConnectingId);
                        spConnectingId = 0;
                    }
                    if (VisualCallType == 3) {
                        txtTip.setText(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
                        txtTip.setVisibility(View.VISIBLE);
                        chrVisualcallTime.stop();
                        txtTip.postDelayed(VisualCallActivity.this::finish, 2000);
                    } else {
                        mBlnReceiveFeedBack = true;
                        txtTip.setText(LocaleController.getString("visual_call_other_side_refuse", R.string.visual_call_other_side_refuse));
                        txtTip.setVisibility(View.VISIBLE);
                        txtTip.postDelayed(VisualCallActivity.this::finish, 2000);
                    }
                }
            });
        }

        @Override
        public void onRemoteUserOnLineNotify (String uid, int elapsed){
            KLog.d("----------远端用户上线通知" + uid);
//            mAliRtcEngine.configRemoteAudio(s, true);
//            mAliRtcEngine.muteRemoteAudioPlaying(s, false);
            if (TextUtils.isEmpty(currentUid)) {
                currentUid = uid;
                runOnUiThread(() -> {
                    addRemoteUser(uid);
                    //openJoinChannelBeforeNeedParams();
                    //sendKeepLivePacket(mChannel);
                    VisualCallType = 3;
                    imgVisualcall.setVisibility(View.VISIBLE);
                    chrVisualcallTime.setVisibility(View.VISIBLE);
                    chrVisualcallTime.setBase(SystemClock.elapsedRealtime());
                    chrVisualcallTime.start();
                    rel_video_user.setVisibility(View.GONE);
                    txtVisualcallStatus.setVisibility(View.VISIBLE);
                    imgVisualcall.postDelayed(() -> {
                        txtVisualcallStatus.setVisibility(View.GONE);
                    }, 2000);
                    mlStart = System.currentTimeMillis();
                    if (ApplicationLoader.mbytAVideoCallBusy == 4 && myservice != null) {
                        myservice.setView(null, null, chrVisualcallTime.getBase(), mChannel);
                    }
                    changeStatusView();
                });
            }
        }

        private void addRemoteUser(String uid) {
            //判断用户是否在线
            if (null == mAliRtcEngine) {
                return;
            }
            DingRtcRemoteUserInfo remoteUserInfo = mAliRtcEngine.getUserInfo(uid);
            if (remoteUserInfo != null) {
                //多人视频
//                        mUserListAdapter.updateData(convertRemoteUserToUserData(remoteUserInfo), true);
                //单人视频
                ChartUserBean data = convertRemoteUserToUserData(remoteUserInfo);
                KLog.d("---------mScreenSurface-" + data.mCameraSurface + "   " + data.mScreenSurface);

                if (data.mCameraSurface != null) {

                    KLog.d("---------mScreenSurface");

                    //如果老的surfaceview还在之前的viewtree中，需要先移除
                    ViewParent parent = data.mCameraSurface.getParent();
                    if (parent != null) {
                        if (parent instanceof FrameLayout) {
                            ((FrameLayout) parent).removeAllViews();
                        }
                    }
//                            llBigWindow.removeAllViews();
//                            llBigWindow.addView(convertRemoteUserToUserData(remoteUserInfo).mCameraSurface,
//                                    new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
//
//                            createLocalVideoView(chart_video_container);
                    if (callStyle == 2)
                        changeLocalPreview(convertRemoteUserToUserData(remoteUserInfo).mCameraSurface);
                }
            }
        }

        private ChartUserBean convertRemoteUserToUserData(DingRtcRemoteUserInfo remoteUserInfo) {
            String uid = remoteUserInfo.getUserID();
            ChartUserBean ret = mUserListAdapter.createDataIfNull(uid);
            ret.mUserId = uid;
            ret.mUserName = remoteUserInfo.getDisplayName();
            ret.mIsCameraFlip = false;
            ret.mIsScreenFlip = false;
            return ret;
        }

        @Override
        public void onRemoteTrackAvailableNotify (String uid, DingRtcEngine.DingRtcAudioTrack audioTrack, DingRtcEngine.DingRtcVideoTrack videoTrack){
            KLog.d("---------视频流变化" + (videoTrack.getValue() == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo.getValue()? "   没有视频" : "   有视频"));//1是有视频，0是没有
            KLog.d("---------音频流变化" + (audioTrack.getValue() == DingRtcEngine.DingRtcAudioTrack.DingRtcAudioTrackNo.getValue()? "   没有音频" : "   有音频"));//1是有视频，0是没有
            updateRemoteDisplay(uid, videoTrack.getValue());
            if(callStyle == 2){
                //changeLocalPreview(null);
                chart_video_container.setVisibility(View.VISIBLE);
            }
        }
    };

    /**
     * 特殊错误码回调的处理方法
     *
     * @param error 错误码
     */
    private void processOccurError(int error) {
        switch (error) {
            case AliRtcConstants.SOPHON_SERVER_ERROR_POLLING:
            case AliRtcConstants.SOPHON_RESULT_SIGNAL_HEARTBEAT_TIMEOUT:
                noSessionExit(error);
                break;
            default:
                break;
        }
    }

    /**
     * 错误处理
     *
     * @param error 错误码
     */
    private void noSessionExit(int error) {
//        runOnUiThread(() -> new AlertDialog.Builder(VisualCallActivity.this)
//                .setTitle("ErrorCode : " + error)
//                .setMessage("网络超时，房间")
//                .setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialog, which) -> {
//                    dialog.dismiss();
//                    onBackPressed();
//                })
//                .create()
//                .show());
        runOnUiThread(() -> {
            if (mAliRtcEngine != null) {
                mAliRtcEngine.leaveChannel();
                mAliRtcEngine.destroy();
                mAliRtcEngine = null;
            }

            //实例化,必须在主线程进行。
            mAliRtcEngine = DingRtcEngine.create(getApplicationContext(),"");
            mAliRtcEngine.subscribeAllRemoteAudioStreams(true);
            mAliRtcEngine.subscribeAllRemoteVideoStreams(true);
            mAliRtcEngine.setRemoteDefaultVideoStreamType(DingRtcEngine.DingRtcVideoStreamType.DingRtcVideoStreamTypeFHD);
            //设置事件的回调监听
            mAliRtcEngine.setRtcEngineEventListener(mEventListener);
            if (mAliRtcEngine != null) {
                if (callStyle == 2) {
                    mAliRtcEngine.publishLocalVideoStream(true);
                    //开启预览
                    startPreview();
                }
                mAliRtcEngine.publishLocalAudioStream(true);
                openJoinChannelBeforeNeedParams();
                joinChannel();
            }
        });

    }

    @Override
    public void onBackPressed() {
        XDialog.Builder builder = new XDialog.Builder(this);
        builder.setTitle(LocaleController.getString("Tips", R.string.Tips));
        builder.setMessage(LocaleController.getString(R.string.visual_call_exit_ask));
        builder.setPositiveButton(LocaleController.getString("Set", R.string.Set), (dialogInterface, i) -> {
            if (VisualCallType == 3) {
                AVideoCallInterface.DiscardAVideoCall(mChannel, (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
            } else
                AVideoCallInterface.DiscardAVideoCall(mChannel, REQUEST_CANCEL, callStyle == 2);
            stopRtcAndService();
            super.onBackPressed();
        });
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        XDialog dialog = builder.create();
        dialog.show();
    }

    private void updateRemoteDisplay(String uid, int vt) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (null == mAliRtcEngine) {
                    return;
                }
                DingRtcRemoteUserInfo remoteUserInfo = mAliRtcEngine.getUserInfo(uid);
                // 如果没有，说明已经退出了或者不存在。则不需要添加，并且删除
                if (remoteUserInfo == null) {
                    // remote user exit room
                    Log.e("视频", "updateRemoteDisplay remoteUserInfo = null, uid = " + uid);
                    return;
                }

                //change
                DingRtcEngine.DingRtcVideoCanvas cameraCanvas = remoteUserInfo.getCameraCanvas();
                DingRtcEngine.DingRtcVideoCanvas screenCanvas = remoteUserInfo.getScreenCanvas();
                //视频情况
                if (vt == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo.getValue()) {
                    //没有视频流
                    cameraCanvas = null;
                    screenCanvas = null;
                    //没有视频流界面切换成语音通话
                    //todo 这个应该接口通知


                } else if (vt == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera.getValue()) {
                    //相机流
                    screenCanvas = null;
                    cameraCanvas = createCanvasIfNull(cameraCanvas);
                    //SDK内部提供进行播放的view
                    mAliRtcEngine.setRemoteViewConfig(cameraCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                } else if (vt == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen.getValue()) {
                    //屏幕流
                    cameraCanvas = null;
                    screenCanvas = createCanvasIfNull(screenCanvas);
                    //SDK内部提供进行播放的view
                    mAliRtcEngine.setRemoteViewConfig(screenCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen);
                } else if (vt == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackBoth.getValue()) {
                    //多流
                    cameraCanvas = createCanvasIfNull(cameraCanvas);
                    //SDK内部提供进行播放的view
                    mAliRtcEngine.setRemoteViewConfig(cameraCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                    screenCanvas = createCanvasIfNull(screenCanvas);
                    //SDK内部提供进行播放的view
                    mAliRtcEngine.setRemoteViewConfig(screenCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackScreen);
                } else {
                    return;
                }

                ChartUserBean chartUserBean = convertRemoteUserInfo(remoteUserInfo, cameraCanvas, screenCanvas);
//                mUserListAdapter.updateData(chartUserBean, true);
                if (chartUserBean.mCameraSurface != null) {
                    KLog.d("---------mScreenSurface");

                    //如果老的surfaceview还在之前的viewtree中，需要先移除
                    ViewParent parent = chartUserBean.mCameraSurface.getParent();
                    if (parent != null) {
                        if (parent instanceof FrameLayout) {
                            ((FrameLayout) parent).removeAllViews();
                        }
                    }

//                        llBigWindow.removeAllViews();
//                        llBigWindow.addView(chartUserBean.mCameraSurface,
//                                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
//
//                        createLocalVideoView(chart_video_container);
                    if (callStyle == 2)
                        changeLocalPreview(chartUserBean.mCameraSurface);
                }
            }
        });
    }

    private void createLocalVideoView(ViewGroup v) {
        v.removeAllViews();
        //if (surfaceView == null) {
        SurfaceView surfaceView1 = new SurfaceView(this);
        surfaceView1.setZOrderOnTop(true);
        surfaceView1.setZOrderMediaOverlay(true);
        //}
        DingRtcEngine.DingRtcVideoCanvas aliVideoCanvas = new DingRtcEngine.DingRtcVideoCanvas();
        v.addView(surfaceView1, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        aliVideoCanvas.view = surfaceView1;
        aliVideoCanvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;

        if (mAliRtcEngine != null) {
            mAliRtcEngine.stopPreview();
            mAliRtcEngine.setLocalViewConfig(aliVideoCanvas, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
            mAliRtcEngine.startPreview();
        }
        v.getChildAt(0).setVisibility(View.VISIBLE);
    }

    /**
     * 切换本地视频和远程视频的view
     *
     * @param view 远程视频的view
     */
    protected void changeLocalPreview(SurfaceView view) {
        if (view != null) {
            if (mbytLocalPos == 0)
                mbytLocalPos = 1;
            else
                mbytLocalPos = 0;
        }
        if (mbytLocalPos == 0) {  //当前本地视频在大窗口
            mLocalView.setVisibility(View.VISIBLE);
            llBigRemoteView.setVisibility(View.VISIBLE);
            sfSmallView.setVisibility(View.VISIBLE);
            llSmallRemoteView.setVisibility(View.GONE);
            View v = llSmallRemoteView.getChildAt(0);
            llSmallRemoteView.removeAllViews();
            llBigRemoteView.removeAllViews();
            if (view == null) {
                if (v != null) {
                    ((SurfaceView) v).setZOrderOnTop(false);
                    ((SurfaceView) v).setZOrderMediaOverlay(false);
                    llBigRemoteView.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
                }
            } else
                llBigRemoteView.addView(view, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
            if (mAliRtcEngine != null) {
                sfSmallView.setZOrderOnTop(true);
                sfSmallView.setZOrderMediaOverlay(true);
                mAliRtcEngine.setLocalViewConfig(aliVideoCanvasSmall, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                mAliRtcEngine.startPreview();
            }

            mbytLocalPos = 1;
        } else {            //当前本地视频在小窗口
            mLocalView.setVisibility(View.VISIBLE);
            llBigRemoteView.setVisibility(View.GONE);
            sfSmallView.setVisibility(View.VISIBLE);
            llSmallRemoteView.setVisibility(View.VISIBLE);
            llSmallRemoteView.removeAllViews();
            View v = llBigRemoteView.getChildAt(0);
            llBigRemoteView.removeAllViews();
            if (view == null) {
                if (v != null) {
                    ((SurfaceView) v).setZOrderOnTop(true);
                    llSmallRemoteView.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
                }
            } else {
                view.setZOrderOnTop(true);
                view.setZOrderMediaOverlay(true);
                llSmallRemoteView.addView(view, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
            }

            if (mAliRtcEngine != null) {
                mLocalView.setZOrderOnTop(true);
                mLocalView.setZOrderMediaOverlay(true);
                mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                mAliRtcEngine.startPreview();
            }
            mbytLocalPos = 0;
        }
    }

    /**
     * 承载远程User的Adapter
     */
    private ChartUserAdapter mUserListAdapter;

    private ChartUserBean convertRemoteUserInfo(DingRtcRemoteUserInfo remoteUserInfo,
                                                DingRtcEngine.DingRtcVideoCanvas cameraCanvas,
                                                DingRtcEngine.DingRtcVideoCanvas screenCanvas) {
        String uid = remoteUserInfo.getUserID();
        ChartUserBean ret = mUserListAdapter.createDataIfNull(uid);
        ret.mUserId = remoteUserInfo.getUserID();

        ret.mUserName = remoteUserInfo.getDisplayName();

        ret.mCameraSurface = cameraCanvas != null ? (SurfaceView) cameraCanvas.view : null;
        ret.mIsCameraFlip = cameraCanvas != null && cameraCanvas.mirrorMode == DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled;

        ret.mScreenSurface = screenCanvas != null ? (SurfaceView) screenCanvas.view : null;
        ret.mIsScreenFlip = screenCanvas != null && screenCanvas.mirrorMode == DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled;

        return ret;
    }


    private DingRtcEngine.DingRtcVideoCanvas createCanvasIfNull(DingRtcEngine.DingRtcVideoCanvas canvas) {
        if (canvas == null || canvas.view == null) {
            //创建canvas，Canvas为SurfaceView或者它的子类
            canvas = new DingRtcEngine.DingRtcVideoCanvas();
            SurfaceView surfaceView = mAliRtcEngine.createRenderSurfaceView(this);
//            surfaceView = mAliRtcEngine.createRenderSurfaceView(this);
            //surfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
            surfaceView.setZOrderOnTop(false);
            surfaceView.setZOrderMediaOverlay(false);
            canvas.view = surfaceView;
            //renderMode提供四种模式：Auto、Stretch、Fill、Crop，建议使用Auto模式。
            canvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
        }
        if (mblnOtherIsPc)
            canvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
        return canvas;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        if (mAliRtcEngine != null) {
//            mAliRtcEngine.destroy();
//        }
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallReady);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallAccept);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallBusy);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
        if (callNetWorkReceiver != null) {
            unregisterReceiver(callNetWorkReceiver);
        }
        if (soundPool != null)
            soundPool.release();
        if (dynamicPoint != null)
            dynamicPoint.release();

        timer.cancel();
        timer.purge();

        if (timerTask != null)
            timerTask.cancel();
    }


    /**
     * 请求权限
     */
    public void setUpSplash() {
        ThreadUtils.runOnUiThread(this::requestPermission, 1000);
    }


    private void requestPermission() {
        PermissionUtils.requestMultiPermissions(this,
                new String[]{
                        PermissionUtils.PERMISSION_CAMERA,
                        PermissionUtils.PERMISSION_WRITE_EXTERNAL_STORAGE,
                        PermissionUtils.PERMISSION_RECORD_AUDIO,
                        PermissionUtils.PERMISSION_READ_EXTERNAL_STORAGE}, mGrant);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PermissionUtils.CODE_MULTI_PERMISSION) {
            PermissionUtils.requestPermissionsResult(this, requestCode, permissions, grantResults, mGrant);
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PermissionUtils.REQUEST_CODE_SETTING) {
            new Handler().postDelayed(this::requestPermission, 500);
        }
    }


    private PermissionUtils.PermissionGrant mGrant = new PermissionUtils.PermissionGrant() {
        @Override
        public void onPermissionGranted(int requestCode) {
            initRTCEngineAndStartPreview();
            sendCallRequest();
            chart_video_container.postDelayed(() -> {
                if (!mBlnReceiveFeedBack && !mblnResetNoAnswer) {
                    processNoAnswer();
                }
            }, 35000);
            img_operate_a.postDelayed(() -> {
                if (!mBlnReceiveFeedBack && !mblnResetNoAnswer) {
                    processNoAnswerTip();
                }
            }, 15000);
        }

        @Override
        public void onPermissionCancel() {
            ToastUtils.show(LocaleController.getString("grant_permission", R.string.grant_permission));
            stopRtcAndService();
            finish();
        }
    };


    private FlowService myservice = null;
    public String currentUid;

    /**
     * 开始小窗
     */
    public void startVideoService() {
        try {
            moveTaskToBack(true);//最小化Activity
            Intent intent = new Intent(this, FlowService.class);//开启服务显示悬浮框
            misConnect = bindService(intent, mVideoServiceConnection, Context.BIND_AUTO_CREATE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        ;
    }

    ServiceConnection mVideoServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // 获取服务的操作对象
            FlowService.MyBinder binder = (FlowService.MyBinder) service;
            myservice = binder.getService();
//            TextView txt = new TextView(AliRtcChatActivity.this);
//            txt.setText("什么");
//            txt.setBackgroundColor(getResources().getColor(R.color.yellow_alpha_100));
//            binder.setView(AliRtcChatActivity.this.currentUid);
            View view = null, smallView = null;
            if (callStyle == 2) {
                if (mbytLocalPos == 0) {
                    view = mLocalView;
//                    smallView = llSmallRemoteView;
                } else {
//                    view = llBigRemoteView;
                    smallView = sfSmallView;
                }

                llBigWindow.removeView(view);
                chart_video_container.removeView(smallView);
                chart_video_container.setVisibility(View.GONE);
            }
            myservice.setCallStyle(callStyle);
            myservice.setBlnCaller(true);

            if (VisualCallType == 3)
                myservice.setView(view, smallView, chrVisualcallTime.getBase(), mChannel);
            else
                myservice.setView(view, smallView, -1000000, mChannel);

        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    @Override
    protected void onRestart() {
        super.onRestart();

    }

    @Override
    protected void onResume() {
        super.onResume();
        KLog.d("--------------resume------------");
        if (mblnUnProcessChooseVoiceTip) {
            txtTip.setText(LocaleController.getString(R.string.visual_call_receive_to_voice));
            setTipPos();
            txtTip.setVisibility(View.VISIBLE);
            txtTip.postDelayed(() -> txtTip.setVisibility(View.GONE), 2000);
            mblnUnProcessChooseVoiceTip = false;
        }
        if (myservice != null && mbytIsForeground == 1) {
            View videoView = myservice.getViewBig(false);
            View smallView = myservice.getViewSmall(false);
            //chart_video_container.removeAllViews();
//            chart_video_container.addView(videoView,
//                    new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            if (callStyle == 2 && videoView != null) {
                if (VisualCallType == 3)
                    changeLocalPreview(null);
                if (VisualCallType == 3)
                    changeLocalPreview(null);
                llBigWindow.addView(videoView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if (smallView != null)
                    chart_video_container.addView(smallView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                chart_video_container.setVisibility(View.VISIBLE);
            }
        }
        if (misConnect) {
            unbindService(mVideoServiceConnection);//不显示悬浮框
            misConnect = false;
        }
        mbytIsForeground = 1;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.receivedAVideoCallReady) {  //各端准备OK，下一步开始加入rtc通道
            TLRPCCall.TL_UpdateMeetCall meetCall = (TLRPCCall.TL_UpdateMeetCall) args[0];
            if (meetCall != null && meetCall.id.equals(mChannel)) {
//                if (spConnectingId != 0) {
//                    soundPool.stop(spConnectingId);
//                    spConnectingId = 0;
//                }
//                openJoinChannelBeforeNeedParams();
//                if (mGrantPermission) {
//                    joinChannel();
//                } else {
//                    setUpSplash();
//                }
                mblnOtherIsPc = meetCall.isPc;
            }
        } else if (id == NotificationCenter.reecivedAVideoDiscarded) {   //收到挂断消息
            TLRPCCall.TL_UpdateMeetCallDiscarded discarded = (TLRPCCall.TL_UpdateMeetCallDiscarded) args[0];
            if (discarded != null && discarded.id.equals(mChannel)) {
                //收到对方拒绝或者挂断消息
                imgVisualcall.setEnabled(false);
                stopRtcAndService();
                if (spConnectingId != 0) {
                    soundPool.stop(spConnectingId);
                    spConnectingId = 0;
                }
                if (VisualCallType == 3) {
                    txtTip.setText(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
                    txtTip.setVisibility(View.VISIBLE);
                    chrVisualcallTime.stop();
                    txtTip.postDelayed(this::finish, 2000);
                } else {
                    if (mBlnReceiveFeedBack)
                        txtTip.setText(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
                    else
                        txtTip.setText(LocaleController.getString("visual_call_other_side_refuse", R.string.visual_call_other_side_refuse));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    mBlnReceiveFeedBack = true;
                    txtTip.postDelayed(this::finish, 2000);
                }
            }
        } else if (id == NotificationCenter.receivedAVideoCallAccept) {
            //收到对方接受通话请求反馈
            TLRPCCall.TL_UpdateMeetCallAccepted callAccepted = (TLRPCCall.TL_UpdateMeetCallAccepted) args[0];
            if (callAccepted != null && callAccepted.id.equals(mChannel)) {
                txtTip.setVisibility(View.GONE);
                mBlnReceiveFeedBack = true;
                if (callStyle == 2) {
                    dynamicPoint.animForWaitting(LocaleController.getString("visual_call_calling", R.string.visual_call_calling), txtVideoStatus);
                } else {
                    dynamicPoint.animForWaitting(LocaleController.getString("visual_call_calling", R.string.visual_call_calling), txtCallStatus);
                }
                if (spConnectingId != 0) {
                    soundPool.stop(spConnectingId);
                    spConnectingId = 0;
                }
                openJoinChannelBeforeNeedParams();
                if (mGrantPermission) {
                    joinChannel();
                } else {
                    setUpSplash();
                }
                TLRPCCall.TL_UpdateMeetCallAccepted uca = (TLRPCCall.TL_UpdateMeetCallAccepted) args[0];
                AVideoCallInterface.ConfirmCall(uca.id, 0, new AVideoCallInterface.AVideoRequestCallBack() {
                    @Override
                    public void onError(TLRPC.TL_error error) {

                    }

                    @Override
                    public void onSuccess(TLObject object) {
                        if (object instanceof TLRPCCall.TL_UpdateMeetCall) {
                            AndroidUtilities.runOnUIThread(() -> NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.receivedAVideoCallReady, object));
                        }
                    }
                });
                rel_video_user.postDelayed(() -> {
                    if (VisualCallType != 3) {
                        txtTip.setVisibility(View.VISIBLE);
                        txtTip.setText(LocaleController.getString("visual_call_retry", R.string.visual_call_retry));
                        setTipPos();
                        stopRtcAndService();
                        txtTip.postDelayed(this::finish, 2000);
                    }
                }, 60000);
            }
        } else if (id == NotificationCenter.receivedAVideoCallBusy) {
            //对方正忙
            TLRPCCall.TL_UpdateMeetCallWaiting callWaiting = (TLRPCCall.TL_UpdateMeetCallWaiting) args[0];
            if (callWaiting != null && callWaiting.id.equals(mChannel)) {
                AVideoCallInterface.DiscardAVideoCall(mChannel, VISUAL_CALL_BUSY, callStyle == 2);
                stopRtcAndService();
                if (spConnectingId != 0) {
                    soundPool.stop(spConnectingId);
                    spConnectingId = 0;
                }
                mBlnReceiveFeedBack = true;
                txtTip.setText(LocaleController.getString("visual_call_other_busing", R.string.visual_call_other_busing));
                txtTip.setVisibility(View.VISIBLE);
                setTipPos();
                txtTip.postDelayed(this::finish, 2000);
            }
        } else if (id == NotificationCenter.receivedAVideoCallChangeVoice) {
            //收到切换至语音通知
            TLRPCCall.TL_UpdateMeetChangeCall changeCall = (TLRPCCall.TL_UpdateMeetChangeCall) args[0];
            if (changeCall != null && changeCall.id.equals(mChannel)) {
                callStyle = 1;
                changeToVoice(false);
                if (!mBlnReceiveFeedBack)
                    reInstallTimer();
            }
        }
    }

    private void regNotification() {
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallReady);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallAccept);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallBusy);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
    }

    private void setFullScreen() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setTheme(R.style.Theme_TMessages);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                setTaskDescription(new ActivityManager.TaskDescription(null, null, Theme.getColor(Theme.key_actionBarDefault) | 0xff000000));
            } catch (Exception ignore) {

            }
            try {
                getWindow().setNavigationBarColor(0xff000000);
            } catch (Exception ignore) {

            }
        }
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);

        /*设置状态栏*/
        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }

        /*if (Theme.getCurrentTheme().name.toLowerCase().contains("dark")) {
            StatusBarUtils.setStatusBarDarkTheme(this, false);
        } else {
            StatusBarUtils.setStatusBarDarkTheme(this, true);
        }*/
    }

    private void stopRtcAndService() {
        if (ApplicationLoader.mbytAVideoCallBusy != 0) {
            ApplicationLoader.mbytAVideoCallBusy = 0;
            //销毁服务
            if (null != mForeServiceIntent && AppUtils.isServiceRunning(this.getApplicationContext(),
                    ForegroundService.class.getName())) {
                stopService(mForeServiceIntent);
            }

            //离会
            if (mAliRtcEngine != null) {
                new Thread(() -> {
                    mAliRtcEngine.setRtcEngineEventListener(null);
                    if (callStyle == 2)
                        mAliRtcEngine.stopPreview();

                    mAliRtcEngine.leaveChannel();
                    mAliRtcEngine.destroy();
                    mAliRtcEngine = null;
                }).start();
            }

            ConnectionsManager.getInstance(UserConfig.selectedAccount).setAppPaused(true, false);
        }
    }

    private void setTipPos() {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) txtTip.getLayoutParams();
        if (rel_voice_user.getVisibility() == View.GONE) {
            txtTip.setGravity(Gravity.CENTER);
        } else {
            layoutParams.addRule(RelativeLayout.BELOW, R.id.rel_voice_user);
            layoutParams.topMargin = AndroidUtilities.dp(25);
        }
    }

    private void changeToVoice(boolean blnCaller) {
        if (mAliRtcEngine != null) {
            if (mAliRtcEngine.isSpeakerphoneEnabled())
                mAliRtcEngine.enableSpeakerphone(false);    //切换为语音后关闭扬声器
            mAliRtcEngine.stopPreview();    //关闭本地预览
        }
        changeStatusView();
        if (mbytIsForeground == 0) {                //页面在后台则设置未弹出提示标识
            mblnUnProcessChooseVoiceTip = true;
        } else {
            if (blnCaller)
                txtTip.setText(LocaleController.getString(R.string.visual_call_caller_to_voice));
            else
                txtTip.setText(LocaleController.getString(R.string.visual_call_receive_to_voice));
            setTipPos();
            txtTip.setVisibility(View.VISIBLE);
            txtTip.postDelayed(() -> txtTip.setVisibility(View.GONE), 2000);
        }
        setHeadImage();
        if (VisualCallType != 3) {
            if (!mBlnReceiveFeedBack)
                dynamicPoint.animForWaitting(LocaleController.getString(R.string.visual_call_waiting), txtCallStatus);
            else
                dynamicPoint.animForWaitting(LocaleController.getString(R.string.visual_call_calling), txtCallStatus);
        } else {
            llBigWindow.setVisibility(View.GONE);
            chart_video_container.setVisibility(View.GONE);
        }
    }

    private void reInstallTimer() {
        mblnResetNoAnswer = true;
        chart_video_container.postDelayed(() -> {
            if (!mBlnReceiveFeedBack) {
                processNoAnswer();
            }
        }, 35000);
        img_operate_a.postDelayed(() -> {
            if (!mBlnReceiveFeedBack) {
                processNoAnswerTip();
            }
        }, 15000);
    }
}
