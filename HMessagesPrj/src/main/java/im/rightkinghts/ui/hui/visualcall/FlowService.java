package im.rightkinghts.ui.hui.visualcall;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.socks.library.KLog;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPCCall;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.helper.MryDisplayHelper;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020-02-27 15:01
 * @description:
 */
public class FlowService extends Service implements NotificationCenter.NotificationCenterDelegate{
    private WindowManager mWindowManager;
    private WindowManager.LayoutParams wmParams;
    private LayoutInflater inflater;

    //constant
    private boolean clickflag;

    //view
    private View mFloatingLayout;    //浮动布局
    private RelativeLayout smallSizePreviewLayout, smallWindow; //容器父布局

    private LinearLayout lin_voice;//语音通话的时间显示
    private Chronometer mTimer;

    /**
     * 类型  1是语音   2是视频
     */
    private int callStyle = 1;
    private String mStrId;
    private byte mbytExit = 0;
    private boolean blnCaller = true; //是否主叫方
    private boolean mblnUnProcessChooseVoiceTip = false;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return new MyBinder();
    }



    public void setView(View mView, View smallView, long lTimebase, String strId) {
        mStrId = strId;
        mbytExit = 0;
        if (mView != null) {
            smallSizePreviewLayout.addView(mView, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        if(smallView != null) {
            smallWindow.addView(smallView, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        if(lTimebase == -1000000)
            mTimer.setText(LocaleController.getString("visual_call_small_waiting", R.string.visual_call_small_waiting));
        else {
            mTimer.setBase(lTimebase);
            mTimer.start();
        }
    }

    public View getViewBig(boolean blnVis) {
        View view = smallSizePreviewLayout.getChildAt(0);
        smallSizePreviewLayout.removeAllViews();
        if(!blnVis) {
            smallSizePreviewLayout.setVisibility(View.GONE);
        }
        return view;
    }

    public View getViewSmall(boolean blnVis) {
        View view = smallWindow.getChildAt(0);
        smallWindow.removeAllViews();
        if(!blnVis) {
            smallWindow.setVisibility(View.GONE);
        }
        return view;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if(id == NotificationCenter.hideAVideoFloatWindow){//隐藏窗口通知
            if((int)args[0] == 1)
                mFloatingLayout.setVisibility(View.GONE);
            else {
                mFloatingLayout.setVisibility(View.VISIBLE);
                if(mblnUnProcessChooseVoiceTip){
                    ToastUtils.show(LocaleController.getString("visual_call_receive_to_voice", R.string.visual_call_receive_to_voice));
                    mblnUnProcessChooseVoiceTip = false;
                }
            }
        }else if(id == NotificationCenter.reecivedAVideoDiscarded){//对方挂断通知
            TLRPCCall.TL_UpdateMeetCallDiscarded discarded = (TLRPCCall.TL_UpdateMeetCallDiscarded) args[0];
            if (discarded != null && discarded.id.equals(mStrId)) {
                mbytExit = 1;
                if(AndroidUtilities.isAppOnForeground(this)) {
                    //ToastUtils.show(LocaleController.getString("visual_call_other_side_discard", R.string.visual_call_other_side_discard));
                    mTimer.stop();
                    mTimer.setText(LocaleController.getString("VoipCallEnded", R.string.VoipCallEnded));
                }
            }
        }else if(id == NotificationCenter.receivedAVideoCallChangeVoice){//对方切换到语音通知
            TLRPCCall.TL_UpdateMeetChangeCall changeCall = (TLRPCCall.TL_UpdateMeetChangeCall) args[0];
            if (changeCall != null && changeCall.id.equals(mStrId)) {
                int iVis = mFloatingLayout.getVisibility();
                setCallStyle(1);
                getViewBig(false);
                getViewSmall(false);
                if(iVis == View.GONE) {
                    mblnUnProcessChooseVoiceTip = true;
                    mFloatingLayout.setVisibility(View.GONE);
                }else
                    ToastUtils.show(LocaleController.getString("visual_call_receive_to_voice", R.string.visual_call_receive_to_voice));
            }
        }
    }

    public class MyBinder extends Binder {
        public FlowService getService() {
            return FlowService.this;
        }
    }

    public void setCallStyle(int callStyle) {
        this.callStyle = callStyle;
        if(callStyle == 1){
            lin_voice.setVisibility(View.VISIBLE);
            smallSizePreviewLayout.setVisibility(View.GONE);
            smallWindow.setVisibility(View.GONE);
            lin_voice.setBackground(ShapeUtils.createStrokeAndFill(Color.rgb(225, 225, 225), 1,  AndroidUtilities.dp(5), Color.WHITE));
        }else{
            lin_voice.setVisibility(View.GONE);
            smallSizePreviewLayout.setVisibility(View.VISIBLE);
            smallWindow.setVisibility(View.VISIBLE);
        }
    }

    private class MyRunnable implements Runnable {
        @Override
        public void run() {
//            mTvTime5.setText(getTime());
            mHandler.postDelayed(this, 1000);
        }
    }

    Handler mHandler = new Handler();

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.hideAVideoFloatWindow);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
        initWindow();//设置悬浮窗基本参数（位置、宽高等）
        initFloating();//悬浮框点击事件的处理
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingLayout != null) {
            // 移除悬浮窗口
            mWindowManager.removeView(mFloatingLayout);
        }
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.hideAVideoFloatWindow);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.receivedAVideoCallChangeVoice);
        //清除视频画布
