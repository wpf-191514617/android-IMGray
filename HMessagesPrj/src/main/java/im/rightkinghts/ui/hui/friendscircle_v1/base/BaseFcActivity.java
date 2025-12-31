package im.rightkinghts.ui.hui.friendscircle_v1.base;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcCommonPresenter;
import com.bjz.comm.net.utils.HttpUtils;
import com.gyf.barlibrary.ImmersionBar;
import com.gyf.barlibrary.OnKeyboardListener;
import com.socks.library.KLog;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.VideoEditedInfo;
import im.rightkinghts.ui.PhotoAlbumPickerActivity;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hui.discovery.ActionIntroActivity;
import im.rightkinghts.ui.hui.discovery.NearPersonAndGroupActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.helper.FcDBHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcCommMenuDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;


/**
 * 集成BaseFragment的朋友圈基类
 */

public abstract class BaseFcActivity extends BaseFragment implements BaseFcContract.IFcCommView {
    protected Context mContext;
    //拍照的照片path
    public String currentPicturePath;
    //相册、拍照选择弹框
    private FcCommMenuDialog dialogCommonList;

    //当前用户标志， 多用户系统
    protected int currentAccount = UserConfig.selectedAccount;
    //显示的对话框
    protected Dialog visibleDialog;
    protected ImmersionBar mImmersionBar;
    private FcCommonPresenter mCommPresenter;

    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(getLayoutRes(), null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView.setOnTouchListener((v, event) -> true);
        initView();
        initData();
        convertFontToBold((ViewGroup) fragmentView.getRootView());
        setBackground((ViewGroup) fragmentView.getRootView());
        mCommPresenter = new FcCommonPresenter(this);
        return fragmentView;
    }

//    @Override
//    public void onPause() {
//        super.onPause();
//        if (getFragmentView() != null && getFragmentView().findFocus() != null) {
//            AndroidUtilities.hideKeyboard(getFragmentView().findFocus());
//        }
//    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (mImmersionBar != null) {
            mImmersionBar.destroy();  //在BaseActivity里销毁
        }
        if (mCommPresenter != null) {
            mCommPresenter.unSubscribeTask();
        }
    }

    /**
     * 初始化状态栏
     */
    protected void initImmersionBar() {
        //在BaseActivity里初始化
        //是否是夜间模式
//        boolean isNight = Theme.isCurrentThemeNight() || Theme.getCurrentThemeName().equals(LocaleController.getString("ThemeGraphite", R.string.ThemeGraphite)) || Theme.getCurrentThemeName().equals(LocaleController.getString("ThemeArcticBlue", R.string.ThemeArcticBlue));
        mImmersionBar = ImmersionBar.with((Activity) mContext);
        mImmersionBar.transparentStatusBar()  //透明状态栏，不写默认透明色
                .transparentNavigationBar()  //透明导航栏，不写默认黑色(设置此方法，fullScreen()方法自动为true)
                .transparentBar()             //透明状态栏和导航栏，不写默认状态栏为透明色，导航栏为黑色（设置此方法，fullScreen()方法自动为true）
                .statusBarAlpha(0.3f)  //状态栏透明度，不写默认0.0f
                .navigationBarAlpha(0.4f)  //导航栏透明度，不写默认0.0F
                .barAlpha(0.3f)  //状态栏和导航栏透明度，不写默认0.0f
                .flymeOSStatusBarFontColor(R.color.color_text_black_000000)  //修改flyme OS状态栏字体颜色
                .fullScreen(true)      //有导航栏的情况下，activity全屏显示，也就是activity最下面被导航栏覆盖，不写默认非全屏
//                .hideBar(BarHide.FLAG_HIDE_BAR)  //隐藏状态栏或导航栏或两者，不写默认不隐藏
                .fitsSystemWindows(true)    //解决状态栏和布局重叠问题，任选其一，默认为false，当为true时一定要指定statusBarColor()，不然状态栏为透明色
                .supportActionBar(true) //支持ActionBar使用
                .removeSupportAllView() //移除全部view支持
                .addTag("tag")  //给以上设置的参数打标记
                .getTag("tag")  //根据tag获得沉浸式参数
                .reset()  //重置所以沉浸式参数
                .keyboardEnable(false)  //解决软键盘与底部输入框冲突问题，默认为false
//                .statusBarDarkFont(!isNight)   //状态栏字体是深色，不写默认为亮色
                .setOnKeyboardListener(new OnKeyboardListener() {    //软键盘监听回调
                    @Override
                    public void onKeyboardChange(boolean isPopup, int keyboardHeight) {
//                        LogUtils.e(isPopup);  //isPopup为true，软键盘弹出，为false，软键盘关闭
                    }
                })
                .keyboardMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)  //单独指定软键盘模式
                .init();  //必须调用方可沉浸式
    }

    protected void initActionBar(String title) {
        if (!TextUtils.isEmpty(title)) {
            actionBar.setTitle(title);
            actionBar.setBackButtonImage(R.mipmap.ic_back_white);
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });
        }
    }

    private void convertFontToBold(ViewGroup viewGroup) {
        if (viewGroup != null) {
            int count = viewGroup.getChildCount();
            for (int i = 0; i < count; i++) {
                View view = viewGroup.getChildAt(i);
                if (view instanceof ViewGroup) {
                    convertFontToBold((ViewGroup) view);
                } else {
                    if (mContext.getResources().getString(R.string.Typeface_Bold).equals(view.getTag())) {
                        if (view instanceof TextView) {
                            ((TextView) view).setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                        } else if (view instanceof EditText) {
                            ((EditText) view).setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                        }
                    }
                }
            }
        }
    }

    private void setBackground(ViewGroup viewGroup) {
        int count = viewGroup.getChildCount();
        for (int i = 0; i < count; i++) {
            View view = viewGroup.getChildAt(i);
            Object tag = view.getTag();
            if (tag != null) {
                String key = (String) tag;
                switch (key) {
                    case Theme.key_windowBackgroundWhite:
                        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                        break;
                    case Theme.key_windowBackgroundGray:

                        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                        break;
                    case Theme.key_walletDefaultBackground:

                        view.setBackgroundColor(Theme.getColor(Theme.key_walletDefaultBackground));
                        break;
                }
            }
            if (view instanceof ViewGroup) {
                setBackground((ViewGroup) view);
            }
        }
    }

    protected abstract int getLayoutRes();

    protected abstract void initView();

    protected abstract void initData();

    public BaseFragment getCurrentFragment() {
        return getParentLayout().getCurrentFragment();
    }

    public Dialog showDialog(Dialog dialog) {
        return showDialog(dialog, false, null);
    }

    public Dialog showDialog(Dialog dialog, Dialog.OnDismissListener onDismissListener) {
        return showDialog(dialog, false, onDismissListener);
    }

    public Dialog showDialog(Dialog dialog, boolean allowInTransition, final Dialog.OnDismissListener onDismissListener) {
        //if (dialog == null || parentLayout == null || parentLayout.animationInProgress || parentLayout.startedTracking || !allowInTransition && parentLayout.checkTransitionAnimation()) {
        if (dialog == null || parentLayout == null || !allowInTransition && parentLayout.checkTransitionAnimation()) {
            return null;
        }
        try {
            if (visibleDialog != null) {
                visibleDialog.dismiss();
                visibleDialog = null;
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        try {
            visibleDialog = dialog;
            visibleDialog.setCanceledOnTouchOutside(true);
            visibleDialog.setOnDismissListener(dialog1 -> {
                if (onDismissListener != null) {
                    onDismissListener.onDismiss(dialog1);
                }
                onDialogDismiss(visibleDialog);
                visibleDialog = null;
            });
            visibleDialog.show();
            return visibleDialog;
        } catch (Exception e) {
            FileLog.e(e);
        }
        return null;
    }

    public void dismissCurrentDialog() {
        if (visibleDialog == null) {
            return;
        }
        try {
            visibleDialog.dismiss();
            visibleDialog = null;
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    protected void onDialogDismiss(Dialog dialog) {

    }

    public Dialog getVisibleDialog() {
        return visibleDialog;
    }

    /**
     * 切换背景 选择弹窗
     */
    protected void showResetFcBgDialog() {
        if (getParentActivity() != null) {
            if (dialogCommonList == null) {
                List<String> list = new ArrayList<>();
                list.add("从手机相册选择");
                list.add("拍一张");
                dialogCommonList = new FcCommMenuDialog(getParentActivity(), list, null, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText), new FcCommMenuDialog.RecyclerviewItemClickCallBack() {
                    @Override
                    public void onRecyclerviewItemClick(int position) {
                        if (position == 0) {
                            openGallery();
                        } else if (position == 1) {
                            openCamera();
                        }
                    }
                }, FcCommMenuDialog.STYLE_TRANS);
                dialogCommonList.setTitle(LocaleController.getString("fc_change_bg", R.string.fc_change_bg), 0xFF8B8D99, 15);
            }
            if (dialogCommonList.isShowing()) {
                dialogCommonList.dismiss();
            } else {
                dialogCommonList.show();

            }
        }
    }

    /**
     * 相册选择
     */
    public void openGallery() {
        //获取权限
        if (Build.VERSION.SDK_INT >= 23 && getParentActivity() != null) {
            if (getParentActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                getParentActivity().requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 4);
                return;
            }
        }
        //选择相册
        PhotoAlbumPickerActivity fragment = new PhotoAlbumPickerActivity(1, false, false, null, true);//, new PhotoPickerActivity.FCPhotoPickerActivityDelegate() {
        fragment.setDelegate(new PhotoAlbumPickerActivity.PhotoAlbumPickerActivityDelegate() {
            @Override
            public void didSelectPhotos(ArrayList<SendMessagesHelper.SendingMediaInfo> photos, boolean notify, int scheduleDate, boolean blnOriginalImg) {
                if (photos.get(0) != null) {
                    KLog.d("-------相册的背景图-" + photos.get(0).path);
                    didSelectOnePhoto(photos.get(0).path);
                }
            }

            @Override
            public void startPhotoSelectActivity() {

            }
        });
        presentFragment(fragment);
    }

    /**
     * 打开相机
     */
    public void openCamera() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 23 && getParentActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                getParentActivity().requestPermissions(new String[]{Manifest.permission.CAMERA}, 19);
                return;
            }
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File image = AndroidUtilities.generatePicturePath();
            if (image != null) {
                if (Build.VERSION.SDK_INT >= 24) {
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(getParentActivity(), BuildConfig.APPLICATION_ID + ".provider", image));
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } else {
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(image));
                }
                currentPicturePath = image.getAbsolutePath();
            }
            startActivityForResult(takePictureIntent, 133);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 133) {
                PhotoViewer.getInstance().setParentActivity(getParentActivity());
                int orientation = 0;
                try {
                    ExifInterface ei = new ExifInterface(currentPicturePath);
                    int exif = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    switch (exif) {
                        case ExifInterface.ORIENTATION_ROTATE_90:
                            orientation = 90;
                            break;
                        case ExifInterface.ORIENTATION_ROTATE_180:
                            orientation = 180;
                            break;
                        case ExifInterface.ORIENTATION_ROTATE_270:
                            orientation = 270;
                            break;
                    }
                } catch (Exception e) {
                    FileLog.e(e);
                }
                final ArrayList<Object> arrayList = new ArrayList<>();
                arrayList.add(new MediaController.PhotoEntry(0, 0, 0, currentPicturePath, orientation, false));
                PhotoViewer.getInstance().setIsFcCrop(true);

                PhotoViewer.getInstance().openPhotoForSelect(arrayList, 0, PhotoViewer.SELECT_TYPE_AVATAR, new PhotoViewer.EmptyPhotoViewerProvider() {
                    @Override
                    public void sendButtonPressed(int index, VideoEditedInfo videoEditedInfo, boolean notify, int scheduleDate) {
                        String path = null;
                        MediaController.PhotoEntry photoEntry = (MediaController.PhotoEntry) arrayList.get(0);
                        if (photoEntry.imagePath != null) {
                            path = photoEntry.imagePath;
                        } else if (photoEntry.path != null) {
                            path = photoEntry.path;
                        }

                        KLog.d("-------拍照的背景图-" + path);
                        didSelectOnePhoto(path);
                    }

                    @Override
                    public boolean allowCaption() {
                        return false;
                    }

                    @Override
                    public boolean canScrollAway() {
                        return false;
                    }
                }, null);

                AndroidUtilities.addMediaToGallery(currentPicturePath);
                currentPicturePath = null;
            }
        }
    }

    /**
     * 选择照片后
     *
     * @param photosPath
     */
    protected void didSelectOnePhoto(String photosPath) {
    }

    @Override
    public void getUploadUrlFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_fail_to_get_ip_location", R.string.friendscircle_fail_to_get_ip_location) : msg);
    }

    /**
     * 上传单张图片
     * 当listener传null时，重写onUploadFileSucc 和 onUploadFileError方法也可获取回调
     *
     * @param path
     */
    protected void uploadFile(String path, DataListener<BResponse<FcMediaResponseBean>> listener) {
        if (!TextUtils.isEmpty(path)) {
            File file = new File(path);
            if (file.exists()) {
                mCommPresenter.uploadFile(file, listener);
            }
        }
    }

    @Override
    public void onUploadFileSucc(FcMediaResponseBean data, String msg) {
    }

    @Override
    public void onUploadFileError(String msg) {
    }

    /**
     * 保存文件到本地
     *
     * @param path
     */
    protected void downloadFileToLocal(String path) {
        String tips = LocaleController.getString(R.string.save_pic);
        String suffix = ".jpg";
        if (!TextUtils.isEmpty(path)) {
            if (path.toLowerCase().endsWith(".mp4")) {
                tips = LocaleController.getString(R.string.save_video);
                suffix = ".mp4";
            } else if (path.toLowerCase().endsWith(".gif")) {
                tips = LocaleController.getString(R.string.save_pic);
                suffix = ".gif";
            } else {
                tips = LocaleController.getString(R.string.save_pic);
                suffix = ".jpg";
            }
        }
        List<String> list = new ArrayList<>();

        list.add(tips);
        String finalSuffix = suffix;
        FcCommMenuDialog dialogCommonList = new FcCommMenuDialog(getParentActivity(), list, null, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText), new FcCommMenuDialog.RecyclerviewItemClickCallBack() {
            @Override
            public void onRecyclerviewItemClick(int position) {
                if (position == 0) {
                    mCommPresenter.downloadFile(HttpUtils.getInstance().getDownloadFileUrl() + path, AndroidUtilities.getAlbumDir(false).getAbsolutePath(), TimeUtils.getCurrentTime() + finalSuffix);
                }
            }
        }, FcCommMenuDialog.STYLE_TRANS);
        dialogCommonList.show();
    }

    @Override
    public void onDownloadFileSucc(File file) {
        AndroidUtilities.addMediaToGallery(Uri.fromFile(file));
        FcToastUtils.show(LocaleController.getString(R.string.save_album_success));

    }

    @Override
    public void onDownloadFileError(String msg) {
        FcToastUtils.show(LocaleController.getString(R.string.save_album_error));
    }

    @Override
    public void onError(String msg) {
    }


    /**
     * 保存新发布朋友圈到本地
     *
     * @param t
     * @param <T>
     */
    protected <T> void saveNewFcToLocal(T t) {
        FcDBHelper.getInstance().insert(t);
    }

    /**
     * 更新本地关注
     */
    protected <T> void updateLocalFollowStatus(Class<T> cla, long createBy, boolean isFollow) {
        FcDBHelper.getInstance().updateItemFollowStatus(cla, createBy, isFollow);
    }

    /**
     * 更新单条私密或者公开(操作自己的)
     *
     * @param forumID
     * @param permission
     */
    protected <T> void updateLocalItemPermissionStatus(Class<T> cla, long forumID, int permission) {
        FcDBHelper.getInstance().updateItemPermissionStatus(cla, forumID, permission);
    }

    /**
     * 根据id删除本地数据库
     *
     * @param forumId
     */
    protected <T> void deleteLocalItemById(Class<T> cla, long forumId) {
        FcDBHelper.getInstance().deleteItemById(cla, forumId);
    }

    /**
     * 根据id删除本地数据库
     *
     * @param userId
     */
    protected <T> void deleteLocalItemByUserId(Class<T> cla, long userId) {
        FcDBHelper.getInstance().deleteItemByUserId(cla, userId);
    }

    /**
     * 更新本地点赞的状态
     */
    protected <T> void updateLocalItemLikeStatus(Class<T> cla, long forumId, boolean isLike, int ThumbUp) {
        FcDBHelper.getInstance().updateItemLikeStatus(cla, forumId, isLike, ThumbUp);
    }

    /**
     * 更新本地回复
     */
    protected <T> void updateLocalReplyStatus(Class<T> cla, long forumID, FcReplyBean mFcReplyBean) {
        KLog.d("------------------添加" + forumID);
        FcDBHelper.getInstance().updateItemReply(cla, forumID, mFcReplyBean);
    }

    /**
     * 删除本地回复
     *
     * @param forumID
     * @param commentID
     */
    protected <T> void deleteLocalReply(Class<T> cla, long forumID, long commentID, int commentCount) {
        FcDBHelper.getInstance().deleteReply(cla, forumID, commentID, commentCount);
    }


    public void goToNearBy() {
        if (Build.VERSION.SDK_INT >= 23) {
            Activity activity = getParentActivity();
            if (activity != null) {
                if (activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_NEARBY_LOCATION_ACCESS));
                    return;
                }
            }
        }
        boolean enabled = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            LocationManager lm = (LocationManager) ApplicationLoader.applicationContext.getSystemService(Context.LOCATION_SERVICE);
            enabled = lm.isLocationEnabled();
        } else if (Build.VERSION.SDK_INT >= 19) {
            try {
                int mode = Settings.Secure.getInt(ApplicationLoader.applicationContext.getContentResolver(), Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF);
                enabled = (mode != Settings.Secure.LOCATION_MODE_OFF);
            } catch (Throwable e) {
                FileLog.e(e);
            }
        }
        if (!enabled) {
            presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_NEARBY_LOCATION_ENABLED));
            return;
        }
        //presentFragment(new PeopleNearbyActivity());
        presentFragment(new NearPersonAndGroupActivity());
    }
}
