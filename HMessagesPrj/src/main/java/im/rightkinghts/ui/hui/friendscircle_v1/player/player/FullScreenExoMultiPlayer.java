package im.rightkinghts.ui.hui.friendscircle_v1.player.player;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.exoplayer2.C;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.SeekBar;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.VideoPlayerState;
import im.rightkinghts.ui.hui.friendscircle_v1.player.view.AbsMultiVideoPlayerView;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020-01-03 20:17
 * @description:
 */
public class FullScreenExoMultiPlayer extends Dialog {

    Context context;
    RelativeLayout root_view;
    FrameLayout flSeekbar, videoPlayerControlFrameLayout;
    private SeekBar videoPlayerSeekbar;
    private int mDuration;
    private TextView tv_total_time, tv_current_time, tv_title;
    private ImageView iv_play, iv_mute;
    private LinearLayout ll_title_bar, ll_state_bar;
    private boolean blnMute = false;

    public FullScreenExoMultiPlayer(Context context, AbsMultiVideoPlayerView player, float Ratio, boolean blnShowExtension, String strTitle, dismissListener Listener) {
        super(context, R.style.DialogTheme);

        this.mdismissListener = Listener;

        this.context = context;
        View view = getLayoutInflater().inflate(R.layout.full_screen_exoplayer, null);
        root_view = view.findViewById(R.id.root_view);
        flSeekbar = view.findViewById(R.id.fl_seekbar);
        tv_total_time = view.findViewById(R.id.tv_total_time);
        tv_current_time = view.findViewById(R.id.tv_current_time);
        iv_play = view.findViewById(R.id.iv_play);
        iv_mute = view.findViewById(R.id.iv_mute);
        ll_title_bar = view.findViewById(R.id.ll_title_bar);
        ll_state_bar = view.findViewById(R.id.ll_state_bar);
        tv_title = view.findViewById(R.id.tv_title);

        setContentView(view);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        Display display = ((Activity) context).getWindowManager().getDefaultDisplay();
        int width = display.getWidth();
        int height = display.getHeight();
        int mVideoHeight = (int) (width / Ratio);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mVideoHeight == 0 ? ViewGroup.LayoutParams.WRAP_CONTENT : mVideoHeight, Gravity.CENTER);//
        root_view.addView(player,lp);