//        AVChatManager.getInstance().setupRemoteVideoRender(account, null, false, 0);

    }

    /**
     * 设置悬浮框基本参数（位置、宽高等）
     */
    private void initWindow() {
        mWindowManager = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        Log.e("-------", "kong" + (mWindowManager == null));
        wmParams = getParams();//设置好悬浮窗的参数
        // 悬浮窗默认显示以左上角为起始坐标
        wmParams.gravity = Gravity.LEFT | Gravity.TOP;
        //悬浮窗的开始位置，因为设置的是从左上角开始，所以屏幕左上角是x=0;y=0
        wmParams.x = 70;
        wmParams.y = 210;
        //得到容器，通过这个inflater来获得悬浮窗控件
        inflater = LayoutInflater.from(getApplicationContext());
        // 获取浮动窗口视图所在布局
        mFloatingLayout = inflater.inflate(R.layout.flow_visualcall, null);

        // 添加悬浮窗的视图

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            wmParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            wmParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
        }


        mWindowManager.addView(mFloatingLayout, wmParams);

        //Toast.makeText(this, "创建视图", Toast.LENGTH_LONG).show();
    }


    private WindowManager.LayoutParams getParams() {
        wmParams = new WindowManager.LayoutParams();
        //设置window type 下面变量2002是在屏幕区域显示，2003则可以显示在状态栏之上
        wmParams.type = WindowManager.LayoutParams.TYPE_TOAST;
        //设置可以显示在状态栏上
        wmParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR |
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;

        //设置悬浮窗口长宽数据
        wmParams.format = PixelFormat.TRANSLUCENT;
        wmParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        wmParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        return wmParams;
    }

    private void initFloating() {
        smallSizePreviewLayout = mFloatingLayout.findViewById(R.id.lin_video);
        smallWindow = mFloatingLayout.findViewById(R.id.rl_small_window);
        lin_voice = mFloatingLayout.findViewById(R.id.lin_voice);
        mTimer = mFloatingLayout.findViewById(R.id.chr_timer);
        mTimer.setTextColor(Color.parseColor("#3BBCFF"));
        ImageView ivCall = mFloatingLayout.findViewById(R.id.iv_call);
        Drawable drawable = getResources().getDrawable(R.drawable.visualcall_phone).mutate();
        drawable.setColorFilter(Color.parseColor("#3BBCFF"), PorterDuff.Mode.SRC_ATOP);
        ivCall.setImageDrawable(drawable);
        mTimer.setOnChronometerTickListener(chronometer -> {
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
        });

        //悬浮框点击事件
        mFloatingLayout.findViewById(R.id.fl_container).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mbytExit == 1)
                    return;
                KLog.d("-------点击");
                //在这里实现点击重新回到Activity
//                Intent intent = new Intent(this, AliRtcLoginActivity2.class);
                /*Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("m12345.cc://chat"));
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                startActivity(intent);*/
                String actName = "";
                if(blnCaller)
                    actName = VisualCallActivity.class.getName();
                else
                    actName = VisualCallReceiveActivity.class.getName();
                ComponentName componetName = new ComponentName(
                        getPackageName(),
                        actName);
                //（另外一个应用程序的包名，要启动的Activity ）

                Intent intent = new Intent();
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if(blnCaller) {
                    intent.setAction("m12345.cc.av.caller");
                    ApplicationLoader.mbytAVideoCallBusy = 2;
                }else {
                    intent.setAction("m12345.cc.av.receive");
                    ApplicationLoader.mbytAVideoCallBusy = 1;
                }
                intent.setComponent(componetName);
                startActivity(intent);
            }
        });

        //悬浮框触摸事件，设置悬浮框可拖动
        mFloatingLayout.findViewById(R.id.fl_container).setOnTouchListener(new FloatingListener());
    }

    //开始触控的坐标，移动时的坐标（相对于屏幕左上角的坐标）
    private int mTouchStartX, mTouchStartY, mTouchCurrentX, mTouchCurrentY;
    //开始时的坐标和结束时的坐标（相对于自身控件的坐标）
    private int mStartX, mStartY, mStopX, mStopY;
    //判断悬浮窗口是否移动，这里做个标记，防止移动后松手触发了点击事件
    private boolean isMove;

    private class FloatingListener implements View.OnTouchListener {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int action = event.getAction();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    isMove = false;
                    mTouchStartX = (int) event.getRawX();
                    mTouchStartY = (int) event.getRawY();
                    mStartX = (int) event.getX();
                    mStartY = (int) event.getY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    mTouchCurrentX = (int) event.getRawX();
                    mTouchCurrentY = (int) event.getRawY();
                    wmParams.x += mTouchCurrentX - mTouchStartX;
                    wmParams.y += mTouchCurrentY - mTouchStartY;
                    mWindowManager.updateViewLayout(mFloatingLayout, wmParams);

                    mTouchStartX = mTouchCurrentX;
                    mTouchStartY = mTouchCurrentY;
                    break;
                case MotionEvent.ACTION_UP:
                    mStopX = (int) event.getX();
                    mStopY = (int) event.getY();
                    if (Math.abs(mStartX - mStopX) >= 3 || Math.abs(mStartY - mStopY) >= 3) {
                        int iScreenW = MryDisplayHelper.getScreenWidth(FlowService.this);
                        if(wmParams.x > iScreenW / 2){
                            if(callStyle == 1){
                                wmParams.x = iScreenW - lin_voice.getWidth();
                            }else{
                                wmParams.x = iScreenW - smallSizePreviewLayout.getWidth();
                            }
                        }else{
                            wmParams.x = 0;
                        }
                        mWindowManager.updateViewLayout(mFloatingLayout, wmParams);
                        isMove = true;
                    }
                    break;
            }

            //如果是移动事件不触发OnClick事件，防止移动的时候一放手形成点击事件
            return isMove;
        }
    }

    public void setBlnCaller(boolean blnCaller) {
        this.blnCaller = blnCaller;
    }
}
