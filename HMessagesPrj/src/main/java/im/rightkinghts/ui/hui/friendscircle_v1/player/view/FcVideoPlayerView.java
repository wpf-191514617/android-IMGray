package im.rightkinghts.ui.hui.friendscircle_v1.player.view;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Observable;
import java.util.Observer;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.BackPressedMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.DurationMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.Message;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.UIStateMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.FcFullScreenPlayerDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.GestureTouchState;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.ScreenViewState;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.VideoPlayerState;
import im.rightkinghts.ui.hui.friendscircle_v1.player.utils.Utils;


/**
 * Created by Kince
 * <p>
 * 播放器视图，只起到展示视频的作用，视频播放的真正控制交由
 * {@link VideoPlayerManager}实现
 * 提供了视频播放最基本的功能，可以继承进行拓展
 * 同{@link AbsVideoPlayerView},和im区分开
 */
public class FcVideoPlayerView extends RelativeLayout implements
        IVideoPlayerView,
        View.OnClickListener,
        View.OnTouchListener,
        SeekBar.OnSeekBarChangeListener,
        AudioManager.OnAudioFocusChangeListener,
        Observer {
    /**
     * 视频显示媒介容器(TextureView的父容器)
     */
    protected FrameLayout mVideoTextureViewContainer;
    /**
     * 视频预览图
     */
    protected ImageView mVideoThumbView;
    /**
     * 底部显示播放进度的进度条
     */
    protected ProgressBar mBottomProgressBar;
    /**
     * 视频加载进度
     */
    protected ProgressBar mVideoLoadingBar;
    /**
     * 视频播放按钮
     */
    public ImageView mVideoPlayView;
    /**
     * 视频加载失败的提示View
     */
    protected View mVideoErrorView;

    /**
     * 底部播放控制条
     */
    protected View mVideoControllerView;
    /**
     * 底部 视频当前播放时间
     */
    protected TextView mVideoPlayTimeView;
    /**
     * 底部 视频总时长
     */
    protected TextView mVideoTotalTimeView;
    /**
     * 底部 视频播放进度
     */
    protected SeekBar mVideoPlaySeekBar;
    /**
     * 底部 全屏播放按钮
     */
    protected ImageView mVideoFullScreenView;
    /**
     * 小窗口播放时的关闭按钮
     */
    protected ImageView mVideoSmallWindowBackView;
    /**
     * 视频顶部显示全屏播放返回按钮和视频标题的父容器
     */
    protected View mVideoHeaderViewContainer;
    /**
     * 全屏播放时的返回按钮
     */
    protected ImageView mVideoFullScreenBackView;
    /**
     * 视频标题
     */
    protected TextView mVideoTitleView;

    /**
     * 播放时底部控制条自动隐藏任务
     */
    protected DismissControllerViewTimerTask mDismissControllerViewTimerTask;
    /**
     * 播放时底部控制条自动隐藏触发器
     */
    protected Timer mDismissControllerViewTimer;
    /**
     * 播放时底部控制条自动隐藏间隔时间
     */
    protected int mAutoDismissTime = 2000;
    /**
     * 当前Observer（即：VideoPlayerView本身）对象的hashcode
     */
    public int mViewHash;
    /**
     * 视频标题
     */
    protected CharSequence mVideoTitle;
    /**
     * 视频地址
     */
    protected String mVideoUrl;
    /**
     * 视频时长，miliseconds
     */
    protected int mDuration = 0;
    /**
     * 当前播放状态
     */
    protected int mCurrentState = VideoPlayerState.STATE_NORMAL;

    /**
     * 获取当前的播放状态
     */
    public int getCurrentState() {
        return mCurrentState;
    }

    public int getCurrentScreenState() {
        return mCurrentScreenState;
    }

    /**
     * 当前屏幕播放状态
     */
    protected int mCurrentScreenState = ScreenViewState.SCREEN_STATE_NORMAL;
    /**
     * 屏幕宽度
     */
    protected int mScreenWidth;
    /**
     * 屏幕高度
     */
    protected int mScreenHeight;
    /**
     * 小窗口的宽度
     */
    protected int mSmallWindowWidth;
    /**
     * 小窗口的高度
     */
    protected int mSmallWindowHeight;
    /**
     * 正常状态下的标题是否显示
     */
    protected boolean mShowNormalStateTitleView = true;
    /**
     * 是否自动播放
     */
    protected boolean isAutoPlay = false;

    protected float Ratio = 0.0f;//视频比例

    protected VideoPlayerManager videoPlayerMgr;

    public void setVideoPlayerMgr(VideoPlayerManager videoPlayerMgr) {
        this.videoPlayerMgr = videoPlayerMgr;
    }

    public VideoPlayerManager getVideoPlayerMgr() {
        if (videoPlayerMgr == null || videoPlayerMgr.getPlayer() == null) {
            videoPlayerMgr = VideoPlayerManager.getInstance();
        }
        return videoPlayerMgr;
    }

    public void setRatio(float Ratio) {
        this.Ratio = Ratio;
    }

    public int getDuration() {
        return mDuration;
    }

    public FcVideoPlayerView(Context context) {
        super(context);
        initView(context);
    }

    public FcVideoPlayerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public FcVideoPlayerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public FcVideoPlayerView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context);
    }

    protected int getPlayerLayoutId() {
        return R.layout.vp_layout_videoplayer;
    }

    protected void initView(Context context) {
        mViewHash = this.toString().hashCode();
        mScreenWidth = Utils.getWindowWidth(context);
        mScreenHeight = Utils.getWindowHeight(context);
        mSmallWindowWidth = mScreenWidth / 2;
        mSmallWindowHeight = (int) (mSmallWindowWidth * 1.0f / 16 * 9 + 0.5f);

        inflate(context, getPlayerLayoutId(), this);
        //避免ListView中item点击无法响应的问题
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
//        setBackgroundColor(Color.BLACK);

        findAndBindView();
//        mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);

//        if (videoPlayerMgr == null) {
//            videoPlayerMgr = VideoPlayerManager.getInstance();
//        }
    }

    protected void findAndBindView() {
        mVideoTextureViewContainer = (FrameLayout) findViewById(R.id.vp_video_surface_container);
        mVideoThumbView = (ImageView) findViewById(R.id.vp_video_thumb);
        mVideoThumbView.setBackground(null);
        mBottomProgressBar = (ProgressBar) findViewById(R.id.vp_video_bottom_progress);
        mVideoLoadingBar = (ProgressBar) findViewById(R.id.vp_video_loading);
        mVideoPlayView = (ImageView) findViewById(R.id.vp_video_play);
        mVideoErrorView = findViewById(R.id.vp_video_play_error_view);
        mVideoControllerView = findViewById(R.id.vp_video_bottom_controller_view);
        mVideoPlayTimeView = (TextView) findViewById(R.id.vp_video_play_time);
        mVideoTotalTimeView = (TextView) findViewById(R.id.vp_video_total_time);
        mVideoPlaySeekBar = (SeekBar) findViewById(R.id.vp_video_seek_progress);
        mVideoFullScreenView = (ImageView) findViewById(R.id.vp_video_fullscreen);
        mVideoSmallWindowBackView = (ImageView) findViewById(R.id.vp_video_small_window_back);
        mVideoHeaderViewContainer = findViewById(R.id.vp_video_header_view);
        mVideoFullScreenBackView = (ImageView) findViewById(R.id.vp_video_fullScreen_back);
        mVideoTitleView = (TextView) findViewById(R.id.vp_video_title);
        mFullScreenViewStub = (ViewStub) findViewById(R.id.vp_fullscreen_view_stub);

        mVideoPlayView.setOnClickListener(this);
        mVideoThumbView.setOnClickListener(this);
        mVideoTextureViewContainer.setOnClickListener(this);
        mVideoTextureViewContainer.setOnTouchListener(this);
        mVideoErrorView.setOnClickListener(this);
        mVideoFullScreenView.setOnClickListener(this);
        mVideoPlaySeekBar.setOnTouchListener(this);
        mVideoErrorView.setOnClickListener(this);
        mVideoControllerView.setOnTouchListener(this);
        mVideoPlaySeekBar.setOnSeekBarChangeListener(this);
        mVideoSmallWindowBackView.setOnClickListener(this);
        mVideoFullScreenBackView.setOnClickListener(this);


        mVideoTextureViewContainer.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mCurrentScreenState != ScreenViewState.SCREEN_STATE_FULLSCREEN) {
                    toggleFullScreen();
                } else if (dialog != null) {
                    dialog.changeControllerState();
                }
            }
        });

        mVideoTextureViewContainer.setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (listener != null) {
                    listener.onLongClick();
                    return true;
                }

                return false;
            }
        });
    }

    public interface OnClickVideoContainerListener {
        void onLongClick();
    }

    private OnClickVideoContainerListener listener;

    public void setListener(OnClickVideoContainerListener listener) {
        this.listener = listener;
    }

    protected void resetViewState() {
        mCurrentState = VideoPlayerState.STATE_NORMAL;
        mCurrentScreenState = ScreenViewState.SCREEN_STATE_NORMAL;
        onPlayStateChanged(mCurrentState);
    }

    /**
     * 绑定数据
     *
     * @param videoUrl
     * @param title
     * @param showNormalStateTitleView
     * @param autoPlay
     */
    public void bind(String videoUrl, CharSequence title, boolean showNormalStateTitleView, boolean autoPlay) {
        mShowNormalStateTitleView = showNormalStateTitleView;
        isAutoPlay = autoPlay;
        mVideoTitle = title;
        mVideoUrl = videoUrl;
        if (!TextUtils.isEmpty(mVideoTitle)) {
            mVideoTitleView.setText(mVideoTitle);
        }
        resetViewState();
        if (autoPlay) {
            startPlayVideo();
        }
    }

    /**
     * 绑定数据
     *
     * @param videoUrl
     * @param title
     * @param autoPlay
     */
    public void bind(String videoUrl, CharSequence title, boolean autoPlay) {
        bind(videoUrl, title, mShowNormalStateTitleView, autoPlay);
    }

    /**
     * 绑定数据
     *
     * @param videoUrl
     */
    public void bind(String videoUrl, CharSequence title) {
        bind(videoUrl, title, mShowNormalStateTitleView, false);
    }

    /**
     * 绑定数据
     *
     * @param videoUrl
     */
    public void bind(String videoUrl) {
        bind(videoUrl, null);
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (R.id.vp_video_surface_container == id) {
            return;
        }
        if (!getVideoPlayerMgr().isViewPlaying(mViewHash)) {
            //存在正在播放的视频，先将上一个视频停止播放，再继续下一个视频的操作
            getVideoPlayerMgr().stop();
        }
        int state = getVideoPlayerMgr().getState();

        if (R.id.vp_video_play == id) {
            if (TextUtils.isEmpty(mVideoUrl)) {
                Toast.makeText(getContext(), R.string.vp_no_url, Toast.LENGTH_SHORT).show();
                return;
            }
            switch (state) {
                case VideoPlayerState.STATE_NORMAL:
                case VideoPlayerState.STATE_ERROR:
                    startPlayVideo();
                    break;
                case VideoPlayerState.STATE_PLAYING:
                    getVideoPlayerMgr().pause();
                    break;
                case VideoPlayerState.STATE_PAUSE:
                    getVideoPlayerMgr().play();
                    break;
                case VideoPlayerState.STATE_AUTO_COMPLETE:
                    getVideoPlayerMgr().seekTo(0);
                    getVideoPlayerMgr().play();
                    break;
            }
        } else if (R.id.vp_video_thumb == id) {
            startPlayVideo();
        } else if (R.id.vp_video_fullscreen == id) {
            //全屏播放
            toggleFullScreen();
        } else if (R.id.vp_video_play_error_view == id) {
            startPlayVideo();
        } else if (R.id.vp_video_small_window_back == id) {
            //关闭小窗口播放，并停止播放当前视频
            exitSmallWindowPlay(true);
        } else if (R.id.vp_video_fullScreen_back == id) {
            exitFullScreen();
        }
    }

    public boolean isViewPlaying() {
        return getVideoPlayerMgr().isViewPlaying(mViewHash);
    }


    public void newStartplay() {
        newStartplay(null);
    }

    public void newStartplay(View view) {
        if (!getVideoPlayerMgr().isViewPlaying(mViewHash)) {
            //存在正在播放的视频，先将上一个视频停止播放，再继续下一个视频的操作
            getVideoPlayerMgr().stop();
            getVideoPlayerMgr().setPlayingView(view);
        }

        int state = getVideoPlayerMgr().getState();

        if (TextUtils.isEmpty(mVideoUrl)) {
            Toast.makeText(getContext(), R.string.vp_no_url, Toast.LENGTH_SHORT).show();
            return;
        }
        switch (state) {
            case VideoPlayerState.STATE_NORMAL:
            case VideoPlayerState.STATE_ERROR:
                startPlayVideo();
                break;
            case VideoPlayerState.STATE_PLAYING:
                getVideoPlayerMgr().pause();
                break;
            case VideoPlayerState.STATE_PAUSE:
                getVideoPlayerMgr().play();
                break;
            case VideoPlayerState.STATE_AUTO_COMPLETE:
                getVideoPlayerMgr().seekTo(0);
                getVideoPlayerMgr().play();
                break;
        }
    }

    /**
     * 开始播放视频
     */
    public void startPlayVideo() {
        if (!Utils.isConnected(getContext())) {
            if (!getVideoPlayerMgr().isCached(mVideoUrl)) {
                Toast.makeText(getContext(), R.string.vp_no_network, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        ((Activity) getContext()).getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        requestAudioFocus();
        if (getVideoPlayerMgr().getvLast() != getParent()) {
            getVideoPlayerMgr().setVLastVisiable(false);
        }
        //先移除播放器关联的TextureView
        getVideoPlayerMgr().removeTextureView();

        TextureView textureView = createTextureView();
        mVideoTextureViewContainer.addView(textureView);
        //准备开始播放
        if (!ScreenViewState.isFullScreen(mCurrentScreenState)) {
            getVideoPlayerMgr().setVolume(0);
        }
        getVideoPlayerMgr().start(mVideoUrl, mViewHash);
        getVideoPlayerMgr().setTextureView(textureView);
    }

    public TextureView createTextureView() {
        //重新为播放器关联TextureView
        TextureView textureView = newTextureView();
        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER);
        textureView.setLayoutParams(params);
        return textureView;
    }

    /**
     * 创建一个TextureView
     * 此处单独写成一个方法可以方便后续自定义扩展TextureView
     *
     * @return
     */
    protected TextureView newTextureView() {
        return new TextureView(getContext());
    }

    public ImageView getThumbImageView() {
        return mVideoThumbView;
    }

    /************************ 底部SeekBar监听 ********************************/

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser) {
            int seekToTime = seekBar.getProgress() * mDuration / 100;
            getVideoPlayerMgr().seekTo(seekToTime);
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    /************************ 使用观察者模式监听播放状态的变化 ********************************/
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Utils.log("attached to window, view hash:" + mViewHash);
        getVideoPlayerMgr().addObserver(this);
        mToggleFullScreen = false;
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            /***
             * 进入小窗口播放后，视频在列表中原本播放视频的View因滑动进入可视范围从而又重新触发attach window
             * 因为原本播放视频的View与小窗口的mScreenState始终保持一致(小窗口状态{@link ScreenViewState.SCREEN_STATE_SMALL_WINDOW})，
             * 即使因点击小窗口关闭按钮停止播放后依然保持一致(理解这点很重要，这也是为什么在{@link #toggleSmallWindow()}中不存在视频播放时要重置屏幕状态的原因)，因此会触发此代码块
             */
//            toggleSmallWindow();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Utils.log("detached from window, view hash:" + mViewHash);
        getVideoPlayerMgr().removeObserver(this);
        if (mToggleFullScreen) {
            /**
             * 因为全屏播放切换触发detach window不做处理
             *
             * 全屏播放与小窗口播放不可能同时存在
             */
            return;
        }
        boolean isSmallWindowEnable = getVideoPlayerMgr().getConfig().isSmallWindowPlayEnable();
        if (isSmallWindowEnable) {
            /**
             * 如果小窗口功能启用则触发detach window有如下几种情况：
             * 1.视频列表中滑动触发
             * 2.进入小窗口视频播放后又退出小窗口播放，小窗口View会触发detach window
             *
             * getId() == R.id.vp_small_window_view_id时是退出小窗口播放时小窗口View触发的detach window
             * 而由退出小窗口播放导致小窗口View触发的detach window不做处理，因为该view已经从window中移除，不需要做其他处理
             * 如果做了处理反倒会影响播放状态
             */
            if (getId() != R.id.vp_small_window_view_id) {
                /**
                 * 视频列表滑动时触发detach window，此时切换小窗口播放状态，即：滑动自动开启小窗口播放
                 */
//                toggleSmallWindow();
            }
        } else {
            /**
             * 小窗口播放功能未开启时，如果触发了detach window则直接停止视频播放(如：视频列表滑动触发)
             */
            if (mCurrentState != VideoPlayerState.STATE_NORMAL) {
                getVideoPlayerMgr().stop();
            }
            onPlayStateChanged(VideoPlayerState.STATE_NORMAL);
        }
    }

    /************************ 播放状态发生改变时的相关逻辑处理 ********************************/
    @Override
    public final void update(Observable o, final Object arg) {

        if (getContext() == null) {
            return;
        }
        if (!(arg instanceof Message)) {
            return;
        }
        if (mViewHash != ((Message) arg).getHash() ||
                !mVideoUrl.equals(((Message) arg).getVideoUrl())) {
            return;
        }

        if (arg instanceof DurationMessage) {
            ((Activity) getContext()).runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    onDurationChanged(((DurationMessage) arg).getDuration());
                }
            });
            return;
        }

        if (arg instanceof BackPressedMessage) {
            onBackPressed((BackPressedMessage) arg);
            return;
        }

        if (!(arg instanceof UIStateMessage)) {
            return;
        }
        ((Activity) getContext()).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                onPlayStateChanged(((UIStateMessage) arg).getState());
            }
        });
    }

    /**
     * 点击返回键时的处理
     * 此时如果全屏播放则会退出全屏
     * <p>
     * 小窗口默认不做处理，如果需要处理小窗口，可以重载此方法实现
     *
     * @param message
     */
    protected void onBackPressed(BackPressedMessage message) {
        if (ScreenViewState.isFullScreen(message.getScreenState())) {
            exitFullScreen();
        }
    }

    /**
     * 播放状态发生改变时调用
     *
     * @param state
     */
    protected void onPlayStateChanged(int state) {
        if (getVideoPlayerMgr() != null) {
            getVideoPlayerMgr().setState(state);
        }
        mCurrentState = state;
        //getVideoPlayerMgr().setState(state);
        onChangeUIState(state);
        switch (state) {
            case VideoPlayerState.STATE_NORMAL:
                Utils.log("state change to: STATE_NORMAL");
                resetDuration();
                stopVideoProgressUpdate();
                abandonAudioFocus();
                ((Activity) getContext()).getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                break;
            case VideoPlayerState.STATE_LOADING:
                Utils.log("state change to: STATE_LOADING");
                break;
            case VideoPlayerState.STATE_PLAYING:
                Utils.log("state change to: STATE_PLAYING");
                startVideoProgressUpdate();
                break;
            case VideoPlayerState.STATE_PAUSE:
                Utils.log("state change to: STATE_PAUSE");
                stopVideoProgressUpdate();
                break;
            case VideoPlayerState.STATE_PLAYING_BUFFERING_START:
                Utils.log("state change to: STATE_PLAYING_BUFFERING_START");
                break;
            case VideoPlayerState.STATE_AUTO_COMPLETE:
                Utils.log("state change to: STATE_AUTO_COMPLETE");
                stopVideoProgressUpdate();
                exitFullScreen();
                exitSmallWindowPlay(true);
                break;
            case VideoPlayerState.STATE_ERROR:
                Utils.log("state change to: STATE_ERROR");
                resetDuration();
                stopVideoProgressUpdate();
                abandonAudioFocus();
                break;
            default:
                throw new IllegalStateException("Illegal Play State:" + state);
        }
    }

    /**
     * 重置视频时长
     */
    protected void resetDuration() {
        mDuration = 0;
    }

    /************************ UI状态更新 ********************************/

    /**
     * 更新各个播放状态下的UI
     *
     * @param state 播放状态消息
     */
    public void onChangeUIState(int state) {
        switch (state) {
            case VideoPlayerState.STATE_NORMAL:
                onChangeUINormalState();
                break;
            case VideoPlayerState.STATE_LOADING:
                onChangeUILoadingState();
                break;
            case VideoPlayerState.STATE_PLAYING:
                onChangeUIPlayingState();
                break;
            case VideoPlayerState.STATE_PAUSE:
                onChangeUIPauseState();
                break;
            case VideoPlayerState.STATE_PLAYING_BUFFERING_START:
                onChangeUISeekBufferingState();
                break;
            case VideoPlayerState.STATE_AUTO_COMPLETE:
                onChangeUICompleteState();
                break;
            case VideoPlayerState.STATE_ERROR:
                onChangeUIErrorState();
                break;
            default:
                throw new IllegalStateException("Illegal Play State:" + state);
        }
    }

    /**
     * 更新视频时长信息
     */
    public void onDurationChanged(int duration) {
        mDuration = duration;
        String time = Utils.formatVideoTimeLength(duration);
        mVideoTotalTimeView.setText(time);
    }

    /**
     * 更改头部视图状态
     *
     * @param showHeaderView 是否显示头部视图
     */
    protected void onChangeVideoHeaderViewState(boolean showHeaderView) {
        if (showHeaderView == false) {
            Utils.hideViewIfNeed(mVideoHeaderViewContainer);
            return;
        }
        if (ScreenViewState.isFullScreen(mCurrentScreenState)) {
            Utils.showViewIfNeed(mVideoHeaderViewContainer);
//            Utils.showViewIfNeed(mVideoFullScreenBackView);
        } else if (ScreenViewState.isNormal(mCurrentScreenState)) {
            if (mShowNormalStateTitleView) {
                Utils.showViewIfNeed(mVideoHeaderViewContainer);
//                Utils.hideViewIfNeed(mVideoFullScreenBackView);
            } else {
                Utils.hideViewIfNeed(mVideoHeaderViewContainer);
            }
        } else {
            //小窗口播放隐藏视频头部视图
            Utils.hideViewIfNeed(mVideoHeaderViewContainer);
        }
    }

    /**
     * UI状态更新为Normal状态，即初始状态
     */
    public void onChangeUINormalState() {
        //显示视频预览图
        Utils.showViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.hideViewIfNeed(mVideoLoadingBar);
        //显示播放按钮
        if (mCurrentScreenState != ScreenViewState.SCREEN_STATE_FULLSCREEN) {
            mVideoPlayView.setVisibility(VISIBLE);
            mVideoPlayView.setImageResource(R.drawable.vp_play_selector);
            Utils.showViewIfNeed(mVideoPlayView);
        }
        //隐藏底部控制条
        Utils.hideViewIfNeed(mVideoControllerView);
        //隐藏底部播放进度
        Utils.hideViewIfNeed(mBottomProgressBar);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //隐藏小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else if (ScreenViewState.isFullScreen(mCurrentScreenState)) {
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(true);
    }

    /**
     * UI状态更新为Loading状态，即视频加载状态
     */
    public void onChangeUILoadingState() {
        //显示视频预览图
//        Utils.hideViewIfNeed(mVideoThumbView);
        //显示加载loading
        Utils.showViewIfNeed(mVideoLoadingBar);
        //隐藏播放按钮
        Utils.hideViewIfNeed(mVideoPlayView);
        //隐藏底部控制条
        Utils.hideViewIfNeed(mVideoControllerView);
        //隐藏底部播放进度
        Utils.hideViewIfNeed(mBottomProgressBar);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //隐藏小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else {
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(false);
    }

    /**
     * UI状态更新为Playing状态，即视频播放状态
     */
    public void onChangeUIPlayingState() {
        //隐藏视频预览图
        Utils.hideViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.hideViewIfNeed(mVideoLoadingBar);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //隐藏底部控制条
            Utils.hideViewIfNeed(mVideoControllerView);
            cancelDismissControllerViewTimer();
            //显示底部播放进度
            Utils.showViewIfNeed(mBottomProgressBar);
            //隐藏暂停按钮
//            Utils.hideViewIfNeed(mVideoPlayView);
            mVideoPlayView.setVisibility(GONE);

            //显示小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else {
            //显示底部控制条
            Utils.showViewIfNeed(mVideoControllerView);
            startDismissControllerViewTimer();
            //隐藏底部播放进度
            Utils.hideViewIfNeed(mBottomProgressBar);
            //显示暂停按钮
//            mVideoPlayView.setImageResource(R.drawable.vp_pause_selector);
            mVideoPlayView.setVisibility(GONE);
//            Utils.showViewIfNeed(mVideoPlayView);
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(true);

        if (!ScreenViewState.isFullScreen(mCurrentScreenState)) {
            Utils.showViewIfNeed(mVideoControllerView);
        } else {
            Utils.hideViewIfNeed(mVideoControllerView);
        }
    }

    /**
     * UI状态更新为SeekBuffer状态，即视拖动进度条
     */
    public void onChangeUISeekBufferingState() {
        //隐藏视频预览图
        Utils.hideViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.showViewIfNeed(mVideoLoadingBar);
        //隐藏暂停按钮
        Utils.hideViewIfNeed(mVideoPlayView);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //隐藏底部控制条
            Utils.hideViewIfNeed(mVideoControllerView);
            cancelDismissControllerViewTimer();
            //显示底部播放进度
            Utils.showViewIfNeed(mBottomProgressBar);
            //显示小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else {
            //显示底部控制条
            Utils.showViewIfNeed(mVideoControllerView);
            cancelDismissControllerViewTimer();
            //隐藏底部播放进度
            Utils.hideViewIfNeed(mBottomProgressBar);
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(false);

        if (ScreenViewState.isFullScreen(mCurrentScreenState)) {
            Utils.hideViewIfNeed(mVideoControllerView);
        } else {
            Utils.showViewIfNeed(mVideoControllerView);
        }
    }

    /**
     * UI状态更新为Pause状态，即视频暂停播放状态
     */
    public void onChangeUIPauseState() {
        //隐藏视频预览图
        Utils.hideViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.hideViewIfNeed(mVideoLoadingBar);
        //显示底部控制条
        Utils.showViewIfNeed(mVideoControllerView);
        cancelDismissControllerViewTimer();
        //隐藏底部播放进度
        Utils.hideViewIfNeed(mBottomProgressBar);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //显示小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
            //隐藏播放按钮
//            Utils.hideViewIfNeed(mVideoPlayView);
            mVideoPlayView.setVisibility(GONE);
        } else {
            //显示播放按钮
            mVideoPlayView.setImageResource(R.drawable.vp_play_selector);
            mVideoPlayView.setVisibility(GONE);
//            Utils.showViewIfNeed(mVideoPlayView);
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(true);
        if (!ScreenViewState.isFullScreen(mCurrentScreenState)) {
            Utils.showViewIfNeed(mVideoControllerView);
        } else {
            Utils.hideViewIfNeed(mVideoControllerView);
        }
    }


    protected IVideoPlayerState videoPlayerState;

    public void setCompleteDelegate(IVideoPlayerState state) {
        this.videoPlayerState = state;
    }

    /**
     * UI状态更新为Complete状态，即视频播放结束状态
     */
    public void onChangeUICompleteState() {
        //显示视频预览图
        Utils.showViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.hideViewIfNeed(mVideoLoadingBar);
        //显示再次播放按钮
        if (mCurrentScreenState != ScreenViewState.SCREEN_STATE_FULLSCREEN) {
            mVideoPlayView.setImageResource(R.drawable.vp_replay_selector);
            Utils.showViewIfNeed(mVideoPlayView);
        }
        //显示底部控制条
        Utils.hideViewIfNeed(mVideoControllerView);
        cancelDismissControllerViewTimer();
        //隐藏底部播放进度
        Utils.hideViewIfNeed(mBottomProgressBar);
        //隐藏播放错误文案
        Utils.hideViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //显示小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else {
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        updateProgress(mDuration);
        onChangeVideoHeaderViewState(true);

        if (videoPlayerState != null) {
            videoPlayerState.onVideoComplete();
        }
    }

    /**
     * UI状态更新为Error状态，即视频播放错误状态
     */
    public void onChangeUIErrorState() {
        //隐藏视频预览图
        Utils.hideViewIfNeed(mVideoThumbView);
        //隐藏加载loading
        Utils.hideViewIfNeed(mVideoLoadingBar);
        //隐藏播放按钮
        Utils.hideViewIfNeed(mVideoPlayView);
        //隐藏底部控制条
        Utils.hideViewIfNeed(mVideoControllerView);
        cancelDismissControllerViewTimer();
        //隐藏底部播放进度
        Utils.hideViewIfNeed(mBottomProgressBar);
        //显示播放错误文案
        Utils.showViewIfNeed(mVideoErrorView);
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //显示小窗口关闭按钮
            Utils.showViewIfNeed(mVideoSmallWindowBackView);
        } else {
            //隐藏小窗口关闭按钮
            Utils.hideViewIfNeed(mVideoSmallWindowBackView);
        }
        onChangeVideoHeaderViewState(false);
    }

    /**
     * 当触摸视频时更新相关UI状态
     */
    public void onChangeUIWhenTouchVideoView() {
        if (mCurrentState != VideoPlayerState.STATE_PLAYING) {
            return;
        }
        boolean isAllShown = Utils.isViewShown(mVideoPlayView) && Utils.isViewShown(mVideoControllerView);
//        if (isAllShown) {
        if (false) {
            hideFullScreenTouchStateView();
        } else {
            showFullScreenTouchStateView();
        }
    }

    protected void hideFullScreenTouchStateView() {
        Utils.hideViewIfNeed(mVideoPlayView);
//        Utils.hideViewIfNeed(mVideoControllerView);
        Utils.showViewIfNeed(mBottomProgressBar);
        onChangeVideoHeaderViewState(false);
        cancelDismissControllerViewTimer();
    }

    private void showFullScreenTouchStateView() {
        if (mCurrentScreenState != ScreenViewState.SCREEN_STATE_FULLSCREEN) {
            Utils.showViewIfNeed(mVideoPlayView);
        }
//        Utils.showViewIfNeed(mVideoControllerView);
        Utils.hideViewIfNeed(mBottomProgressBar);
        startDismissControllerViewTimer();
        onChangeVideoHeaderViewState(true);
    }

    /**
     * 开始计时，mAutoDismissTime时间后自动隐藏底部控制条和播放按钮
     */
    public void startDismissControllerViewTimer() {
        cancelDismissControllerViewTimer();
        mDismissControllerViewTimer = new Timer();
        mDismissControllerViewTimerTask = new DismissControllerViewTimerTask();
        mDismissControllerViewTimer.schedule(mDismissControllerViewTimerTask, mAutoDismissTime);
    }

    /**
     * 取消自动隐藏底部控制条任务
     */
    public void cancelDismissControllerViewTimer() {
        if (mDismissControllerViewTimer != null) {
            mDismissControllerViewTimer.cancel();
        }
        if (mDismissControllerViewTimerTask != null) {
            mDismissControllerViewTimerTask.cancel();
        }
    }

    /**
     * 设置是否自动播放
     *
     * @param auto true则自动播放。
     */
    @Override
    public void setAutoPlay(boolean auto) {
        isAutoPlay = auto;
    }

    /**
     * 是否显示控制栏
     *
     * @param show
     */
    @Override
    public void setControlBarCanShow(boolean show) {

    }

    /**
     * 是否显示标题栏
     *
     * @param show
     */
    @Override
    public void setTitleBarCanShow(boolean show) {

    }

    /**
     * 播放器释放
     */
    @Override
    public void destroy() {

    }

    /**
     * 设置视频封面
     *
     * @param uri
     */
    @Override
    public void setCoverData(Object uri) {

    }

    /**
     * 设置小屏或者全屏
     *
     * @param screenMode
     */
    @Override
    public void changeScreenMode(int screenMode) {

    }

    /**
     * 获取屏幕模式
     *
     * @return
     */
    @Override
    public int getScreenMode() {
        return 0;
    }

    /**
     * 获取缓冲进度
     *
     * @return 缓冲进度，值为0～100。
     */
    @Override
    public int getBufferPercentage() {
        return 0;
    }

    /**
     * 设置屏幕亮度
     *
     * @param brightness 亮度值：0~255.
     */
    @Override
    public void setScreenBrightness(int brightness) {

    }

    /**
     * 获取屏幕亮度
     *
     * @return 亮度值
     */
    @Override
    public int getScreenBrightness() {
        return 0;
    }

    /**
     * 获取缓冲进度
     *
     * @return
     */
    @Override
    public int getBufferingPosition() {
        return 0;
    }

    /**
     * 播放时，控制条3秒自动隐藏任务
     */
    public class DismissControllerViewTimerTask extends TimerTask {

        @Override
        public void run() {

            int state = mCurrentState;
            if (state != VideoPlayerState.STATE_NORMAL
                    && state != VideoPlayerState.STATE_ERROR
                    && state != VideoPlayerState.STATE_AUTO_COMPLETE) {
                if (getContext() != null && getContext() instanceof Activity) {
                    ((Activity) getContext()).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            hideFullScreenTouchStateView();
                        }
                    });
                }
            }
        }
    }

    /************************ 更新播放进度 ********************************/

    protected static final int PROGRESS_UPDATE_INTERNAL = 300;
    protected static final int PROGRESS_UPDATE_INITIAL_INTERVAL = 100;
    protected final ScheduledExecutorService mExecutorService = Executors.newSingleThreadScheduledExecutor();
    protected ScheduledFuture<?> mScheduleFuture;

    /**
     * 开始更新播放进度
     */
    protected void startVideoProgressUpdate() {
        stopVideoProgressUpdate();
        if (!mExecutorService.isShutdown()) {
            mScheduleFuture = mExecutorService.scheduleAtFixedRate(
                    new Runnable() {
                        @Override
                        public void run() {

                            post(mUpdateProgressTask);
                        }
                    }, PROGRESS_UPDATE_INITIAL_INTERVAL,
                    PROGRESS_UPDATE_INTERNAL, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 停止更新播放进度
     */
    protected void stopVideoProgressUpdate() {
        if (mScheduleFuture != null) {
            mScheduleFuture.cancel(false);
        }
    }

    protected final Runnable mUpdateProgressTask = new Runnable() {
        @Override
        public void run() {
            if (getVideoPlayerMgr() != null) {
                int position = getVideoPlayerMgr().getCurrentPosition();
                updateProgress(position);

            }
        }
    };

    protected void updateProgress(int position) {
        int progress = position * 100 / (mDuration == 0 ? 1 : mDuration);
        mVideoPlayTimeView.setText(Utils.formatVideoTimeLength(position));
        mVideoPlaySeekBar.setProgress(progress);
        mBottomProgressBar.setProgress(progress);
    }

    /************************ 全屏播放相关操作 ********************************/
    /**
     * 切换全屏播放状态
     */
    protected boolean mToggleFullScreen = false;
    /**
     * 切换全屏播放前当前VideoPlayerView的父容器
     */
    protected ViewGroup mOldParent;
    /**
     * 切换全屏播放前当前VideoPlayerView的在父容器中的索引
     */
    protected int mOldIndex = 0;
    /**
     * 切换到全屏播放前当前VideoPlayerView的宽度
     */
    protected int mVideoWidth;
    /**
     * 切换到全屏播放前当前VideoPlayerView的高度
     */
    protected int mVideoHeight;

    /**
     * 全屏与非全屏切换
     * <p>
     * 全屏播放实现逻辑：
     * 1.将当前VideoPlayerView从父容器中移除
     * 2.然后再将当前VideoPlayerView添加到当前Activity的顶级容器Window.ID_ANDROID_CONTENT中
     * 3.设置当前Activity为全屏状态
     * 4.设置横屏
     * <p>
     * 步骤1和2保证了所有的播放操作均为同一对象，不存在播放状态的变化，因而可以有效的避免播放状态导致的异常崩溃
     */
    public void toggleFullScreen() {
        if (ScreenViewState.isFullScreen(mCurrentScreenState)) {
            exitFullScreen();
        } else if (ScreenViewState.isNormal(mCurrentScreenState)) {
            startFullScreen();
        } else {
            throw new IllegalStateException("the screen state is error, state=" + mCurrentScreenState);
        }
    }

    /**
     * 开始全屏播放
     * <p>
     * 使用全屏播放功能时一定要在对应的Activity声明中添加配置：
     * android:configChanges="orientation|screenSize|keyboardHidden"
     */
    public void startFullScreen() {
        mToggleFullScreen = true;
        getVideoPlayerMgr().setScreenState(mCurrentScreenState = ScreenViewState.SCREEN_STATE_FULLSCREEN);
        getVideoPlayerMgr().setVolume(4);
//        getVideoPlayerMgr().pause();

        ViewGroup windowContent = (ViewGroup) (Utils.getActivity(getContext())).findViewById(Window.ID_ANDROID_CONTENT);
        mVideoWidth = this.getWidth();
        mVideoHeight = this.getHeight();
        //mVideoHeight = (int) (mVideoWidth/ Ratio);
        mOldParent = (ViewGroup) this.getParent();
        if (mOldParent != null) {
            mOldIndex = mOldParent.indexOfChild(this);
            mOldParent.removeView(this);
        }
        //FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(mVideoWidth, (int) (mVideoWidth / Ratio));
        //windowContent.addView(this, lp);
        if (Ratio == 0.0f)
            Ratio = getVideoPlayerMgr().getVideoRatio();
        dialog = new FcFullScreenPlayerDialog(getContext(), this, Ratio, TextUtils.isEmpty(mVideoTitle) ? "" : String.valueOf(mVideoTitle), new FcFullScreenPlayerDialog.DismissListener() {
            @Override
            public void doDismissCallback() {
                toggleFullScreen();
            }
        });

        dialog.show();
        Utils.hideViewIfNeed(mVideoControllerView);
        Utils.hideViewIfNeed(mVideoPlayView);
        viewStubFullScreenGestureView();
        Utils.getActivity(getContext()).getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);   //设置全屏
        Utils.getActivity(getContext()).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);      //SCREEN_ORIENTATION_SENSOR

        mVideoFullScreenView.setImageResource(R.mipmap.iv_pc_full_scree_play);
        startVideoProgressUpdate();
//        getVideoPlayerMgr().play();
//        videoPlay.setVisibility(GONE);
        if (mCurrentState == VideoPlayerState.STATE_PAUSE) {
            dialog.iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_play);
            dialog.iv_play.setVisibility(VISIBLE);
        } else if (mCurrentState == VideoPlayerState.STATE_PLAYING) {
            dialog.iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_stop);
            dialog.iv_play.setVisibility(GONE);
        }
        int volume = getVideoPlayerMgr().getVolume();
        if (volume != 0) {
            dialog.iv_mute.setImageResource(R.mipmap.ic_game_share_unmute);
        } else {
            dialog.iv_mute.setImageResource(R.mipmap.ic_game_share_mute);
        }
    }

    FcFullScreenPlayerDialog dialog;

    /**
     * 退出全屏播放
     */
    public void exitFullScreen() {
        if (!ScreenViewState.isFullScreen(mCurrentScreenState)) {
            return;
        }
        mToggleFullScreen = true;
        getVideoPlayerMgr().setScreenState(mCurrentScreenState = ScreenViewState.SCREEN_STATE_NORMAL);
        getVideoPlayerMgr().setVolume(0);
//        getVideoPlayerMgr().pause();

        //ViewGroup windowContent = (ViewGroup) (Utils.getActivity(getContext())).findViewById(Window.ID_ANDROID_CONTENT);
        //windowContent.removeView(this);
        dialog.getView();
        Utils.showViewIfNeed(mVideoControllerView);
        if (mCurrentState == VideoPlayerState.STATE_PAUSE) {
            Utils.showViewIfNeed(mVideoPlayView);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(mVideoWidth, mVideoHeight);
        if (mOldParent != null) {
            mOldParent.addView(this, mOldIndex, lp);
        }

        Utils.getActivity(getContext()).getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);//设置全屏
        Utils.getActivity(getContext()).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);


