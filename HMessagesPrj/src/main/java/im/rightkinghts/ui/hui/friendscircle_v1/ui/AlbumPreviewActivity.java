package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;

import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.UrlInfoBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcCommonPresenter;
import com.bjz.comm.net.utils.JsonCreateUtils;
import com.bjz.comm.net.utils.RxHelper;
import com.preview.BaseFragmentPagerAdapter;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.OnPreviewClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.OnPreviewLongClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcCommMenuDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import io.reactivex.Observable;
import io.reactivex.functions.Consumer;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import okhttp3.RequestBody;

/**
 * 相册图片视频预览列表
 */
public class AlbumPreviewActivity extends CommFcActivity implements BaseFcContract.IFcCommView {
    private ViewPager mVpContent;
    private FragmentManager fragmentManager;
    private MyFragmentPagerAdapter mAdapter;
    private List<UrlInfoBean> urlInfoBeanList = new ArrayList<>();
    private int currentIndex = 0;
    private LinearLayout ll_title;
    private TextView tv_title;
    private FcCommonPresenter mFcCommonPresenter;
    private static final String TAG = AlbumPreviewActivity.class.getSimpleName();
    private AlertDialog progressDialog;


    public AlbumPreviewActivity(List<UrlInfoBean> urlInfoBeanList, int currentIndex) {
        if (urlInfoBeanList != null && urlInfoBeanList.size() > 0) {
            this.currentIndex = currentIndex;
            this.urlInfoBeanList.clear();
            this.urlInfoBeanList.addAll(urlInfoBeanList);
        }
    }

    public interface OnDeleteDelegate {
        void onDelete(long forumID, int position);
    }

    private OnDeleteDelegate mOnDeleteDelegate;

    public void setOnDeleteDelegate(OnDeleteDelegate onDeleteDelegate) {
        this.mOnDeleteDelegate = onDeleteDelegate;
    }

    @Override
    public boolean onFragmentCreate() {
        mFcCommonPresenter = new FcCommonPresenter(this);
        return super.onFragmentCreate();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_albums_preview;
    }

