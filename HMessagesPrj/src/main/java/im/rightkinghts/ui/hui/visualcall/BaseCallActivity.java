package im.rightkinghts.ui.hui.visualcall;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.ding.rtc.DingRtcAuthInfo;
import com.ding.rtc.DingRtcEngine;
import com.ding.rtc.DingRtcEngineEventListener;
import com.ding.rtc.DingRtcRemoteUserInfo;
import com.socks.library.KLog;

import java.util.Arrays;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.DragFrameLayout;


public abstract class BaseCallActivity extends Activity {
    /**
     * SDK提供的对音视频通话处理的引擎类
     */
    protected DingRtcEngine mAliRtcEngine;

    /**
     * 权限判断
     */
    protected boolean mGrantPermission;

    protected DingRtcEngineEventListener mEventListener;

    private String mUsername;
    protected boolean mIsAudioCapture = true;//是否音频采集
    protected boolean mIsAudioPlay = true;//是否音频播放
    protected RTCAuthInfo mRtcAuthInfo = new RTCAuthInfo();
    protected String mChannel = "0001";
    protected int VisualCallType = 1;
    protected FlowService myservice = null;
    protected DragFrameLayout mSmallWindow;
    protected LinearLayout mBigWindow;
    protected ChartUserAdapter mUserListAdapter = new ChartUserAdapter();
    protected Chronometer mChronometer;
    protected String currentUid;
    protected SurfaceView surfaceView = null;
    /**
     * 类型  1是语音   2是视频
     */
    protected int callStyle = 2;