//        if (mCurrentState != VideoPlayerState.STATE_AUTO_COMPLETE && mOldParent != null) {
//            getVideoPlayerMgr().play();
//            videoPlay.setVisibility(GONE);
//            int volume = getVideoPlayerMgr().getVolume();
//            if (volume != 0.0) {
//                mVideoMute.setImageResource(R.mipmap.ic_game_share_unmute);
//            } else {
//                mVideoMute.setImageResource(R.mipmap.ic_game_share_mute);
//            }
//        }
        if (mCurrentState == VideoPlayerState.STATE_PAUSE) {
            dialog.iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_stop);
            dialog.iv_play.setVisibility(VISIBLE);
        } else if (mCurrentState == VideoPlayerState.STATE_PLAYING) {
            dialog.iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_play);
            dialog.iv_play.setVisibility(GONE);
        }

        mVideoFullScreenView.setImageResource(R.mipmap.iv_pc_full_scree_play);
        mOldParent = null;
        mOldIndex = 0;
    }

    public ViewGroup getOldParent() {
        return mOldParent;
    }

    /************************ 小窗口播放 ********************************/

    /**
     * 切换小窗口播放
     */
    public void toggleSmallWindow() {

        if (mCurrentState == VideoPlayerState.STATE_NORMAL) {
            //不处于播放状态
            return;
        }
        if (getVideoPlayerMgr().hasViewPlaying() == false) {
            /**
             * 点击小窗口的关闭按钮停止播放后，视频原本的View再次attach window后依然会进入此代码块
             * 而在停止播放时，因视频原本的View已经detach window了，所以无法更新其播放状态为PlayState.STATE_NORMAL
             * 因此此种情况仍然会进入此代码块，所以此时将该View状态重置
             */
            resetViewState();
            //界面上没有视频在播放
            return;
        }
        //Screen处于正常状态
        if (ScreenViewState.isNormal(mCurrentScreenState)) {
            startSmallWindowPlay();
        } else {
            exitSmallWindowPlay(false);
        }
    }

    /**
     * 开始小窗口播放
     */
    public void startSmallWindowPlay() {
        stopVideoProgressUpdate();
        getVideoPlayerMgr().setScreenState(mCurrentScreenState = ScreenViewState.SCREEN_STATE_SMALL_WINDOW);
        FcVideoPlayerView absVideoPlayerView = new FcVideoPlayerView(getContext());
        absVideoPlayerView.setId(R.id.vp_small_window_view_id);
        absVideoPlayerView.mDuration = mDuration;
        absVideoPlayerView.mVideoUrl = mVideoUrl;
        absVideoPlayerView.mViewHash = mViewHash;
        absVideoPlayerView.mShowNormalStateTitleView = mShowNormalStateTitleView;
        TextureView textureView = absVideoPlayerView.createTextureView();
        absVideoPlayerView.mVideoTextureViewContainer.addView(textureView);
        getVideoPlayerMgr().setTextureView(textureView);

        ViewGroup windowContent = (ViewGroup) (Utils.getActivity(getContext())).findViewById(Window.ID_ANDROID_CONTENT);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(mSmallWindowWidth, mSmallWindowHeight);
        lp.gravity = Gravity.RIGHT | Gravity.BOTTOM;
        windowContent.addView(absVideoPlayerView, lp);

        /**
         * 先将小窗口播放视频的View添加到Window后再设置小窗口View的屏幕状态，
         * 否则会导致小窗口触发attach window时又立刻执行了toggleSmallWindow()从而又退出了小窗口播放
         *
         * 下面状态的设置必须在addView之后执行，否则会进入死循环
         */
        absVideoPlayerView.mCurrentScreenState = mCurrentScreenState;
        absVideoPlayerView.mCurrentState = mCurrentState;

        absVideoPlayerView.onPlayStateChanged(mCurrentState);
    }

    /**
     * 退出小窗口播放
     *
     * @param forceStop 退出小窗口时是否强制停止播放
     */
    public void exitSmallWindowPlay(boolean forceStop) {
        if (ScreenViewState.isSmallWindow(mCurrentScreenState) == false) {
            return;
        }

        ViewGroup windowContent = (ViewGroup) (Utils.getActivity(getContext())).findViewById(Window.ID_ANDROID_CONTENT);
        FcVideoPlayerView smallWindowView = (FcVideoPlayerView) windowContent.findViewById(R.id.vp_small_window_view_id);
        smallWindowView.stopVideoProgressUpdate();
        getVideoPlayerMgr().setScreenState(mCurrentScreenState = ScreenViewState.SCREEN_STATE_NORMAL);
        getVideoPlayerMgr().setTextureView(null);
        smallWindowView.mVideoTextureViewContainer.removeAllViews();

        mDuration = smallWindowView.mDuration;
        mVideoUrl = smallWindowView.mVideoUrl;
        mViewHash = smallWindowView.mViewHash;
        mCurrentState = smallWindowView.mCurrentState;
        mShowNormalStateTitleView = smallWindowView.mShowNormalStateTitleView;

        if (forceStop) {
            getVideoPlayerMgr().stop();
            windowContent.removeView(smallWindowView);
        } else {

            windowContent.removeView(smallWindowView);

            TextureView textureView = createTextureView();
            mVideoTextureViewContainer.addView(textureView);
            getVideoPlayerMgr().setTextureView(textureView);

            onPlayStateChanged(mCurrentState);
        }
    }

    /************************ 音频焦点获取与释放 ********************************/
    @Override
    public void onAudioFocusChange(int focusChange) {
        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_GAIN:
                if (getVideoPlayerMgr().getState() == VideoPlayerState.STATE_PAUSE) {
                    getVideoPlayerMgr().play();
                }
                break;
            case AudioManager.AUDIOFOCUS_LOSS:
                //长时间失去Focus
                getVideoPlayerMgr().stop();
                Utils.log("AudioManager.AUDIOFOCUS_LOSS");
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                //短时间失去Focus
                if (getVideoPlayerMgr().isPlaying()) {
                    getVideoPlayerMgr().pause();
                }
                Utils.log("AudioManager.AUDIOFOCUS_LOSS_TRANSIENT");
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                break;
        }
    }

    /**
     * 请求获取AudioFocus
     */
    protected void requestAudioFocus() {
        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        audioManager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
    }

    /**
     * 释放AudioFocus
     */
    protected void abandonAudioFocus() {
        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        audioManager.abandonAudioFocus(this);
    }

    /************************ 手势操作逻辑处理 ********************************/

    protected boolean mIsTouchControllerView = false;

    @Override
    public boolean onTouch(View v, MotionEvent event) {

        int id = v.getId();
        if (ScreenViewState.isSmallWindow(mCurrentScreenState)) {
            //小窗口播放时不响应手势操作
            return false;
        }
        //onTouchToVideoView(event);
        if (R.id.vp_video_surface_container == id) {
        } else if (R.id.vp_video_bottom_controller_view == id) {
            //onTouchToControllerView(event);
        }

        return false;
    }

    /**
     * 底部Controller View Touch后的逻辑处理
     *
     * @param event
     */
    public void onTouchToControllerView(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mIsTouchControllerView = true;
                cancelDismissControllerViewTimer();
                break;
            case MotionEvent.ACTION_UP:
                //Touch到Controller View时该View不会触发ActionUp事件，只触发VideoView的ActionUp事件
                break;
        }
    }

    /**
     * TextureView Touch后的逻辑处理
     * <p>
     * 主要处理逻辑为：
     * 1.触摸该View时显示或因此底部控制条
     * 2.控制音量，亮度，快进和后退
     *
     * @param event
     */
    public void onTouchToVideoView(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                cancelDismissControllerViewTimer();
                break;
            case MotionEvent.ACTION_UP:
                if (mIsTouchControllerView) {
                    startDismissControllerViewTimer();
                } else {
                    onChangeUIWhenTouchVideoView();
                }
                mIsTouchControllerView = false;
                break;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mTouchDownX = event.getRawX();
                mTouchDownY = event.getRawY();
                break;
            case MotionEvent.ACTION_MOVE:
                if (mCurrentState != VideoPlayerState.STATE_PLAYING && mCurrentState != VideoPlayerState.STATE_PAUSE) {
                    break;
                }
                float xDis = Math.abs(mTouchDownX - event.getRawX());
                float yDis = Math.abs(event.getRawY() - mTouchDownY);
                Utils.logTouch("TouchSlop:" + mTouchSlop + ", xDis:" + xDis + ", yDis:" + yDis);
                if (isFlingLeft(mTouchDownX, mTouchDownY, event)) {//向左滑，退后
                    hideFullScreenTouchStateView();
                    Utils.logTouch("Fling Left");
//                    videoSeek(false);
                    mTouchDownX = event.getRawX();
                    mTouchDownY = event.getRawY();
                } else if (isFlingRight(mTouchDownX, mTouchDownY, event)) {//向右滑，快进
                    hideFullScreenTouchStateView();
                    Utils.logTouch("Fling Right");
//                    videoSeek(true);
                    mTouchDownX = event.getRawX();
                    mTouchDownY = event.getRawY();
                } else if (isScrollVertical(mTouchDownX, mTouchDownY, event)) {//垂直方向滑
                    hideFullScreenTouchStateView();
                    if (isScrollVerticalRight(mTouchDownX, event)) {//屏幕右边上下滑
                        Utils.logTouch("isScrollVerticalRight");
                        if (Math.abs(event.getRawY() - mTouchDownY) >= mVolumeDistance) {
                            changeVideoVolume(event.getRawY() < mTouchDownY);
                            mTouchDownX = event.getRawX();
                            mTouchDownY = event.getRawY();
                        }
                    } else if (isScrollVerticalLeft(mTouchDownX, event)) {//屏幕左边上下滑
                        Utils.logTouch("isScrollVerticalLeft");
                        if (Math.abs(event.getRawY() - mTouchDownY) >= mBrightnessDistance) {
                            changeBrightness(event.getRawY() < mTouchDownY);
                            mTouchDownX = event.getRawX();
                            mTouchDownY = event.getRawY();
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                switch (mCurrentGestureState) {
                    case GestureTouchState.STATE_VIDEO_PROGRESS:
                        if (mGestureSeekToPosition != -1) {
                            getVideoPlayerMgr().seekTo(mGestureSeekToPosition);
                            mGestureSeekToPosition = -1;
                            Utils.hideViewIfNeed(mVideoChangeProgressView);
                            showFullScreenTouchStateView();
                        }
                        break;
                    case GestureTouchState.STATE_VOLUME:
                        Utils.hideViewIfNeed(mVideoVolumeView);
                        break;
                    case GestureTouchState.STATE_BRIGHTNESS:
                        Utils.hideViewIfNeed(mVideoBrightnessView);
                        break;
                }
                break;
        }
    }

    /**
     * 全屏播放时手势调节音量，亮度，快进后退时的视图
     */
    protected ViewStub mFullScreenViewStub;
    /**
     * 全屏手势调节 音量视图
     */
    protected LinearLayout mVideoVolumeView;
    /**
     * 全屏手势调节 音量进度条
     */
    protected ProgressBar mVideoVolumeProgress;
    /**
     * 全屏手势调节 亮度视图
     */
    protected LinearLayout mVideoBrightnessView;
    /**
     * 全屏手势调节 亮度进度条
     */
    protected ProgressBar mVideoBrightnessProgress;
    /**
     * 全屏手势调节 快进后退视图
     */
    protected View mVideoChangeProgressView;
    /**
     * 全屏手势调节 快进后退图标
     */
    protected ImageView mVideoChangeProgressIcon;
    /**
     * 全屏手势调节 快进后退当前播放进度
     */
    protected TextView mVideoChangeProgressCurrPro;
    /**
     * 全屏手势调节 快进后退 视频长度
     */
    protected TextView mVideoChangeProgressTotal;
    /**
     * 全屏手势调节 快进后退进度条
     */
    protected ProgressBar mVideoChangeProgressBar;
    /**
     * 手势触摸点坐标
     */
    protected float mTouchDownX, mTouchDownY;
    protected static final int TOTAL_PERCENT = 100;
    /**
     * 每次快进后退的大小
     */
    protected static final int VIDEO_SEEK_STEP = 2000;
    /**
     * 音量每次改变的大小
     */
    protected static final int VOLUME_STEP = 1;
    /**
     * 亮度每次改变的大小
     */
    protected static final float BRIGHTNESS_STEP = 0.08f;
    /**
     * 最大亮度值
     */
    protected static final float MAX_BRIGHTNESS = 1.0f;
    /**
     * 看作为滑动操作的阀值
     */
    protected int mTouchSlop = 0;
    /**
     * 最大音量
     */
    protected int mMaxVolume;
    /**
     * 调节音量滑动的距离阀值
     */
    protected float mVolumeDistance = 0;
    /**
     * 调节亮度滑动的距离阀值
     */
    protected float mBrightnessDistance = 0;
    /**
     * 手势操作状态
     */
    protected int mCurrentGestureState = GestureTouchState.STATE_NONE;
    /**
     * 手势操作时，最终要seek to的位置
     */
    protected int mGestureSeekToPosition = -1;
    protected AudioManager mAudioManager;

    /**
     * 初始化全屏播放时手势操作相关参数信息
     */
    protected void initFullScreenGestureParams() {
        mTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mMaxVolume = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        mVolumeDistance = mScreenHeight / 3.0f / mMaxVolume;
        mBrightnessDistance = mScreenHeight / 3.0f / (MAX_BRIGHTNESS / BRIGHTNESS_STEP);

        int volume = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        mVideoVolumeProgress.setProgress((int) (volume * 1.0 / mMaxVolume * TOTAL_PERCENT + 0.5f));

        //获取当前屏幕亮度,获取失败则返回255
        int currLight = android.provider.Settings.System.getInt(getContext().getContentResolver(),
                android.provider.Settings.System.SCREEN_BRIGHTNESS,
                255);
        float screenLight = currLight / 255f;

        WindowManager.LayoutParams window = ((Activity) getContext()).getWindow().getAttributes();
        window.screenBrightness = screenLight;
        mVideoBrightnessProgress.setProgress((int) (screenLight * TOTAL_PERCENT));
    }

    /**
     * 加载并初始化全屏播放时手势操作相关视图
     */
    protected void viewStubFullScreenGestureView() {
        if (mFullScreenViewStub == null) {
            return;
        }
        mFullScreenViewStub.setVisibility(VISIBLE);
        mVideoVolumeView = (LinearLayout) findViewById(R.id.vp_video_volume);
        mVideoVolumeProgress = (ProgressBar) findViewById(R.id.vp_video_volume_progressbar);
        mVideoBrightnessView = (LinearLayout) findViewById(R.id.vp_video_brightness);
        mVideoBrightnessProgress = (ProgressBar) findViewById(R.id.vp_video_brightness_progressbar);
        mVideoChangeProgressView = findViewById(R.id.vp_video_change_progress_view);
        mVideoChangeProgressIcon = (ImageView) findViewById(R.id.vp_video_change_progress_icon);
        mVideoChangeProgressCurrPro = (TextView) findViewById(R.id.vp_video_change_progress_current);
        mVideoChangeProgressTotal = (TextView) findViewById(R.id.vp_video_change_progress_total);
        mVideoChangeProgressBar = (ProgressBar) findViewById(R.id.vp_video_change_progress_bar);
        initFullScreenGestureParams();
    }

    /**
     * 调整视频音量大小
     *
     * @param isTurnUp 是否调大音量
     */
    protected void changeVideoVolume(boolean isTurnUp) {
        mCurrentGestureState = GestureTouchState.STATE_VOLUME;
        Utils.showViewIfNeed(mVideoVolumeView);
        int volume = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (isTurnUp) {
            volume = volume + VOLUME_STEP >= mMaxVolume ? mMaxVolume : volume + VOLUME_STEP;
        } else {
            volume = volume - VOLUME_STEP > 0 ? volume - VOLUME_STEP : 0;
        }
        mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
        mVideoVolumeProgress.setProgress((int) (volume * 1.0 / mMaxVolume * TOTAL_PERCENT + 0.5f));
    }

    /**
     * 调整屏幕亮度
     *
     * @param isDodge 是否调亮
     */
    protected void changeBrightness(boolean isDodge) {
        mCurrentGestureState = GestureTouchState.STATE_BRIGHTNESS;
        Utils.showViewIfNeed(mVideoBrightnessView);
        WindowManager.LayoutParams mWindowAttr = ((Activity) getContext()).getWindow().getAttributes();
        float brightness = mWindowAttr.screenBrightness;
        if (isDodge) {
            brightness = brightness < MAX_BRIGHTNESS ? brightness + BRIGHTNESS_STEP : MAX_BRIGHTNESS;
        } else {
            brightness = brightness > 0f ? brightness - BRIGHTNESS_STEP : 0f;
        }
        //只会改变当前屏幕的亮度
        mWindowAttr.screenBrightness = brightness;
        ((Activity) getContext()).getWindow().setAttributes(mWindowAttr);
        mVideoBrightnessProgress.setProgress((int) (brightness * TOTAL_PERCENT));
    }

    /**
     * 视频前进后退
     *
     * @param isForward
     */
    protected void videoSeek(boolean isForward) {
        mCurrentGestureState = GestureTouchState.STATE_VIDEO_PROGRESS;
        Utils.showViewIfNeed(mVideoChangeProgressView);
        int step = VIDEO_SEEK_STEP;//每次前进后退1秒
        if (mGestureSeekToPosition == -1) {
            mGestureSeekToPosition = getVideoPlayerMgr().getCurrentPosition();//当前播放时长
        }
        if (isForward) {//前进
            mVideoChangeProgressIcon.setImageResource(R.drawable.vp_ic_fast_forward);
            mGestureSeekToPosition = mGestureSeekToPosition + step >= mDuration ? mDuration : mGestureSeekToPosition + step;
        } else {
            mVideoChangeProgressIcon.setImageResource(R.drawable.vp_ic_fast_back);
            mGestureSeekToPosition = mGestureSeekToPosition - step <= 0 ? 0 : mGestureSeekToPosition - step;
        }
        mVideoChangeProgressCurrPro.setText(Utils.formatVideoTimeLength(mGestureSeekToPosition));
        mVideoChangeProgressTotal.setText("/" + Utils.formatVideoTimeLength(mDuration));
        mVideoChangeProgressBar.setProgress((int) (mGestureSeekToPosition * 1.0f / mDuration * TOTAL_PERCENT + 0.5f));
    }

    protected boolean isFlingRight(float downX, float downY, MotionEvent e2) {
        return (e2.getRawX() - downX > mTouchSlop)
                && (Math.abs(e2.getRawY() - downY) < mTouchSlop);
    }

    protected boolean isFlingLeft(float downX, float downY, MotionEvent e2) {
        return (downX - e2.getRawX() > mTouchSlop)
                && (Math.abs(e2.getRawY() - downY) < mTouchSlop);
    }

    protected boolean isScrollVertical(float downX, float downY, MotionEvent e2) {
        return (Math.abs(e2.getRawX() - downX) < mTouchSlop)
                && (Math.abs(e2.getRawY() - downY) > mTouchSlop);
    }

    protected boolean isScrollVerticalRight(float downX, MotionEvent e2) {
        return downX > mScreenWidth / 2 && e2.getRawX() > mScreenWidth / 2;
    }

    protected boolean isScrollVerticalLeft(float downX, MotionEvent e2) {
        return downX < mScreenWidth / 2 && e2.getRawX() < mScreenWidth / 2;
    }

    public int getmViewHash() {
        return mViewHash;
    }
}