    @Override
    protected void initView() {
        actionBar.setVisibility(View.GONE);
        FrameLayout mRootView = fragmentView.findViewById(R.id.root_view);
        ll_title = fragmentView.findViewById(R.id.ll_title);
        tv_title = fragmentView.findViewById(R.id.tv_title);
        fragmentView.findViewById(R.id.iv_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mRootView.removeView(mVpContent);
                mVpContent = null;
                ViewParent parent = mRootView.getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).removeView(mRootView);
                }
                finishFragment();
            }
        });

        mVpContent = (ViewPager) fragmentView.findViewById(R.id.vp_preview_fragment);

        fragmentManager = getParentActivity().getSupportFragmentManager();
        mVpContent.setId(mVpContent.hashCode());
        mAdapter = new MyFragmentPagerAdapter(fragmentManager, urlInfoBeanList.size());
        mAdapter.setOnUpdateFragmentDataListener(new MyFragmentPagerAdapter.OnUpdateFragmentDataListener() {
            @Override
            public void onUpdate(AlbumPreviewFragment fragment, int position) {
                fragment.setData(urlInfoBeanList.get(position), position);
                fragment.setOnLongClickListener(new OnPreviewLongClickListener() {
                    @Override
                    public void onLongClick(UrlInfoBean urlInfoBean, int position) {
                        showMenuDialog(urlInfoBean, position);
                    }
                });
                fragment.setOnPreviewClickListener(new OnPreviewClickListener() {
                    @Override
                    public void onClick() {
                        controlTitleVisible();
                    }
                });

            }
        });

        mVpContent.setAdapter(mAdapter);
        mVpContent.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onPageSelected(int position) {
                if (urlInfoBeanList != null && position < urlInfoBeanList.size() && tv_title != null) {
                    UrlInfoBean bean = urlInfoBeanList.get(position);
                    if (bean != null) {
                        long createTime = bean.getCreateTime();
                        if (createTime > 0) {
                            tv_title.setText(TimeUtils.fcFormat2Date(createTime));
                        }
                    }
                }
                currentIndex = position;
            }

            @Override
            public void onPageScrollStateChanged(int position) {

            }
        });
        if (currentIndex == 0 && urlInfoBeanList != null && currentIndex < urlInfoBeanList.size()) {
            UrlInfoBean bean = urlInfoBeanList.get(currentIndex);
            if (bean != null) {
                long createTime = bean.getCreateTime();
                if (createTime > 0) {
                    tv_title.setText(TimeUtils.fcFormat2Date(createTime));
                }
            }
        }
    }

    @Override
    protected void initData() {
        mVpContent.setCurrentItem(currentIndex);
    }

    /**
     * 弹出菜单选项dialog
     *
     * @param urlInfoBean
     * @param clickPosition
     */
    protected void showMenuDialog(UrlInfoBean urlInfoBean, int clickPosition) {
        int urlType = urlInfoBean.getURLType();//2：视频  1：图片
        String tips = LocaleController.getString("save_pic", R.string.save_pic);
        String suffix = ".jpg";
        if (urlType == 1) {
            tips = LocaleController.getString("save_pic", R.string.save_pic);
            suffix = ".jpg";
        } else if (urlType == 2) {
            tips = LocaleController.getString("save_video", R.string.save_video);
            suffix = ".mp4";
        } else if (urlType == 3) {
            tips = LocaleController.getString("save_pic", R.string.save_pic);
            suffix = ".gif";
        }

        List<String> list = new ArrayList<>();
        list.add(tips);
        list.add(LocaleController.getString("Delete", R.string.Delete));
        int[] colors = {Theme.getColor(Theme.key_dialogTextBlack), ContextCompat.getColor(mContext, R.color.color_item_menu_red_f74c31)};
        String finalSuffix = suffix;
        FcCommMenuDialog dialogCommonList = new FcCommMenuDialog(getParentActivity(), list, null, colors, new FcCommMenuDialog.RecyclerviewItemClickCallBack() {
            @Override
            public void onRecyclerviewItemClick(int position) {
                if (position == 0) {//保存
                    showProgress();
                    mFcCommonPresenter.downloadFile(urlInfoBean.getURL(), AndroidUtilities.getAlbumDir(false).getAbsolutePath(), TimeUtils.getCurrentTime() + finalSuffix);
                } else if (position == 1) {//删除
                    showDeleteDialog(urlInfoBean, clickPosition);
                }
            }
        }, DialogCommonList.STYLE_TRANS);
        dialogCommonList.show();
    }


    /**
     * 判断视频还是图片并显示删除dialog
     *
     * @param urlInfoBean
     * @param position
     */
    private void showDeleteDialog(UrlInfoBean urlInfoBean, int position) {
        if (urlInfoBean != null) {
            long forumID = urlInfoBean.getForumID();
            int urlType = urlInfoBean.getURLType();
            boolean hasSameGroup = false;
            ArrayList<UrlInfoBean> deleteList = new ArrayList<>();
            if (urlType == 1) {//当删除照片时
                for (UrlInfoBean bean : urlInfoBeanList) {
                    if (bean != null && bean.getForumID() == forumID) {
                        deleteList.add(bean);
                    }
                }
            }
            if (deleteList.size() > 1) {
                hasSameGroup = true;
            }
            FcDialogUtil.showDeleteAlbumItemDialog(this, urlType, hasSameGroup, dialog -> {
                doDeleteFc(forumID, deleteList, position);
            }, null);
        }
    }

    /**
     * 删除图片所在朋友圈
     *
     * @param forumID
     */
    private void doDeleteFc(long forumID, ArrayList<UrlInfoBean> deleteList, int position) {
        showProgress();
        RequestBody requestBody = JsonCreateUtils.build().addParam("ForumID", forumID).getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doDeleteItem(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, new Consumer<BResponseNoData>() {
            @Override
            public void accept(BResponseNoData responseNoData) throws Exception {
                hideProgress();
                if (responseNoData != null) {
                    if (responseNoData.isState()) {
                        if (deleteList != null && deleteList.size() > 0) {
                            Iterator<UrlInfoBean> iterator = urlInfoBeanList.iterator();
                            while (iterator.hasNext()) {
                                UrlInfoBean next = iterator.next();
                                if (next.getForumID() == forumID) {
                                    iterator.remove();
                                }
                            }
                            mAdapter.setData(urlInfoBeanList.size());
                            if (mOnDeleteDelegate != null) {
                                mOnDeleteDelegate.onDelete(forumID, position);
                            }
                            if (urlInfoBeanList.size() == 0) {//退出预览
                                finishFragment();
                            }
                        } else {
                            urlInfoBeanList.remove(position);
                            mAdapter.setData(urlInfoBeanList.size());
                            if (mOnDeleteDelegate != null) {
                                mOnDeleteDelegate.onDelete(forumID, position);
                            }
                            if (urlInfoBeanList.size() == 0) {//退出预览
                                finishFragment();
                            }
                        }
                    }
//                    FcToastUtils.show(R.string.deleted_succ);
                    showTipsDialog(LocaleController.getString(R.string.deleted_succ));
                } else {
                    FcToastUtils.show(R.string.deleted_fail);

                }

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                hideProgress();
                FcToastUtils.show(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }


    /**
     * 控制title的显示
     */
    private void controlTitleVisible() {
        if (ll_title != null) {
            if (ll_title.getVisibility() == View.VISIBLE) {
                hideTitle();
            } else {
                showTitle();
            }
        }
    }

    public void hideTitle() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(ll_title, "translationY", 0, -ActionBar.getCurrentActionBarHeight());
        animator.setDuration(300);
        animator.start();
        ll_title.setVisibility(View.GONE);
    }

    public void showTitle() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(ll_title, "translationY", -ActionBar.getCurrentActionBarHeight(), 0);
        animator.setDuration(300);
        animator.start();
        ll_title.setVisibility(View.VISIBLE);
    }

    private void showProgress() {
        if (progressDialog == null) {
            progressDialog = new AlertDialog(getParentActivity(), 3);
        }
        if (!progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void hideProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (urlInfoBeanList != null) {
            urlInfoBeanList.clear();
            urlInfoBeanList = null;
        }
        VideoPlayerManager.getInstance().release();
        if (mFcCommonPresenter != null) {
            mFcCommonPresenter.unSubscribeTask();
        }
    }

    @Override
    public void onDownloadFileSucc(File file) {
        hideProgress();
        AndroidUtilities.addMediaToGallery(Uri.fromFile(file));
        showTipsDialog(LocaleController.getString(R.string.save_album_success));
    }

    /**
     * 操作成功提示窗
     *
     * @param content
     */
    private void showTipsDialog(String content) {
        if (TextUtils.isEmpty(content)) {
            return;
        }
        try {
            WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
            WindowManager.LayoutParams para = new WindowManager.LayoutParams();
            para.height = AndroidUtilities.dp(133);
            para.width = AndroidUtilities.dp(133);
            para.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            para.format = PixelFormat.TRANSPARENT;
            para.type = WindowManager.LayoutParams.TYPE_TOAST;
            para.gravity = Gravity.CENTER;

            FrameLayout rootView = new FrameLayout(mContext);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(GradientDrawable.RECTANGLE);
            gradientDrawable.setCornerRadius(11f);
            gradientDrawable.setColor(Color.parseColor("#8C000000"));
            rootView.setBackground(gradientDrawable);

            TextView tv_tips = new TextView(mContext);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            layoutParams.gravity = Gravity.CENTER;
            tv_tips.setLayoutParams(layoutParams);
            tv_tips.setGravity(Gravity.CENTER);
            tv_tips.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tv_tips.setTextColor(Color.WHITE);
            tv_tips.setTextSize(16);
            tv_tips.setText(content);
            Drawable drawable = mContext.getResources().getDrawable(R.mipmap.ic_album_tips_success);
            drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
            tv_tips.setCompoundDrawables(null, drawable, null, null);
            tv_tips.setCompoundDrawablePadding(AndroidUtilities.dp(20));
            rootView.addView(tv_tips);

            wm.addView(rootView, para);
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    wm.removeView(rootView);
                }
            }, 1800);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onDownloadFileError(String msg) {
        hideProgress();
        FcToastUtils.show(LocaleController.getString(R.string.save_album_error));
    }

    @Override
    public void onError(String msg) {

    }

    private static class MyFragmentPagerAdapter extends BaseFragmentPagerAdapter {
        private int size;
        private OnUpdateFragmentDataListener mOnUpdateFragmentDataListener;

        public MyFragmentPagerAdapter(FragmentManager fm, int size) {
            super(fm);
            this.size = size;
        }

        @Override
        public Fragment getItem(int position) {
            AlbumPreviewFragment fragment = new AlbumPreviewFragment();
            return fragment;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            Object item = super.instantiateItem(container, position);
            if (item instanceof AlbumPreviewFragment) {
                if (mOnUpdateFragmentDataListener != null) {
                    mOnUpdateFragmentDataListener.onUpdate((AlbumPreviewFragment) item, position);
                }
            }
            return item;
        }

        @Override
        public boolean dataIsChange(Object object) {
            return true;
        }

        @Override
        public int getCount() {
            return size;
        }

        public void setOnUpdateFragmentDataListener(OnUpdateFragmentDataListener onUpdateFragmentDataListener) {
            mOnUpdateFragmentDataListener = onUpdateFragmentDataListener;
        }

        public void setData(int size) {
            this.size = size;
            notifyDataSetChanged();
        }

        public interface OnUpdateFragmentDataListener {
            void onUpdate(AlbumPreviewFragment fragment, int position);
        }
    }
}
