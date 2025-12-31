package im.rightkinghts.ui.hui.friendscircle_v1.player.player;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.VideoPlayerState;
import im.rightkinghts.ui.hui.friendscircle_v1.player.utils.Utils;
import im.rightkinghts.ui.hui.friendscircle_v1.player.view.FcVideoPlayerView;

/**
 * 朋友圈视频全屏播放dialog
 */
public class FcFullScreenPlayerDialog extends Dialog implements View.OnTouchListener, SeekBar.OnSeekBarChangeListener {

    Context context;
    RelativeLayout root_view;
    private SeekBar videoPlayerSeekbar;
    private int mDuration;
    private TextView tv_total_time, tv_current_time, tv_title;
    public ImageView iv_play, iv_mute;
    private LinearLayout ll_title_bar, ll_state_bar;
    private boolean blnMute = false;
    private VideoPlayerManager mVideoPlayerManager;

    @SuppressLint("SourceLockedOrientationActivity")
    public FcFullScreenPlayerDialog(Context context, FcVideoPlayerView player, float Ratio, String strTitle, FcFullScreenPlayerDialog.DismissListener Listener) {
        super(context, R.style.DialogTheme);
        this.mdismissListener = Listener;
        this.context = context;
        View view = getLayoutInflater().inflate(R.layout.dialog_fc_full_screen_player, null);
        root_view = view.findViewById(R.id.root_view);
        videoPlayerSeekbar = view.findViewById(R.id.fl_seekbar);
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
        root_view.addView(player, lp);

        ll_state_bar.setVisibility(View.VISIBLE);
        ll_title_bar.setVisibility(View.VISIBLE);
        mVideoPlayerManager = player.getVideoPlayerMgr();
        mDuration = mVideoPlayerManager.getDuration();
        tv_title.setText(strTitle);
        startVideoProgressUpdate();
        setCanceledOnTouchOutside(false);
        view.findViewById(R.id.ll_return).setOnClickListener(v -> {
            dismiss();
        });
        view.findViewById(R.id.colse_fullscreen).setOnClickListener(v -> {
            dismiss();
        });
//            iv_play.setTag("ic_play");
        player.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (iv_play.getVisibility() == View.GONE) {
                    showControllerView();
                } else {
                    hideControllerView();
                }
            }
        });
        iv_play.setOnClickListener(v -> {
            if (mVideoPlayerManager.getState() == VideoPlayerState.STATE_PLAYING) {
                mVideoPlayerManager.pause();
                iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_play);
            } else if (mVideoPlayerManager.getState() == VideoPlayerState.STATE_PAUSE) {
                mVideoPlayerManager.play();
                iv_play.setImageResource(R.mipmap.iv_pc_agent_description_video_btn_stop);
                hideControllerView();
            }
        });
        iv_mute.setOnClickListener(v -> {
            if (blnMute) {
                mVideoPlayerManager.setVolume(4);
                iv_mute.setImageResource(R.mipmap.ic_game_share_unmute);
                blnMute = false;
            } else {
                mVideoPlayerManager.setVolume(0);
                iv_mute.setImageResource(R.mipmap.ic_game_share_mute);
                blnMute = true;
            }
        });
        AndroidUtilities.runOnUIThread(() -> ((Activity) context).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT), 1000);
        tv_total_time.setText(String.format("%02d:%02d", mDuration / 1000 / 60, mDuration / 1000 % 60));
//        VideoPlayerManager.getInstance().play();

        videoPlayerSeekbar.setOnTouchListener(this);
        videoPlayerSeekbar.setOnSeekBarChangeListener(this);
//        root_view.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (root_view.getChildAt(0) != null) {
//                    mdismissListener.doDismissCallback();
//                }
//                root_view.removeAllViews();
//                dismiss();
//            }
//        });
    }

    public void changeControllerState() {
        if (iv_play.getVisibility() == View.GONE) {
            showControllerView();
        } else {
            hideControllerView();
        }
    }


    private void showControllerView() {
        ll_title_bar.setVisibility(View.VISIBLE);
        ll_state_bar.setVisibility(View.VISIBLE);
        iv_play.setVisibility(View.VISIBLE);
    }

    private void hideControllerView() {
        ll_title_bar.setVisibility(View.GONE);
        ll_state_bar.setVisibility(View.GONE);
        iv_play.setVisibility(View.GONE);
    }

    public View getView() {
        stopVideoProgressUpdate();
        View view = root_view.getChildAt(0);
        root_view.removeAllViews();
        dismiss();
        return view;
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
        if (mVideoPlayerManager != null) {
            int position = mVideoPlayerManager.getCurrentPosition();
            updateProgress(position);
        }
    };

    @SuppressLint("DefaultLocale")
    private void updateProgress(int position) {
        tv_current_time.setText(Utils.formatVideoTimeLength(position));
        int progress = position * 100 / (mDuration == 0 ? 1 : mDuration);
        videoPlayerSeekbar.setProgress(progress);
    }

    public void dismiss() {
        if (root_view.getChildAt(0) != null) {
            mdismissListener.doDismissCallback();
        }
        root_view.removeAllViews();
        super.dismiss();
    }

    FcFullScreenPlayerDialog.DismissListener mdismissListener;

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return false;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser) {
            int seekToTime = seekBar.getProgress() * mDuration / 100;
            mVideoPlayerManager.seekTo(seekToTime);
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    public interface DismissListener {
        void doDismissCallback();
    }

}
