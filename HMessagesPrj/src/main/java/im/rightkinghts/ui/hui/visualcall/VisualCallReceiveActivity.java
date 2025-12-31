package im.rightkinghts.ui.hui.visualcall;

import static com.ding.rtc.DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera;
import static org.webrtc.alirtcInterface.ALI_RTC_INTERFACE.TransportStatus.Network_Bad;
import static org.webrtc.alirtcInterface.ALI_RTC_INTERFACE.TransportStatus.Network_Disconnected;

import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.BitmapDrawable;
import android.media.AudioManager;
import android.media.SoundPool;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Chronometer;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.ding.rtc.DingRtcEngine;
import com.ding.rtc.DingRtcEngineEventListener;
import com.socks.library.KLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import ezy.assist.compat.SettingsCompat;
import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCCall;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.hviews.DragFrameLayout;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.helper.MryDeviceHelper;


public class VisualCallReceiveActivity extends BaseCallActivity implements NotificationCenter.NotificationCenterDelegate {
    @BindView(R.id.img_operate_a)
    ImageView imgOperateA;
    @BindView(R.id.lin_operate_a)
    LinearLayout linOperateA;
    @BindView(R.id.lin_operate_b)
    LinearLayout linOperateB;
    @BindView(R.id.img_operate_c)
    ImageView imgOperateC;
    @BindView(R.id.lin_operate_c)
    LinearLayout linOperateC;
    @BindView(R.id.rel_video_user)
    RelativeLayout relVideoUser;
    //    @BindView(R.id.sf_local_view)
//    SurfaceView sfLocalView;
    @BindView(R.id.img_video_user_head)
    BackupImageView imgVideoUserHead;
    @BindView(R.id.txt_video_name)
    TextView txtVideoName;
    @BindView(R.id.txt_video_status)
    ColorTextView txtVideoStatus;
    @BindView(R.id.img_visualcall)
    ImageView imgVisualcall;
    @BindView(R.id.img_user_head)
    BackupImageView imgUserHead;
    @BindView(R.id.txt_call_name)
    TextView txtCallName;
    @BindView(R.id.txt_call_status)
    ColorTextView txtCallStatus;
    @BindView(R.id.rel_voice_user)
    RelativeLayout relVoiceUser;
    @BindView(R.id.chart_content_userlist)
    RecyclerView chartContentUserlist;
    @BindView(R.id.txt_pre_change_to_voice)
    ColorTextView txtPreChangeToVoice;
    @BindView(R.id.txt_visualcall_status)
    ColorTextView txtVisualcallStatus;
    @BindView(R.id.txt_operate_a)
    ColorTextView txtOperateA;
    @BindView(R.id.img_operate_b)
    ImageView imgOperateB;
    @BindView(R.id.txt_operate_b)
    ColorTextView txtOperateB;
    @BindView(R.id.txt_operate_c)
    ColorTextView txtOperateC;
    @BindView(R.id.rel_visual_call_a)
    LinearLayout relVisualCallA;
    @BindView(R.id.lin_pre_refuse)
    LinearLayout linPreRefuse;
    @BindView(R.id.img_pre_receive)
    ImageView imgPreReceive;
    @BindView(R.id.lin_pre_receive)
    LinearLayout linPreReceive;
    @BindView(R.id.rel_visual_call_b)
    RelativeLayout relVisualCallB;
    @BindView(R.id.root_view)
    RelativeLayout rootView;
    @BindView(R.id.chart_video_container)
    DragFrameLayout chartVideoContainer;

    TLRPC.User mUser;

    @BindView(R.id.ll_big_window)
    LinearLayout llBigWindow;
    @BindView(R.id.chr_visualcall_time)
    Chronometer chrVisualcallTime;
    @BindView(R.id.txt_tip)
    TextView txtTip;
    @BindView(R.id.iv_pre_refuse)
    ImageView ivPreRefuse;
    @BindView(R.id.txt_mask)
    TextView txtMask;
    @BindView(R.id.ll_big_remote_view)
    LinearLayout llBigRemoteView;
    //    @BindView(R.id.sf_small_view)
//    SurfaceView sfSmallView;
    @BindView(R.id.ll_small_remote_view)
    LinearLayout llSmallRemoteView;