    protected byte mbytLocalPos = 1;  //本地预览在 0大窗口  1小窗口
    protected DingRtcEngine.DingRtcVideoCanvas aliVideoCanvasBig;
    protected DingRtcEngine.DingRtcVideoCanvas aliVideoCanvasSmall;
    protected boolean misConnect = false;
    protected boolean mblnOtherIsPc = false;

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        //ButterKnife.bind(this);
        mRtcAuthInfo.data = new RTCAuthInfo.RTCAuthInfo_Data();
        mUsername = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id + "";
    }

    /**
     * 请求权限
     */
    public void setUpSplash() {
        ThreadUtils.runOnUiThread(() -> requestPermission(), 1000);
    }

    protected void requestPermission() {
        PermissionUtils.requestMultiPermissions(this,
                new String[]{
                        PermissionUtils.PERMISSION_CAMERA,
                        PermissionUtils.PERMISSION_WRITE_EXTERNAL_STORAGE,
                        PermissionUtils.PERMISSION_RECORD_AUDIO,
                        PermissionUtils.PERMISSION_READ_EXTERNAL_STORAGE}, mGrant);
    }


    protected PermissionUtils.PermissionGrant mGrant = new PermissionUtils.PermissionGrant() {
        @Override
        public void onPermissionGranted(int requestCode) {
            initRTCEngineAndStartPreview();
            mGrantPermission = true;
            ToastUtils.show(LocaleController.getString("visual_call_granted_tip", R.string.visual_call_granted_tip));
        }

        @Override
        public void onPermissionCancel() {
            AVideoCallInterface.DiscardAVideoCall(getIntent().getStringExtra("id"), 0, callStyle == 2);
            ToastUtils.show(LocaleController.getString("grant_permission", R.string.grant_permission));
            RingUtils.stopSoundPoolRing();
            cancelCallingState();
            finish();
        }
    };

    protected void showPermissionErrorAlert(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
        builder.setMessage(message);
        builder.setNegativeButton(LocaleController.getString("PermissionOpenSettings", R.string.PermissionOpenSettings), (dialog, which) -> {
            try {
                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + ApplicationLoader.applicationContext.getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                FileLog.e(e);
            }
        });
        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);
        builder.show();
    }

    protected void initRTCEngineAndStartPreview() {
        if (this.checkPermission(Manifest.permission.CAMERA) || checkPermission(
                Manifest.permission.RECORD_AUDIO)) {
            //Toast.makeText(this, "需要开启权限才可进行观看", Toast.LENGTH_SHORT).show();
            setUpSplash();
            mGrantPermission = false;
            return;
        }

        mGrantPermission = true;
        // 防止初始化过多
        if (mAliRtcEngine == null) {
            //实例化,必须在主线程进行。
            mAliRtcEngine = DingRtcEngine.create(getApplicationContext(),"");
            mAliRtcEngine.subscribeAllRemoteAudioStreams(true);
            mAliRtcEngine.subscribeAllRemoteVideoStreams(true);
            mAliRtcEngine.setRemoteDefaultVideoStreamType(DingRtcEngine.DingRtcVideoStreamType.DingRtcVideoStreamTypeFHD);
            //设置事件的回调监听
            mAliRtcEngine.setRtcEngineEventListener(mEventListener);

        }
        if(callStyle == 2) {
            mAliRtcEngine.publishLocalVideoStream(true);
            // 初始化本地视图
            initLocalView();
            //开启预览
            startPreview();
        }
        mAliRtcEngine.publishLocalAudioStream(true);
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

    protected boolean checkPermission(String permission) {
        try {
            int i = ActivityCompat.checkSelfPermission(this, permission);
            if (i != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        } catch (RuntimeException e) {
            return true;
        }
        return false;
    }

    protected void cancelCallingState(){
        if(ApplicationLoader.mbytAVideoCallBusy != 0) {
            ApplicationLoader.mbytAVideoCallBusy = 0;
            NotificationManager service = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (service != null) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                        service.deleteNotificationChannel("to-do-it");
                    else
                        service.cancel(0x110066);
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
            ReleaseRtcCall();
        }
    }

    protected void openJoinChannelBeforeNeedParams() {
        KLog.d("---------cuizi " + (mAliRtcEngine == null));
        //开启音频采集
        if(mAliRtcEngine != null) {
            mAliRtcEngine.publishLocalAudioStream(true);
            mAliRtcEngine.startAudioCapture();
            //mAliRtcEngine.muteLocalMic(false);
            //开启音频播放
            if (mIsAudioPlay) {
                mAliRtcEngine.startAudioPlayer();
            } else {
                mAliRtcEngine.stopAudioPlayer();
            }
//            mAliRtcEngine.enableEarBack(false);
            //mAliRtcEngine.publish();
            if(!mAliRtcEngine.isSpeakerphoneEnabled() && callStyle == 2){
                mAliRtcEngine.enableSpeakerphone(true);
            }
        }
    }

    protected void joinChannel() {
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

    /**
     * 特殊错误码回调的处理方法
     *
     * @param error 错误码
     */
    protected void processOccurError(int error) {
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
    protected void noSessionExit(int error) {
//        AndroidUtilities.runOnUIThread(() -> new AlertDialog.Builder(this)
//                .setTitle("ErrorCode : " + error)
//                .setMessage("网络超时，请退出房间")
//                .setPositiveButton("确定", (dialog, which) -> {
//                    dialog.dismiss();
//                    onBackPressed();
//                })
//                .create()
//                .show());
        runOnUiThread(() -> {
            if(mAliRtcEngine != null){
                mAliRtcEngine.leaveChannel();
                mAliRtcEngine.destroy();
                mAliRtcEngine = null;
            }

            //实例化,必须在主线程进行。
            mAliRtcEngine = DingRtcEngine.create(getApplicationContext(),"");
            mAliRtcEngine.subscribeAllRemoteAudioStreams(true);
            mAliRtcEngine.subscribeAllRemoteVideoStreams(true);
            mAliRtcEngine.setRemoteDefaultVideoStreamType(DingRtcEngine.DingRtcVideoStreamType.DingRtcVideoStreamTypeFHD);
            if(mAliRtcEngine != null) {
                //设置事件的回调监听
                mAliRtcEngine.setRtcEngineEventListener(mEventListener);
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

    public void startVideoService() {
        try {
            moveTaskToBack(true);//最小化Activity
            Intent intent = new Intent(this, FlowService.class);//开启服务显示悬浮框
            misConnect = bindService(intent, mVideoServiceConnection, Context.BIND_AUTO_CREATE);
        }catch (Exception e){
            e.printStackTrace();
        }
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
            if(mBigWindow != null) {
                changePopWindow();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    protected void updateRemoteDisplay(String uid, int vt) {
        runOnUiThread(() -> {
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
//            mAliRtcEngine.configRemoteAudio(uid, true);
//            mAliRtcEngine.muteRemoteAudioPlaying(uid, false);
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
                mAliRtcEngine.setRemoteViewConfig(screenCanvas, uid, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackBoth);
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

//                    if(mSmallWindow != null) {
//                        createLocalVideoView(mSmallWindow);
//                    }
//                    if(mBigWindow != null){
//                        mBigWindow.removeAllViews();
//                        mBigWindow.addView(chartUserBean.mCameraSurface,
//                                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
//                    }
                if(callStyle == 2)
                    changeLocalPreview(chartUserBean.mCameraSurface);
            }
        });
    }

    private void createLocalVideoView(ViewGroup v){
        v.removeAllViews();
        if(surfaceView == null)
            surfaceView = new SurfaceView(this);

        surfaceView.setZOrderOnTop(true);
        surfaceView.setZOrderMediaOverlay(true);
        DingRtcEngine.DingRtcVideoCanvas aliVideoCanvas = new DingRtcEngine.DingRtcVideoCanvas();
        v.addView(surfaceView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        aliVideoCanvas.view = surfaceView;
        aliVideoCanvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;

        if (mAliRtcEngine != null) {
            mAliRtcEngine.setLocalViewConfig(aliVideoCanvas, DingRtcEngine.DingRtcVideoTrack.DingRtcVideoTrackCamera);
            mAliRtcEngine.startPreview();
        }
        v.getChildAt(0).setVisibility(View.VISIBLE);
    }

    private ChartUserBean convertRemoteUserInfo(DingRtcRemoteUserInfo remoteUserInfo,
                                                DingRtcEngine.DingRtcVideoCanvas cameraCanvas,
                                                DingRtcEngine.DingRtcVideoCanvas screenCanvas) {
        String uid = remoteUserInfo.getUserID();
        ChartUserBean ret = mUserListAdapter.createDataIfNull(uid);
        ret.mUserId = remoteUserInfo.getUserID();

        ret.mUserName = remoteUserInfo.getDisplayName();

        ret.mCameraSurface = cameraCanvas != null ? (SurfaceView)cameraCanvas.view : null;
        ret.mIsCameraFlip = cameraCanvas != null && cameraCanvas.mirrorMode == DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled;

        ret.mScreenSurface = screenCanvas != null ? (SurfaceView)screenCanvas.view : null;
        ret.mIsScreenFlip = screenCanvas != null && screenCanvas.mirrorMode == DingRtcEngine.DingRtcRenderMirrorMode.DingRtcRenderMirrorModeAllEnabled;

        return ret;
    }

    private DingRtcEngine.DingRtcVideoCanvas createCanvasIfNull(DingRtcEngine.DingRtcVideoCanvas canvas) {
        if (canvas == null || canvas.view == null) {
            //创建canvas，Canvas为SurfaceView或者它的子类
            canvas = new DingRtcEngine.DingRtcVideoCanvas();
            SurfaceView surfaceView = mAliRtcEngine.createRenderSurfaceView(this);
            //surfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
            surfaceView.setZOrderOnTop(false);
            surfaceView.setZOrderMediaOverlay(false);
            canvas.view = surfaceView;
            //renderMode提供四种模式：Auto、Stretch、Fill、Crop，建议使用Auto模式。
            canvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
        }
        if(mblnOtherIsPc)
            canvas.renderMode = DingRtcEngine.DingRtcRenderMode.DingRtcRenderModeAuto;
        return canvas;
    }

    protected void addRemoteUser(String uid) {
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
            KLog.d("---------addRemoteUser-"+data.mCameraSurface+"   "+data.mScreenSurface);

            if (data.mCameraSurface != null) {

                KLog.d("---------addRemoteUser");

                //如果老的surfaceview还在之前的viewtree中，需要先移除
                ViewParent parent = data.mCameraSurface.getParent();
                if (parent != null) {
                    if (parent instanceof FrameLayout) {
                        ((FrameLayout) parent).removeAllViews();
                    }
                }
//                        if(mBigWindow != null) {
//                            mBigWindow.removeAllViews();
//                            mBigWindow.addView(convertRemoteUserToUserData(remoteUserInfo).mCameraSurface,
//                                    new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
//                        }
//                        if(mSmallWindow != null)
//                            createLocalVideoView(mSmallWindow);
                if(callStyle == 2)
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

    protected void setFullScreen(){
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

    protected void ReleaseRtcCall(){
        if(mAliRtcEngine == null)
            return;

        new Thread(() -> {
            //离会
            mAliRtcEngine.setRtcEngineEventListener(null);
            if(callStyle == 2)
                mAliRtcEngine.stopPreview();

            mAliRtcEngine.leaveChannel();
            mAliRtcEngine.destroy();
            mAliRtcEngine = null;
        }).start();

        ConnectionsManager.getInstance(UserConfig.selectedAccount).setAppPaused(true, false);
    }

    protected abstract void initLocalView();
    protected abstract void initView();
    protected abstract void changeStatusView();
    protected abstract void changeLocalPreview(SurfaceView view);
    protected abstract void changePopWindow();
}
