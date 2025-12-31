package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bjz.comm.net.bean.UrlInfoBean;
import com.preview.photoview.PhotoView;

import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.OnPreviewClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.OnPreviewLongClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.BackPressedMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.DurationMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.Message;
import im.rightkinghts.ui.hui.friendscircle_v1.player.message.UIStateMessage;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.VideoPlayerState;
import im.rightkinghts.ui.hviews.dialogs.Util;


/**
 * 相册预览详情
 */
public class AlbumPreviewFragment extends BaseFmts implements Observer {

    private Context mContext;
    private ScheduledExecutorService mService;
    private ScheduledFuture<?> mSchedule;
    private Handler mHandler;
    private long mDelayShowProgressTime = 100;
//    private Integer mProgressColor;
//    private Drawable mProgressDrawable;

    private FrameLayout mRoot;
    private FrameLayout mVideoContainer;
    private PhotoView mPhotoView;
    private ProgressBar mLoading;
    private String mImgUrl;
    private String mVideoUrl;
    private int urlType = TYPE_IMG;//0:相片  1：视频
    private static final int TYPE_IMG = 0;
    private static final int TYPE_VIDEO = 1;
    private int hashCode = 0;
    private TextureView textureView;
    private OnPreviewLongClickListener mOnPreviewLongClickListener;
    private OnPreviewClickListener mOnPreviewClickListener;
    private UrlInfoBean urlInfoBean;
    private int currentIndex = -1;
    private boolean isResume = false;


    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mContext = context;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            initData();
        }
    }

    private void initData() {
        mService = Executors.newScheduledThreadPool(1);
        mHandler = new Handler();
    }

    @SuppressLint("InflateParams")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            fragmentView = inflater.inflate(R.layout.fragment_album_preview, null);
            mRoot = fragmentView.findViewById(R.id.root);
            mRoot.setFocusableInTouchMode(true);
            mRoot.requestFocus();

            mVideoContainer = fragmentView.findViewById(R.id.tv_video_container);
            mPhotoView = fragmentView.findViewById(R.id.photoView);
            mLoading = fragmentView.findViewById(R.id.loading);

            initListener();
            onLoadData();
        }
        return fragmentView;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