        if(blnShowExtension) {
            ll_state_bar.setVisibility(View.VISIBLE);
            ll_title_bar.setVisibility(View.VISIBLE);
            mDuration = VideoPlayerManager.getInstance().getDuration();
            tv_title.setText(strTitle);
            createSeekBar(player);
            startVideoProgressUpdate();
            setCanceledOnTouchOutside(false);
            view.findViewById(R.id.ll_return).setOnClickListener(v -> {
                if (root_view.getChildAt(0) != null) {
                    mdismissListener.doDismissCallback();
                }
                root_view.removeAllViews();
                dismiss();
            });
            iv_play.setOnClickListener(v -> {
                if(VideoPlayerManager.getInstance().getState() == VideoPlayerState.STATE_PLAYING) {
                    VideoPlayerManager.getInstance().pause();
                    iv_play.setImageResource(R.drawable.ic_play);
                }else if(VideoPlayerManager.getInstance().getState() == VideoPlayerState.STATE_PAUSE){
                    VideoPlayerManager.getInstance().play();
                    iv_play.setImageResource(R.drawable.ic_pause);
                }
            });
            iv_mute.setOnClickListener(v -> {
                if(blnMute){
                    VideoPlayerManager.getInstance().setVolume(4);
                    iv_mute.setImageResource(R.mipmap.ic_game_share_unmute);
                    blnMute = false;
                }else{
                    VideoPlayerManager.getInstance().setVolume(0);
                    iv_mute.setImageResource(R.mipmap.ic_game_share_mute);
                    blnMute = true;
                }
            });
            AndroidUtilities.runOnUIThread(() -> ((Activity)context).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT), 1000);
            /*view.findViewById(R.id.iv_fullscreen).setOnClickListener(v -> {
                if(((Activity) context).getRequestedOrientation()!= ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE){
                    ((Activity) context).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                }
            });*/
        }
        VideoPlayerManager.getInstance().play();
        root_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!blnShowExtension) {
                    if (root_view.getChildAt(0) != null) {
                        mdismissListener.doDismissCallback();
                    }
                    root_view.removeAllViews();
                    dismiss();
                }
            }
        });
    }
    public View getView() {
        View view = root_view.getChildAt(0);
        root_view.removeAllViews();
        dismiss();
        return view;
    }

    @SuppressLint("DefaultLocale")
    private void createSeekBar(AbsMultiVideoPlayerView player){
        videoPlayerSeekbar = new SeekBar(getContext());
        videoPlayerSeekbar.setLineHeight(AndroidUtilities.dp(4));
        videoPlayerSeekbar.setColors(Color.parseColor("#4D4D4D"), Color.parseColor("#4D4D4D"), Color.parseColor("#FE6022"), Color.parseColor("#FE6022"), Color.parseColor("#4D4D4D"));
        videoPlayerSeekbar.setDelegate(new SeekBar.SeekBarDelegate() {
            @Override
            public void onSeekBarDrag(float progress) {
                if (VideoPlayerManager.getInstance() != null) {
                    long duration = player.getmDuration();
                    VideoPlayerManager.getInstance().seekTo((int) (progress * duration));
                }
            }

            @Override
            public void onSeekBarContinuousDrag(float progress) {

            }
        });

        videoPlayerControlFrameLayout = new FrameLayout(getContext()) {
            @Override
            public boolean onTouchEvent(MotionEvent event) {
                int x = (int) event.getX();
                int y = (int) event.getY();
                if (videoPlayerSeekbar.onTouchNew(event.getAction(), event.getX(), event.getY())) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                    invalidate();
                    return true;
                }
                return true;
            }

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                long duration;
                if (VideoPlayerManager.getInstance() != null) {
                    duration = player.getmDuration();
                    if (duration == C.TIME_UNSET) {
                        duration = 0;
                    }
                } else {
                    duration = 0;
                }
                duration /= 1000;
                videoPlayerSeekbar.setSize(getMeasuredWidth(), getMeasuredHeight());
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                float progress = 0;
                videoPlayerSeekbar.setProgress(progress);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                canvas.save();
                canvas.translate(0, 0);
                videoPlayerSeekbar.draw(canvas);
                canvas.restore();
            }
        };
        flSeekbar.addView(videoPlayerControlFrameLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
        tv_total_time.setText(String.format("%02d:%02d", mDuration / 1000 / 60, mDuration / 1000 % 60));
    }

    /************************ 更新播放进度 ********************************/

    private static final int PROGRESS_UPDATE_INTERNAL = 300;
    private static final int PROGRESS_UPDATE_INITIAL_INTERVAL = 100;
    private final ScheduledExecutorService mExecutorService = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> mScheduleFuture;

    /**
     * 开始更新播放进度
     */
    private void startVideoProgressUpdate() {
        stopVideoProgressUpdate();
        if (!mExecutorService.isShutdown()) {
            mScheduleFuture = mExecutorService.scheduleAtFixedRate(
                    () -> AndroidUtilities.runOnUIThread(mUpdateProgressTask), PROGRESS_UPDATE_INITIAL_INTERVAL,
                    PROGRESS_UPDATE_INTERNAL, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 停止更新播放进度
     */
    private void stopVideoProgressUpdate() {
        if (mScheduleFuture != null) {
            mScheduleFuture.cancel(false);
        }
    }

    private final Runnable mUpdateProgressTask = () -> {
        int position = VideoPlayerManager.getInstance().getCurrentPosition();
        updateProgress(position);
    };

    @SuppressLint("DefaultLocale")
    private void updateProgress(int position) {
        float progress = position / (float)mDuration; //position * 100 / (mDuration == 0 ? 1 : mDuration);
        //mVideoPlayTimeView.setText(Utils.formatVideoTimeLength(position));
        videoPlayerSeekbar.setProgress(progress);
        tv_current_time.setText(String.format("%02d:%02d", position / 1000 / 60, position / 1000 % 60));
        videoPlayerControlFrameLayout.invalidate();
        updatePlayState();
    }

    private void updatePlayState(){
        if(VideoPlayerManager.getInstance().getState() == VideoPlayerState.STATE_PLAYING) {
            if(!String.valueOf(iv_play.getTag()).equals("ic_play")) {
                iv_play.setImageResource(R.drawable.ic_pause);
                iv_play.setTag("ic_play");
            }
        }else if(VideoPlayerManager.getInstance().getState() == VideoPlayerState.STATE_PAUSE){
            if(!String.valueOf(iv_play.getTag()).equals("ic_pause")) {
                iv_play.setImageResource(R.drawable.ic_play);
                iv_play.setTag("ic_pause");
            }
        }
    }

    public void dismiss() {
        if (root_view.getChildAt(0) != null) {
            mdismissListener.doDismissCallback();
        }
        root_view.removeAllViews();
        super.dismiss();


    }

    dismissListener mdismissListener;

    public interface dismissListener {
        void doDismissCallback();
    }

}