    //private Timer mTimer = new Timer();  //计时器
    //private int mISecond = 0;
    private long mlStart = 0, mlTipShow, mlLastClickTime = 0;
    private DynamicPoint dynamicPoint;
    private byte mbytIsForeground = 1 /*前台*/, mbytExit = 0;
    private byte mbytNoOp = 0;  //接听方无任何操作，35秒后自动结束当前页面
    private Timer timer = new Timer();
    private TimerTask timerTask = null;
    private SoundPool soundPool;
    private int spConnectingId;
    private boolean mblnResetNoOp = false;
    private byte RESPONSE_REFUSE = -1, REQUEST_NO_ANSWER = -4, REQUEST_NETWORK_NO_ANSWER = -6;
    private CallNetWorkReceiver callNetWorkReceiver;
    private byte mbytLastClickIndex = -1;    //上次点击按钮的索引
    private boolean mblnUnProcessChooseVoiceTip = false;
    private byte mbytFPacketRecCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ApplicationLoader.mbytAVideoCallBusy = 1;
        setFullScreen();
        setContentView(R.layout.activity_visual_call_receive);
        if(getIntent().getIntExtra("from", 0) == 0) {
            RingUtils.playRingBySoundPool(this);
        }
        RingUtils.stopPlayVibrator();
        ButterKnife.bind(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        fillAliRtcUserInfo();
        regNotification();
        initEventListener();
        dynamicPoint = new DynamicPoint();
        chartVideoContainer.setY(AndroidUtilities.statusBarHeight);

        // 初始化引擎以及打开预览界面
        initRTCEngineAndStartPreview();
        sendKeepLivePacket(mChannel);
        txtTip.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Color.parseColor("#CB2D2D2D")));
        mUser = MessagesController.getInstance(UserConfig.selectedAccount).getUser(getIntent().getIntExtra("admin_id", 0));

        boolean blnVideo = getIntent().getBooleanExtra("video", false);
        callStyle = blnVideo ? 2 : 1;
        setAVideoUI();
        mSmallWindow = chartVideoContainer;
        mBigWindow = llBigWindow;
        mChronometer = chrVisualcallTime;
        chrVisualcallTime.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() {
            @Override
            public void onChronometerTick(Chronometer chronometer) {
                long time = SystemClock.elapsedRealtime() - chronometer.getBase();
                int h = (int) (time / 3600000);
                int m = (int) (time - h * 3600000) / 60000;
                int s = (int) (time - h * 3600000 - m * 60000) / 1000;
                if(h > 0)
                    m = h * 60 + m;

                String mm = m < 10 ? "0" + m : m + "";
                String ss = s < 10 ? "0" + s : s + "";

                String timeFormat = mm + ":" + ss;
                chronometer.setText(timeFormat);
            }
        });
        regNetWorkReceiver();
        chartVideoContainer.setVisibility(View.GONE);
        if(callStyle == 1){
            txtPreChangeToVoice.setVisibility(View.GONE);
        }

        linOperateA.postDelayed(() -> {
            if(mbytNoOp == 0 && !mblnResetNoOp)
                ProcessDiscardMessage(1, null);
        }, 35000);
        ConnectionsManager.getInstance(UserConfig.selectedAccount).setAppPaused(false, false);
    }

    protected void regNetWorkReceiver(){
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        callNetWorkReceiver = new CallNetWorkReceiver();
        registerReceiver(callNetWorkReceiver, filter);
        callNetWorkReceiver.setCallBack(new CallNetWorkReceiver.NetWorkStateCallBack() {
            @Override
            public void onNetWorkConnected() {
                sendKeepLivePacket(mChannel);
            }

            @Override
            public void onNetWorkDisconnected() {

            }
        });
    }

    /**
     * 设置高斯模糊
     */
    private void setBlurBitmap(){
        txtMask.setAlpha(0.8f);
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.visualcall_bg);
        Bitmap b1 = Utilities.blurWallpaper(bitmap);
        txtMask.setBackground(new BitmapDrawable(null, b1));
    }

    private void initRing() {
        soundPool = new SoundPool(1, AudioManager.STREAM_VOICE_CALL, 0);
        spConnectingId = soundPool.load(this, R.raw.visual_call_receive, 1);
        soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> soundPool.play(spConnectingId, 1, 1, 0, -1, 1));
    }

    public void stopRinging() {
//        if (spConnectingId != 0) {
//            soundPool.stop(spConnectingId);
//            spConnectingId = 0;
//        }
        RingUtils.stopSoundPoolRing();
    }

    private void setAVideoUI(){
        String strName = "";
        if (mUser != null)
            strName = mUser.first_name;
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setInfo(mUser);
        if (callStyle == 2) {   //视频通话
            imgPreReceive.setBackgroundResource(R.drawable.visualcall_video_receive);
            relVoiceUser.setVisibility(View.GONE);
            relVideoUser.setVisibility(View.VISIBLE);
            if (sfLocalView != null) {
                sfLocalView.setVisibility(View.VISIBLE);
            }
            txtVideoName.setText(strName);
            setBlurBitmap();
            txtMask.setVisibility(View.VISIBLE);
            imgVideoUserHead.setRoundRadius(AndroidUtilities.dp(70));
            imgVideoUserHead.setImage(ImageLocation.getForUser(mUser, false), "50_50", avatarDrawable, mUser);
            dynamicPoint.animForWaitting(LocaleController.getString("visual_call_invate", R.string.visual_call_invate), txtVideoStatus);
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                if (!AndroidUtilities.checkCamera(this)) {
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    txtTip.setText(LocaleController.getString("visual_call_change_to_voice", R.string.visual_call_change_to_voice));
                }
            }
        } else {          //音频通话
            imgPreReceive.setBackgroundResource(R.drawable.visualcall_receive_common);
            relVoiceUser.setVisibility(View.VISIBLE);
            relVideoUser.setVisibility(View.GONE);
            if (sfLocalView != null) {
                sfLocalView.setVisibility(View.GONE);
            }
            txtCallName.setText(strName);
            imgUserHead.setRoundRadius(AndroidUtilities.dp(70));
            imgUserHead.setImage(ImageLocation.getForUser(mUser, false), "50_50", avatarDrawable, mUser);
            if(VisualCallType != 3) {
                if(mbytNoOp == 0)
                    dynamicPoint.animForWaitting(LocaleController.getString("visual_call_invate_voice", R.string.visual_call_invate_voice), txtCallStatus);
                else {
                    dynamicPoint.animForWaitting(LocaleController.getString(R.string.visual_call_calling), txtCallStatus);
                    imgPreReceive.setBackgroundResource(R.drawable.visualcall_receive);
                }
            }
        }
    }

    /**
     * 发送心跳包
     * @param strId
     */
    private void sendKeepLivePacket(String strId){
        if(timerTask == null) {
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
            timer.schedule(timerTask, 1000, 14000);
        }
    }

    private void fillAliRtcUserInfo() {
        mRtcAuthInfo.data.appid = getIntent().getStringExtra("app_id");
        mRtcAuthInfo.data.token = getIntent().getStringExtra("token");
        mRtcAuthInfo.data.userid = String.valueOf(AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id);
        ArrayList<String> arrgslb = getIntent().getStringArrayListExtra("gslb");
        if(arrgslb != null) {
            String[] strArr = new String[arrgslb.size()];
            int i = 0;
            for (String strServer : arrgslb) {
                strArr[i] = strServer;
                i++;
            }
            mRtcAuthInfo.data.gslb = strArr;
        }
        String strJson = getIntent().getStringExtra("json");
        if (strJson != null) {
            try {
                JSONObject jsonObject = new JSONObject(strJson);
                mRtcAuthInfo.data.timestamp = jsonObject.getLong("time_stamp");
                mRtcAuthInfo.data.setNonce(jsonObject.getString("nonce"));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        mChannel = getIntent().getStringExtra("id");
    }

    @OnClick({R.id.img_operate_a, R.id.img_operate_b, R.id.img_operate_c, R.id.img_pre_receive, R.id.iv_pre_refuse, R.id.img_visualcall, R.id.chart_video_container
            , R.id.ll_big_window, R.id.txt_pre_change_to_voice})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.img_operate_a:
                if(imgOperateA.isEnabled() && mAliRtcEngine != null) {
                    if (callStyle == 2) {//视频通话的时候该按钮为切换到语音通话
                        callStyle = 1;
                        AVideoCallInterface.ChangeToVoiceCall(mChannel, callStyle == 2);
                        if (mAliRtcEngine.isLocalVideoStreamPublished()) {//是否打开了视频流
                            KLog.d("--------关闭视频流");
                            mAliRtcEngine.publishLocalVideoStream(false);
                        }
                        changeToVoice(true);
                    } else {
                        //语音通话该按钮为静音
                        if(mbytLastClickIndex != 0 || (System.currentTimeMillis() - mlLastClickTime > 500)) {
                            mlLastClickTime = System.currentTimeMillis();
                            mIsAudioCapture = !mIsAudioCapture;
                            if (mIsAudioCapture) { //有声音
                                mAliRtcEngine.publishLocalAudioStream(false);
                                imgOperateA.setBackgroundResource(R.drawable.visualcall_no_voice);
                            } else {//静音
                                imgOperateA.setBackgroundResource(R.drawable.visualcall_no_voice_selected);
                                mAliRtcEngine.publishLocalAudioStream(true);
                            }
                        }
                    }
                }
                mbytLastClickIndex = 0;
                break;
            case R.id.img_operate_b:    //通话进行中的挂断操作
                if(imgOperateB.isEnabled()) {
                    //ApplicationLoader.mbytAVideoCallBusy = 0;
                    mChannel = "666";
                    cancelCallingState();
                    chrVisualcallTime.stop();
                    imgOperateB.setBackgroundResource(R.drawable.visualcall_cancel);
                    imgOperateB.setEnabled(false);
                    imgOperateA.setEnabled(false);
                    AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
                    txtTip.setText(LocaleController.getString("visual_call_over", R.string.visual_call_over));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    txtTip.postDelayed(this::finish, 2000);
                }
                break;
            case R.id.img_operate_c:
                if(VisualCallType == 3 && mAliRtcEngine != null) {
                    if(mbytLastClickIndex != 1 || (System.currentTimeMillis() - mlLastClickTime > 500)) {
                        mlLastClickTime = System.currentTimeMillis();
                        if (callStyle == 2) { //视频
                            //切换摄像头方向
                            //0为后置摄像头，1为前置摄像头
                            if (mAliRtcEngine.switchCamera() == 0) {
                                KLog.d("----------设置成功");
                                if (mAliRtcEngine.getCurrentCameraDirection() == DingRtcEngine.DingRtcCameraDirection.CAMERA_REAR) {
                                    imgOperateC.setBackgroundResource(R.drawable.visualcall_camera_changed);
                                } else if (mAliRtcEngine.getCurrentCameraDirection() == DingRtcEngine.DingRtcCameraDirection.CAMERA_FRONT) {
                                    imgOperateC.setBackgroundResource(R.drawable.visualcall_camera);
                                }
                            }
                        } else { //语音
                            if (mAliRtcEngine.isSpeakerphoneEnabled()) {//免提
                                imgOperateC.setBackgroundResource(R.drawable.visualcall_hands_free);
                                mAliRtcEngine.enableSpeakerphone(false);
                            } else {//听筒
                                imgOperateC.setBackgroundResource(R.drawable.visual_hands_free_selected);
                                mAliRtcEngine.enableSpeakerphone(true);
                            }
                        }
                    }
                }
                mbytLastClickIndex = 1;
                break;
            case R.id.img_pre_receive:    //接听
                //initRTCEngineAndStartPreview();
                mbytNoOp = 1;
                if(imgPreReceive.isEnabled() && mGrantPermission) {
                    imgPreReceive.setEnabled(false);
                    stopRinging();
                    if (callStyle == 2) {
                        dynamicPoint.animForWaitting(LocaleController.getString("visual_call_calling", R.string.visual_call_calling), txtVideoStatus);
                        imgPreReceive.setBackgroundResource(R.drawable.visualcall_video_receive_common);
                    } else {
                        dynamicPoint.animForWaitting(LocaleController.getString("visual_call_calling", R.string.visual_call_calling), txtCallStatus);
                        imgPreReceive.setBackgroundResource(R.drawable.visualcall_receive);
                    }

                    openJoinChannelBeforeNeedParams();
                    if (mGrantPermission) {
                        new Thread(this::joinChannel).start();
                    } else {
                        setUpSplash();
                    }

                    AVideoCallInterface.AcceptAVideoCall(getIntent().getStringExtra("id"), new AVideoCallInterface.AVideoRequestCallBack() {
                        @Override
                        public void onError(TLRPC.TL_error error) {
                            if(error.text.equals("PEER_DISCARD")){
                                ProcessDiscardMessage(1, null);
                            }
                        }

                        @Override
                        public void onSuccess(TLObject object) {

                        }
                    });

                    relVideoUser.postDelayed(() -> {
                        if(VisualCallType != 3){
                            AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), REQUEST_NETWORK_NO_ANSWER, callStyle == 2);
                            txtTip.setVisibility(View.VISIBLE);
                            txtTip.setText(LocaleController.getString("visual_call_retry", R.string.visual_call_retry));
                            setTipPos();
                            cancelCallingState();
                            txtTip.postDelayed(this::finish, 2000);
                        }
                    }, 60000);
                }
                break;
            case R.id.iv_pre_refuse:       //拒绝接听
                mbytNoOp = 1;
                if(ivPreRefuse.isEnabled()) {
                    KLog.d("call id === " + getIntent().getStringExtra("id"));
                    mChannel = "666";
                    stopRinging();
                    //ApplicationLoader.mbytAVideoCallBusy = 0;
                    cancelCallingState();
                    ivPreRefuse.setBackgroundResource(R.drawable.visualcall_cancel);
                    ivPreRefuse.setEnabled(false);
                    txtPreChangeToVoice.setEnabled(false);
                    AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), RESPONSE_REFUSE, callStyle == 2);
                    txtTip.setText(LocaleController.getString("visual_call_refused_over", R.string.visual_call_refused_over));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    txtTip.postDelayed(this::finish, 2000);
                }
                break;
            case R.id.img_visualcall:
                if(imgVisualcall.isEnabled()) {
                    if (SettingsCompat.canDrawOverlays(this)) {
                        ApplicationLoader.mbytAVideoCallBusy = 3;
                        if(callStyle == 2)
                            chartVideoContainer.setVisibility(View.GONE);
                        startVideoService();
                    }else {
                        if(MryDeviceHelper.isOppo())
                            showPermissionErrorAlert(LocaleController.getString("PermissionPopWindowOppo", R.string.PermissionPopWindowOppo));
                        else
                            showPermissionErrorAlert(LocaleController.getString("PermissionPopWindow", R.string.PermissionPopWindow));
                    }
                }
                break;
            case R.id.chart_video_container:  //视频小窗口点击
                if (!chartVideoContainer.isDrag()) {
                    changeLocalPreview(null);
                }
                break;
            case R.id.ll_big_window:         //视频大窗口点击
                if(callStyle == 2 && VisualCallType == 3) {
                    if (imgVisualcall.getVisibility() == View.GONE) {
                        imgVisualcall.setVisibility(View.VISIBLE);
                        linOperateA.setVisibility(View.VISIBLE);
                        linOperateB.setVisibility(View.VISIBLE);
                        linOperateC.setVisibility(View.VISIBLE);
                        chrVisualcallTime.setVisibility(View.VISIBLE);
                    }else{
                        imgVisualcall.setVisibility(View.GONE);
                        linOperateA.setVisibility(View.GONE);
                        linOperateB.setVisibility(View.GONE);
                        linOperateC.setVisibility(View.GONE);
                        chrVisualcallTime.setVisibility(View.GONE);
                    }
                }
                break;
            case R.id.txt_pre_change_to_voice:    //视频来电切换到语音通话点击
                if(txtPreChangeToVoice.isEnabled() && mAliRtcEngine != null) {
                    callStyle = 1;
                    AVideoCallInterface.ChangeToVoiceCall(mChannel, callStyle == 2);
                    if (mAliRtcEngine.isLocalVideoStreamPublished()) {//是否打开了视频流
                        KLog.d("--------关闭视频流");
                        mAliRtcEngine.publishLocalVideoStream(false);
                    }
                    changeToVoice(true);
                    mblnResetNoOp = true;
                    linOperateA.postDelayed(() -> {
                        if(mbytNoOp == 0)
                            ProcessDiscardMessage(1, null);
                    }, 35000);
                }
                break;
        }
    }

    private void enterCallingMode() {
        relVisualCallB.setVisibility(View.GONE);
        relVisualCallA.setVisibility(View.VISIBLE);
        if (callStyle == 2) {
            txtPreChangeToVoice.setVisibility(View.GONE);
            linOperateA.setVisibility(View.VISIBLE);
            imgOperateA.setBackgroundResource(R.drawable.visualcall_to_voice);
            txtOperateA.setText(LocaleController.getString("Str_visualcall_to_voice", R.string.Str_visualcall_to_voice));
            imgOperateC.setBackgroundResource(R.drawable.visualcall_camera);
            txtOperateC.setText(LocaleController.getString("Str_visualcall_change_camera", R.string.Str_visualcall_change_camera));
        }else if(callStyle == 1){
            txtCallStatus.setVisibility(View.GONE);
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.receivedAVideoCallReady) {
            //音视频通话接收端收到服务器推送过来的通话请求消息
//            openJoinChannelBeforeNeedParams();
            TLRPCCall.TL_UpdateMeetCall meetCall = (TLRPCCall.TL_UpdateMeetCall) args[0];
            if (meetCall != null && meetCall.id.equals(mChannel)) {
//                long kfp = requested.key_fingerPrint;
//                if (mGrantPermission) {
//                    joinChannel();
//                } else {
//                    setUpSplash();
//                }
                mblnOtherIsPc = meetCall.isPc;
            }
        } else if (id == NotificationCenter.reecivedAVideoDiscarded) {
            TLRPCCall.TL_UpdateMeetCallDiscarded discarded = (TLRPCCall.TL_UpdateMeetCallDiscarded) args[0];
            if(discarded != null && discarded.id.equals(mChannel)) {
                imgVisualcall.setEnabled(false);
                if(discarded.duration != -1) {
                    if(discarded.duration != 0) //不为0该咋处理咋处理
                        ProcessDiscardMessage(0, null);
                    else     //A呼叫B和C，B和C登录同一账号，这时B点击接听，C收到的服务器推过来的消息值就是0，此时提醒用户已在其它设备接听
                        ProcessDiscardMessage(0, LocaleController.getString(R.string.visual_call_received_in_other));
                }else{//A呼叫B和C，B和C登录同一账号，这时B点击拒绝接听，C收到的服务器推过来的消息值就是-1
                    stopRinging();
                    cancelCallingState();
                    ivPreRefuse.setBackgroundResource(R.drawable.visualcall_cancel);
                    ivPreRefuse.setEnabled(false);
                    AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), RESPONSE_REFUSE, callStyle == 2);
                    txtTip.setText(LocaleController.getString("visual_call_refused_over", R.string.visual_call_refused_over));
                    txtTip.setVisibility(View.VISIBLE);
                    setTipPos();
                    txtTip.postDelayed(this::finish, 2000);
                }
            }
        } else if (id == NotificationCenter.receivedAVideoCallChangeVoice){
            callStyle = 1;
            changeToVoice(false);
            if(mbytNoOp == 0) {
                mblnResetNoOp = true;
                linOperateA.postDelayed(() -> {
                    if (mbytNoOp == 0)
                        ProcessDiscardMessage(1, null);
                }, 35000);
            }
        }
    }

    /**
     *
     * @param iFlag         标志位，用来判断是否需要回发挂断消息，仅为1的情况下回发
     * @param strTip        用户提示文本，仅在呼叫过程中使用，为空的时候取默认值，不为空就直接显示该字符串
     */
    protected void ProcessDiscardMessage(int iFlag, String strTip){
        if(iFlag == 1)
            AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), REQUEST_NO_ANSWER, callStyle == 2);
        stopRinging();
        if (VisualCallType == 3) {
            txtTip.setText(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
            txtTip.setVisibility(View.VISIBLE);
            chrVisualcallTime.stop();
            txtTip.postDelayed(this::finish, 2000);
        } else {
            txtTip.setText(strTip==null? LocaleController.getString(R.string.visual_call_other_side_cancel):strTip);
            txtTip.setVisibility(View.VISIBLE);
            setTipPos();
            txtTip.postDelayed(this::finish, 2000);
        }
        cancelCallingState();
    }

    protected void removeRemoteUser(String uid) {
        KLog.d("---------远端用户下线通知" + uid);
        runOnUiThread(() -> {
            mUserListAdapter.removeData(uid, true);
            if(!mChannel.equals("666")) {
                stopRinging();
                if (VisualCallType == 3) {
                    txtTip.setText(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
                    txtTip.setVisibility(View.VISIBLE);
                    chrVisualcallTime.stop();
                    txtTip.postDelayed(VisualCallReceiveActivity.this::finish, 2000);
                } else {
                    txtTip.setText(LocaleController.getString("visual_call_other_side_cancel", R.string.visual_call_other_side_cancel));
                    txtTip.setVisibility(View.VISIBLE);
                    txtTip.postDelayed(VisualCallReceiveActivity.this::finish, 2000);
                }
                cancelCallingState();
            }
        });
    }

    private void regNotification() {
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallReady);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
    }

    @Override
    protected void onDestroy() {
        mbytNoOp = 1;
        //ApplicationLoader.mbytAVideoCallBusy = 0;
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallReady);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
//        if (mAliRtcEngine != null) {
//            mAliRtcEngine.destroy();
//        }
        if (callNetWorkReceiver != null) {
            unregisterReceiver(callNetWorkReceiver);
        }
        dynamicPoint.release();

        timer.cancel();
        timer.purge();

        if(timerTask != null)
            timerTask.cancel();

        super.onDestroy();
    }
    private SurfaceView sfLocalView;
    private SurfaceView sfSmallView;
    protected void initLocalView() {
        //sfLocalView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        sfLocalView.setZOrderOnTop(false);
//        sfLocalView.setZOrderMediaOverlay(false);
//        aliVideoCanvasBig = new DingRtcEngine.DingRtcVideoCanvas();
//        aliVideoCanvasBig.view = sfLocalView;
//        aliVideoCanvasBig.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
//
//        //sfSmallView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        sfSmallView.setZOrderOnTop(true);
//        sfSmallView.setZOrderMediaOverlay(true);
//        aliVideoCanvasSmall = new DingRtcEngine.DingRtcVideoCanvas();
//        aliVideoCanvasSmall.view = sfSmallView;
//        aliVideoCanvasSmall.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
//
//
//        if (mAliRtcEngine != null) {
//            mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
//        }

//        DingRtcEngine.DingRtcVideoCanvas cameraCanvas = new DingRtcEngine.DingRtcVideoCanvas();
//        SurfaceView cameraView = mAliRtcEngine.createRenderSurfaceView(this);
//        if (cameraView == null) {
//            Toast.makeText(getApplicationContext(), "创建画布失败", Toast.LENGTH_SHORT).show();
//        } else {
//            cameraView.setZOrderMediaOverlay(true);
//            cameraCanvas.view = cameraView;
//        }
//        cameraCanvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;


        aliVideoCanvasBig = new DingRtcEngine.DingRtcVideoCanvas();
        sfLocalView = mAliRtcEngine.createRenderSurfaceView(this);
        if (sfLocalView == null) {
            Toast.makeText(getApplicationContext(), "创建画布失败", Toast.LENGTH_SHORT).show();
        } else {
            sfLocalView.setZOrderMediaOverlay(true);
            aliVideoCanvasBig.view = sfLocalView;
        }
        aliVideoCanvasBig.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;

        llBigWindow.addView((SurfaceView)sfLocalView);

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
        chartVideoContainer.addView(sfSmallView);
//        sfSmallView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
//        sfSmallView.setZOrderOnTop(true);
//        sfSmallView.setZOrderMediaOverlay(true);
//        aliVideoCanvasSmall = new DingRtcEngine.DingRtcVideoCanvas();
//        aliVideoCanvasSmall.view = sfSmallView;
//        aliVideoCanvasSmall.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;


        if (mAliRtcEngine != null) {
            mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
        }

    }

    @Override
    protected void initView() {

    }

    @Override
    protected void changeStatusView() {
        enterCallingMode();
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


    private void initEventListener() {
        /**
         * 本地用户操作回调监听(回调接口都在子线程)
         */
        mEventListener = new DingRtcEngineEventListener() {

//            @Override
//            public void onSubscribeResult(String s, int i, AliRtcEngine.AliRtcVideoTrack aliRtcVideoTrack, AliRtcEngine.AliRtcAudioTrack aliRtcAudioTrack) {
//                if (i == 0) {
//                    updateRemoteDisplay(s, aliRtcAudioTrack, aliRtcVideoTrack);
//                }
//            }

            /**
             * 加入房间的回调
             * @param result 结果码
             */
            @Override
            public void onJoinChannelResult (int result, String channel, String userId, int elapsed){
                KLog.d("++++++++++成功加入房间");
                runOnUiThread(() -> {
                    mAliRtcEngine.publishLocalAudioStream(true);
                });
            }

            /**
             *
             * @param s                    对方id
             * @param upQuality            上行网络质量
             * @param downQuality          下行网络质量
             */
            @Override
            public void onNetworkQualityChanged(String s, DingRtcEngine.DingRtcNetworkQuality upQuality, DingRtcEngine.DingRtcNetworkQuality downQuality) {
                //KLog.d("-----------网络质量变化回调 = " + upQuality + "   1 = " + downQuality + " s = " + s);
                runOnUiThread(() -> {
                    if(upQuality.getValue() == Network_Disconnected.getValue() || downQuality.getValue() == Network_Disconnected.getValue()) {
                        mbytExit = 1;
                        AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
                        stopRinging();
                        if (VisualCallType == 3) {
                            txtTip.setText(LocaleController.getString("visual_call_stop", R.string.visual_call_stop));
                            txtTip.setVisibility(View.VISIBLE);
                            chrVisualcallTime.stop();
                            txtTip.postDelayed(VisualCallReceiveActivity.this::finish, 2000);
                        } else {
                            txtTip.setText(LocaleController.getString("visual_call_stop", R.string.visual_call_stop));
                            txtTip.setVisibility(View.VISIBLE);
                            txtTip.postDelayed(VisualCallReceiveActivity.this::finish, 2000);
                        }
                        cancelCallingState();
                    }
                    if(mbytExit == 1)
                        return;

                    if(callStyle == 2) {   //仅判断视频通话的网络质量
                        //显示对方网络质量
                        if(s.equals(mUser.id)) {
                            if (upQuality.getValue() > Network_Bad.getValue()) {    //对方网络质量差提示
                                txtTip.setText(LocaleController.getString("visual_call_other_net_bad", R.string.visual_call_other_net_bad));
                                txtTip.setVisibility(View.VISIBLE);
                                mlTipShow = System.currentTimeMillis();
                            } else {
                                if (txtTip.getVisibility() == View.VISIBLE && System.currentTimeMillis() - mlTipShow > 2000) {    //对方网络质量较好则隐藏提示
                                    txtTip.setVisibility(View.GONE);
                                }
                            }
                        }else {
                            //本地网络质量差提示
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

            @Override
            public void onConnectionLost() {
                runOnUiThread(() -> {
                    txtTip.setText(LocaleController.getString("visual_call_network_disconnect", R.string.visual_call_network_disconnect));
                    txtTip.setVisibility(View.VISIBLE);
                });

            }

            @Override
            public void onTryToReconnect() {
                runOnUiThread(() -> {
                    txtTip.setText(LocaleController.getString("visual_call_retry_connect", R.string.visual_call_retry_connect));
                    txtTip.setVisibility(View.VISIBLE);
                });

            }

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

            @Override
            public void onRemoteUserOnLineNotify (String uid, int elapsed){
                KLog.d("----------远端用户上线通知" + uid);
                if (TextUtils.isEmpty(currentUid)) {
                    currentUid = uid;
                    runOnUiThread(() -> {
                        addRemoteUser(uid);
                        //sendKeepLivePacket(mChannel);
                        VisualCallType = 3;
                        imgVisualcall.setVisibility(View.VISIBLE);
                        //openJoinChannelBeforeNeedParams();
                        relVideoUser.setVisibility(View.GONE);
                        mlStart = System.currentTimeMillis();
                        chrVisualcallTime.setVisibility(View.VISIBLE);
                        chrVisualcallTime.setBase(SystemClock.elapsedRealtime());
                        chrVisualcallTime.start();
                        if (sfLocalView != null) {
                            sfLocalView.setAlpha(1);
                        }
                        txtVisualcallStatus.setText(LocaleController.getString("Str_visualcalling", R.string.Str_visualcalling));
                        txtVisualcallStatus.setVisibility(View.VISIBLE);
                        txtMask.setVisibility(View.GONE);
                        txtMask.postDelayed(() -> txtVisualcallStatus.setVisibility(View.GONE), 2000);
                        if(ApplicationLoader.mbytAVideoCallBusy == 3 && myservice != null){
                            myservice.setView(null, null, chrVisualcallTime.getBase(), mChannel);
                        }
                        changeStatusView();
                    });
                }
            }

            @Override
            public void onRemoteTrackAvailableNotify (String uid, DingRtcEngine.DingRtcAudioTrack audioTrack, DingRtcEngine.DingRtcVideoTrack videoTrack){
                KLog.d("---------视频流变化" + (videoTrack.getValue() == DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackNo.getValue()? "   没有视频" : "   有视频"));//1是有视频，0是没有
                KLog.d("---------音频流变化" + (audioTrack.getValue() == DingRtcEngine.DingRtcAudioTrack.DingRtcAudioTrackNo.getValue()? "   没有音频" : "   有音频"));//1是有视频，0是没有
                updateRemoteDisplay(uid, videoTrack.getValue());
//                if (videoTrack.getValue() == 0) {
////                    runOnUiThread(() -> {
////                        if (VisualCallType == 3) { //正在通话
////                            changeStatusView();
////                        } else {
////                            changeStatusView();
////                        }
////                    });
//
//                }else if(videoTrack.getValue() > DingRtcEngine.DingRtcAudioTrack.DingRtcAudioTrackNo.getValue()){
                runOnUiThread(() -> {
                    VisualCallType = 3;
                    if(callStyle == 2){
                        //changeLocalPreview(null);
                        chartVideoContainer.setVisibility(View.VISIBLE);
                    }
                });
//                }
            }
        };

        /**
         * SDK事件通知(回调接口都在子线程)
         */
//        mEngineNotify = new AliRtcEngineNotify() {
//            @Override
//            public void onFirstPacketReceived(String s, String s1, String s2, int i) {
////                ThreadUtils.runOnUiThread(new Runnable() {
////                    @Override
////                    public void run() {
////                        VisualCallType = 3;
////                        imgVisualcall.setVisibility(View.VISIBLE);
////                        //openJoinChannelBeforeNeedParams();
////                        relVideoUser.setVisibility(View.GONE);
////                        mlStart = System.currentTimeMillis();
////                        sfLocalView.setAlpha(1);
////                        txtMask.setVisibility(View.GONE);
////                        changeStatusView();
////                    }
////                });
//
//                runOnUiThread(() -> {
//                    if(callStyle == 2 && mbytFPacketRecCount <= 0){
//                        mbytFPacketRecCount++;
//                        changeLocalPreview(null);
//                        if(myservice != null && ApplicationLoader.mbytAVideoCallBusy == 3){
//                            llBigWindow.addView(myservice.getViewBig(true), new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
//                            llBigWindow.removeView(llBigRemoteView);
//                            chartVideoContainer.addView(myservice.getViewSmall(true), new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
//                            chartVideoContainer.removeView(sfSmallView);
//                            myservice.setView(llBigRemoteView, sfSmallView, chrVisualcallTime.getBase(), mChannel);
//                        }
//                    }
//                });
//            }
//        };
    }

    @Override
    public void onBackPressed() {
        XDialog.Builder builder = new XDialog.Builder(this);
        builder.setTitle(LocaleController.getString("Tips", R.string.Tips));
        builder.setMessage(LocaleController.getString(R.string.visual_call_exit_ask));
        builder.setPositiveButton(LocaleController.getString("Set", R.string.Set), (dialogInterface, i) -> {
            //发拒绝消息
            mbytNoOp = 1;
            if(VisualCallType == 3){
                AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), (int) (System.currentTimeMillis() - mlStart) / 1000, callStyle == 2);
            }else
                AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), RESPONSE_REFUSE, callStyle == 2);
            stopRinging();
            cancelCallingState();
            super.onBackPressed();
        });
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        XDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        KLog.d("--------------------?");
        if(mblnUnProcessChooseVoiceTip){           //如果有未弹出的切换音视频提示则弹出
            txtTip.setText(LocaleController.getString(R.string.visual_call_receive_to_voice));
            setTipPos();
            txtTip.setVisibility(View.VISIBLE);
            txtTip.postDelayed(() -> txtTip.setVisibility(View.GONE), 2000);
            mblnUnProcessChooseVoiceTip = false;
        }
        if(myservice != null && mbytIsForeground == 1) {
            View videoView = myservice.getViewBig(false);
            View smallView = myservice.getViewSmall(false);
//        chartVideoContainer.removeAllViews();
//        chartVideoContainer.addView(videoView,
//                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            if(callStyle == 2 && videoView != null) {
                if(VisualCallType == 3)
                    changeLocalPreview(null);
                if(VisualCallType == 3)
                    changeLocalPreview(null);
                llBigWindow.addView(videoView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if(smallView != null)
                    chartVideoContainer.addView(smallView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                chartVideoContainer.setVisibility(View.VISIBLE);
            }
        }
        if(misConnect) {
            unbindService(mVideoServiceConnection);//不显示悬浮框
            misConnect = false;
        }
        mbytIsForeground = 1;
    }

    @Override
    protected void onStop() {
        mbytIsForeground = (byte) (AndroidUtilities.isAppOnForeground(this)?1:0);
        super.onStop();
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void changeLocalPreview(SurfaceView view) {
        if(view != null){
            if(mbytLocalPos == 0)
                mbytLocalPos = 1;
            else
                mbytLocalPos = 0;
        }
        if (mbytLocalPos == 0) {  //当前本地视频在大窗口
            sfLocalView.setVisibility(View.VISIBLE);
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
            sfLocalView.setVisibility(View.VISIBLE);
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
                sfLocalView.setZOrderOnTop(true);
                sfLocalView.setZOrderMediaOverlay(true);
                mAliRtcEngine.setLocalViewConfig(aliVideoCanvasBig, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
                mAliRtcEngine.startPreview();
            }
            mbytLocalPos = 0;
        }
    }

    @Override
    protected void changePopWindow() {
        View view = null, smallView = null;
        if(callStyle == 2) {
            if (mbytLocalPos == 0) {
                view = sfLocalView;
                smallView = llSmallRemoteView;
            } else {
                view = llBigRemoteView;
                smallView = sfSmallView;
            }

            llBigWindow.removeView(view);
            chartVideoContainer.removeView(smallView);
        }
        myservice.setCallStyle(callStyle);
        myservice.setBlnCaller(false);

        if(VisualCallType == 3)
            myservice.setView(view, smallView, chrVisualcallTime.getBase(), mChannel);
        else
            myservice.setView(view, smallView, -1000000, mChannel);

    }

    private void setTipPos(){
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) txtTip.getLayoutParams();
        if(relVoiceUser.getVisibility() == View.GONE){
            txtTip.setGravity(Gravity.CENTER);
        }else{
            layoutParams.addRule(RelativeLayout.BELOW, R.id.rel_voice_user);
            layoutParams.topMargin = AndroidUtilities.dp(25);
        }
    }

    private void changeToVoice(boolean blnCaller){
        setAVideoUI();
        txtPreChangeToVoice.setVisibility(View.GONE);
        if(mbytIsForeground == 0)
            mblnUnProcessChooseVoiceTip = true;
        else {
            if (blnCaller)
                txtTip.setText(LocaleController.getString(R.string.visual_call_caller_to_voice));
            else
                txtTip.setText(LocaleController.getString(R.string.visual_call_receive_to_voice));
            setTipPos();
            txtTip.setVisibility(View.VISIBLE);
            txtTip.postDelayed(() -> txtTip.setVisibility(View.GONE), 2000);
        }
        if(mAliRtcEngine != null){
            if(mAliRtcEngine.isSpeakerphoneEnabled())
                mAliRtcEngine.enableSpeakerphone(false);    //切换为语音后关闭扬声器
            mAliRtcEngine.stopPreview();                       //关闭本地预览
        }

        if(VisualCallType == 3){       //正在视频中的切换
            changeStatusView();
            linOperateA.setVisibility(View.VISIBLE);
            linOperateB.setVisibility(View.VISIBLE);
            linOperateC.setVisibility(View.VISIBLE);
            chrVisualcallTime.setVisibility(View.VISIBLE);
            llBigWindow.setVisibility(View.GONE);           //隐藏视频大视图
            chartVideoContainer.setVisibility(View.GONE);         //隐藏视频小窗口
            txtOperateA.setText(LocaleController.getString(R.string.Str_visualcall_no_voice));
            txtOperateC.setText(LocaleController.getString(R.string.Str_visualcall_hands_free));

            if (mIsAudioCapture/*mIsAudioPlay*/) {//有声音
                imgOperateA.setBackgroundResource(R.drawable.visualcall_no_voice);
            } else {//静音
                imgOperateA.setBackgroundResource(R.drawable.visualcall_no_voice_selected);
            }
            if (mAliRtcEngine != null) {
                if (mAliRtcEngine.isSpeakerphoneEnabled()) {//免提
                    imgOperateC.setBackgroundResource(R.drawable.visual_hands_free_selected);
                } else {//听筒
                    imgOperateC.setBackgroundResource(R.drawable.visualcall_hands_free);
                }
            }
        }
    }
}