//        Utils.log("detached from window, view hash:" + mViewHash);
        VideoPlayerManager.getInstance().removeObserver(this);
        if (urlType == TYPE_VIDEO && VideoPlayerManager.getInstance().isViewPlaying(hashCode)) {
            VideoPlayerManager.getInstance().stop();
        }
        hashCode = 0;
        textureView = null;
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        onVisible();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isFirstTimeInThisPage() && !isResume && isFragmentVisible()) {
            isResume = true;
            onVisible();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (!isFirstTimeInThisPage() && isResume && isFragmentVisible()) {
            isResume = false;
            onInvisible();
        }
    }

    @Override
    protected void onVisible() {
        super.onVisible();
        if (urlType == TYPE_VIDEO) {
            if (textureView == null || hashCode == 0) {
                textureView = createTextureView();
                hashCode = textureView.hashCode();
                ViewGroup.LayoutParams layoutParams = textureView.getLayoutParams();
                int mVideoHeight = layoutParams.height;
                if (urlInfoBean != null) {
                    float ratio = (float) (urlInfoBean.getVideoWidth() / urlInfoBean.getVideoHeight());
                    int screenWidth = Util.getScreenWidth(getParentActivity());
                    if (ratio > 1) {
                        mVideoHeight = (int) (screenWidth / ratio);
                    }
                }
                layoutParams.height = mVideoHeight;
                if (mVideoContainer != null) {
                    mVideoContainer.addView(textureView, layoutParams);
                }
            }

            if (!VideoPlayerManager.getInstance().isViewPlaying(hashCode)) {
                //存在正在播放的视频，先将上一个视频停止播放，再继续下一个视频的操作
                VideoPlayerManager.getInstance().stopWithKeepView();
                if (!TextUtils.isEmpty(mVideoUrl)) {
                    VideoPlayerManager.getInstance().start(mVideoUrl, hashCode);
                    VideoPlayerManager.getInstance().setTextureView(textureView);
                }
            } else {
                VideoPlayerManager.getInstance().resume();
            }

            if (mPhotoView != null) {
                mPhotoView.setVisibility(View.GONE);
            }
        } else {
            //存在正在播放的视频，先将上一个视频停止播放，再继续下一个视频的操作
            VideoPlayerManager.getInstance().stopWithKeepView();
        }
    }

    @Override
    protected void onInvisible() {
        super.onInvisible();
        if (mPhotoView != null) {
            mPhotoView.setScale(1.0f);
        }
        getParentActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (urlType == TYPE_VIDEO) {
            if (mPhotoView != null) {
                mPhotoView.setVisibility(View.VISIBLE);
            }
            if (VideoPlayerManager.getInstance().isViewPlaying(hashCode)) {
                //存在正在播放的视频，先将上一个视频停止播放，再继续下一个视频的操作
                VideoPlayerManager.getInstance().stopWithKeepView();
            }
        }
    }

    private void initListener() {
        mVideoContainer.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (mOnPreviewLongClickListener != null) {
                    mOnPreviewLongClickListener.onLongClick(urlInfoBean, currentIndex);
                }
                return false;
            }
        });
        mPhotoView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (mOnPreviewLongClickListener != null) {
                    mOnPreviewLongClickListener.onLongClick(urlInfoBean, currentIndex);
                }
                return true;
            }
        });
        mVideoContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mOnPreviewClickListener != null) {
                    mOnPreviewClickListener.onClick();
                }
            }
        });
        mPhotoView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mOnPreviewClickListener != null) {
                    mOnPreviewClickListener.onClick();
                }
            }
        });
    }

    private void onLoadData() {
        if (!TextUtils.isEmpty(mImgUrl)) {
            if (urlType == TYPE_VIDEO) {
                mVideoContainer.setVisibility(View.VISIBLE);
//                Utils.log("attached to window, view hash:" + mViewHash);
                VideoPlayerManager.getInstance().addObserver(this);
            } else {
                mVideoContainer.setVisibility(View.GONE);
            }
            GlideUtils.getInstance().loadNOCentercrop(mImgUrl, mContext, mPhotoView, 0);
            if (urlType == TYPE_IMG) {
                checkLoadResult();
            }
        }
    }

    private void checkLoadResult() {
        // 循环查看是否添加上了图片
        if (mDelayShowProgressTime < 0) {
            mLoading.setVisibility(View.GONE);
            return;
        }
//        if (mProgressDrawable != null) {
//            mLoading.setIndeterminateDrawable(mProgressDrawable);
//        }
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && mProgressColor != null) {
//            mLoading.setIndeterminateTintList(ColorStateList.valueOf(mProgressColor));
//        }
        mLoading.setVisibility(mDelayShowProgressTime == 0 ? View.VISIBLE : View.GONE);
        mSchedule = mService.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                if (mPhotoView.getDrawable() != null) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            mLoading.setVisibility(View.GONE);
                        }
                    });
                    mSchedule.cancel(true);
                } else if (mLoading.getVisibility() == View.GONE) {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            mLoading.setVisibility(View.VISIBLE);
                        }
                    });
                }
            }
        }, mDelayShowProgressTime == 0 ? 100 : mDelayShowProgressTime, 100, TimeUnit.MILLISECONDS);
    }

    public void setData(UrlInfoBean urlInfoBean, int currentIndex) {
        if (urlInfoBean != null) {
            this.urlInfoBean = urlInfoBean;
            this.currentIndex = currentIndex;
            mImgUrl = urlInfoBean.getURLType() == 2 ? urlInfoBean.getThum() : urlInfoBean.getURL();
            mVideoUrl = urlInfoBean.getURL();
            urlType = urlInfoBean.getURLType() == 2 ? TYPE_VIDEO : TYPE_IMG;
        }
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

    public void setOnLongClickListener(OnPreviewLongClickListener onPreviewLongClickListener) {
        mOnPreviewLongClickListener = onPreviewLongClickListener;
    }

    public void setOnPreviewClickListener(OnPreviewClickListener onPreviewClickListener) {
        this.mOnPreviewClickListener = onPreviewClickListener;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (getContext() == null) {
            return;
        }
        if (!(arg instanceof Message)) {
            return;
        }
        if (hashCode != ((Message) arg).getHash() ||
                !mVideoUrl.equals(((Message) arg).getVideoUrl())) {
            return;
        }

        if (arg instanceof DurationMessage) {
            return;
        }

        if (arg instanceof BackPressedMessage) {
            return;
        }

        if (!(arg instanceof UIStateMessage)) {
            return;
        }
        ((Activity) getContext()).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                onChangeUIState(((UIStateMessage) arg).getState());
            }
        });
    }

    public void onChangeUIState(int state) {
        switch (state) {
            case VideoPlayerState.STATE_NORMAL:
            case VideoPlayerState.STATE_PLAYING:
            case VideoPlayerState.STATE_PAUSE:
            case VideoPlayerState.STATE_AUTO_COMPLETE:
                mLoading.setVisibility(View.GONE);
                break;
            case VideoPlayerState.STATE_ERROR:
            case VideoPlayerState.STATE_LOADING:
                mLoading.setVisibility(View.VISIBLE);
                break;
            default:
                throw new IllegalStateException("Illegal Play State:" + state);
        }
    }
}
