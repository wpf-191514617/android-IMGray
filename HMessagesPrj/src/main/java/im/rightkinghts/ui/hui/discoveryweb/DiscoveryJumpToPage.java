package im.rightkinghts.ui.hui.discoveryweb;

import android.animation.AnimatorSet;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.animation.RotateAnimation;
import android.webkit.DownloadListener;
import android.webkit.GeolocationPermissions;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.dragView.DragCallBack;
import im.rightkinghts.ui.hviews.dragView.DragHelperFrameLayout;

/**
 * Copyright (C), 2020
 *
 * @author:
 * @last-modifier:
 * @version: 1.0
 * @create-date: 2020/6/2 19:56
 * @last-modify-date: 2020/6/2 19:56
 * @description: 发现页点击跳转页
 */
public class DiscoveryJumpToPage extends BaseFragment implements View.OnClickListener {

    private static final int REQUEST_CODE_LOCATION = 99;
    private static final int REQUEST_CODE_FILE = 67;


    @SuppressLint("StaticFieldLeak")
    private static volatile DiscoveryJumpToPage Instance;


    public static boolean checkCanToPausedPlayGamePage() {
        return Instance != null;
    }

    public static DiscoveryJumpToPage toPage(String title, String url) {
        Instance = new DiscoveryJumpToPage();
        if (BuildVars.ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX) {
            Instance.title = title;
        }
        Bundle args = new Bundle();
        args.putString("title", title);
        args.putString("url", url);
        Instance.setArguments(args);
        return Instance;
    }

    public static DiscoveryJumpToPage toPausedPlayGamePage() {
        if (Instance == null) {
            throw new IllegalArgumentException("The static PlayGameActivity is null, please check it.");
        }
        return Instance;
    }

    /**
     * 收起游戏
     */
    public static void hideGameWebView(BaseFragment currentPage) {
        if (Instance == null) return;
        if (Instance.webView != null) {
//            Instance.webView.setLayerType(View.LAYER_TYPE_NONE, null);
            try {
                ViewParent parent = Instance.webView.getParent();
                if (parent != null) {
                    ((FrameLayout) parent).removeView(Instance.webView);
                }
                Instance.webView.setWebViewClient(null);
                Instance.webView.setWebChromeClient(null);
                Instance.webView.stopLoading();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.folderWebView);
        if (currentPage != null && !currentPage.isFinishing()) {
            currentPage.finishFragment();
        }
    }

    /**
     * 关闭游戏
     */
    public static void destroyGameWebView() {
        if (Instance == null) return;
        if (Instance.webView != null) {
            Instance.webView.setLayerType(View.LAYER_TYPE_NONE, null);
            try {
                ViewParent parent = Instance.webView.getParent();
                if (parent != null) {
                    ((FrameLayout) parent).removeView(Instance.webView);
                }
                Instance.webView.stopLoading();
                Instance.webView.loadUrl("about:blank");
                Instance.webView.setWebViewClient(null);
                Instance.webView.setWebChromeClient(null);
                Instance.webView.destroy();
                Instance.webView = null;
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        if (!BuildVars.ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX) {
            Instance = null;
        }
    }

    public static String getTitle() {
        if (Instance != null) {
            return Instance.title;
        }
        return "";
    }


    private volatile WebView webView;
    private volatile boolean needToDestroyWebView, viewIsInit, webViewIsInit;

    private DragHelperFrameLayout dragHelperFrameLayout;
    private DragHelperFrameLayout dhfMenu;
    private View containerGuideRoot, containerMenu;
    private FrameLayout webViewContainer;
    private ImageView ivShowMenuDialog, ivClose;
    private RadialProgressView progressView;

    private WebClient webClient;
    private ChromeClient chromeClient;
    private List<String> mUrlList;
    //参数
    private String title;
    private String url;
    private AnimatorSet mAnimatorSet;
    private RotateAnimation mRefreshAnimation;
    private ImageView imgRefresh;

    private FrameLayout video_view;
    private WebChromeClient.CustomViewCallback mCustomViewCallback;
    private View mCustomView;;


    private DiscoveryJumpToPage() {
        super();
    }

    @Override
    public boolean onFragmentCreate() {
        if (getArguments() != null) {
            title = getArguments().getString("title");
            url = getArguments().getString("url");
        }
        if (TextUtils.isEmpty(url)) {
            return false;
        }
        return super.onFragmentCreate();
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        dragHelperFrameLayout = (DragHelperFrameLayout) LayoutInflater.from(context).inflate(R.layout.activity_discovery_jump_to_page, null, false);
        fragmentView = dragHelperFrameLayout;
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
        initView(context);
        initWebView(false);
        if (containerGuideRoot != null) {
            if (checkShowGuide()) {
                containerGuideRoot.setVisibility(checkShowGuide() ? View.VISIBLE : View.GONE);
            }
        }
        return fragmentView;
    }

    private void initView(Context context) {
        if (viewIsInit || context == null) return;
        ivClose = fragmentView.findViewById(R.id.ivClose);
        ivShowMenuDialog = fragmentView.findViewById(R.id.ivShowMenuDialog);
        setInPreviewMode(true);
        actionBar.setAddToContainer(false);
        containerGuideRoot = fragmentView.findViewById(R.id.containerGuideRoot);
        video_view = fragmentView.findViewById(R.id.video_view);
        imgRefresh=fragmentView.findViewById(R.id.img_refresh);
        containerMenu = fragmentView.findViewById(R.id.containerMenu);
        dhfMenu = fragmentView.findViewById(R.id.dhfMenu);
        webViewContainer = fragmentView.findViewById(R.id.containerWebView);
        progressView = fragmentView.findViewById(R.id.progressView);
        progressView.setSize(AndroidUtilities.dp(20));
        progressView.setStrokeWidth(2);
        progressView.setProgressColor(0xffffffff);
        ivClose.setOnClickListener(this);
        ivShowMenuDialog.setOnClickListener(this);
        imgRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webView.reload();
            }
        });
        fragmentView.findViewById(R.id.btnPlayGameGuideKnown).setOnClickListener(this);
        dragHelperFrameLayout.setViewDragCallBack(new DragCallBack(dragHelperFrameLayout, containerMenu) {
            @NonNull
            @Override
            public List<Rect> getNotchRectList() {
                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    WindowInsets windowInsets = getParentActivity().getWindow().getDecorView().getRootWindowInsets();
                    if (windowInsets != null) {
                        DisplayCutout displayCutout = windowInsets.getDisplayCutout();
                        if (displayCutout != null) {
                            return displayCutout.getBoundingRects();
                        }
                    }
                }
                return super.getNotchRectList();
            }
        });

        dragHelperFrameLayout.setViewDragCallBack(new DragCallBack(dragHelperFrameLayout, imgRefresh) {
            @NonNull
            @Override
            public List<Rect> getNotchRectList() {
                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    WindowInsets windowInsets = getParentActivity().getWindow().getDecorView().getRootWindowInsets();
                    if (windowInsets != null) {
                        DisplayCutout displayCutout = windowInsets.getDisplayCutout();
                        if (displayCutout != null) {
                            return displayCutout.getBoundingRects();
                        }
                    }
                }
                return super.getNotchRectList();
            }
        });
        dhfMenu.setViewDragCallBack(new DragCallBack(dhfMenu, containerMenu) {
            @NonNull
            @Override
            public List<Rect> getNotchRectList() {
                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    WindowInsets windowInsets = getParentActivity().getWindow().getDecorView().getRootWindowInsets();
                    if (windowInsets != null) {
                        DisplayCutout displayCutout = windowInsets.getDisplayCutout();
                        if (displayCutout != null) {
                            return displayCutout.getBoundingRects();
                        }
                    }
                }
                return super.getNotchRectList();
            }
        });
        changeSystemStatusBar(false);
        viewIsInit = true;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView(boolean fromResume) {
        if (webViewIsInit) return;
        webViewContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        if (webView == null) {
            webView = new WebView(getParentActivity()) {
                @Override
                public void goBack() {
                    super.goBack();
                }

                @SuppressLint("ClickableViewAccessibility")
                @Override
                public boolean onTouchEvent(MotionEvent event) {
                    changeSystemStatusBar(false);
                    return super.onTouchEvent(event);
                }
            };
        }
        if (webView.getParent() == null) {
            webViewContainer.addView(webView, 0, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }
//        webView.setOnLongClickListener(v -> true);
        WebSettings webSettings = webView.getSettings();
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(false);
        webSettings.setBlockNetworkImage(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setAppCacheEnabled(true);
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDefaultTextEncodingName("utf-8");
        webSettings.setDomStorageEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setSupportMultipleWindows(true);
        webSettings.setTextZoom(100);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);

        webView.setWebViewClient(new WebClient());
        webView.setWebChromeClient(chromeClient = new ChromeClient());
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimetype, long contentLength) {
                Uri uri = Uri.parse(url);
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                getParentActivity().startActivity(intent);
            }
        });

        webViewIsInit = true;

        if (!fromResume) {
            refresh();
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    public void onResume() {
        super.onResume();
        initView(getParentActivity());
        initWebView(true);
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
        }
    }

    /**
     * 显示或隐藏系统顶部的时间、信号
     *
     * @param check 是否需要检测当前系统顶部的时间、信号的显示或隐藏状态，根据状态执行对应的操作
     */
    private void changeSystemStatusBar(boolean check) {
        if (Build.VERSION.SDK_INT >= 21) {
            int flags = View.SYSTEM_UI_FLAG_FULLSCREEN;
            if (!check) {
                //全屏
                fragmentView.setSystemUiVisibility(fragmentView.getSystemUiVisibility() | flags);
            } else {
                //如果不是全屏
                fragmentView.getSystemUiVisibility();
                fragmentView.setSystemUiVisibility(fragmentView.getSystemUiVisibility() | flags);
            }
        }
    }

    /**
     * 刷新页面
     */
    private void refresh() {
        if (isFinishing()) return;
        String _url;
        if (mUrlList != null && mUrlList.size() > 1) {
            _url = mUrlList.get(mUrlList.size() - 1);
//            webView.loadDataWithBaseURL(null, getPlayGameHtml(mUrlList.get(mUrlList.size() - 1)), "text/html", "utf-8", null);
        } else {
            _url = url;
        }
        if (_url == null) return;
        if (!_url.startsWith("http://") && !_url.startsWith("https://")) {
            _url = "http://" + _url;
        }
        webView.loadUrl(_url);
    }

    /**
     * 是否可以关闭页面，在onKeyDown时调用，在actionBar的返回键中直接提示{@link #finishFragment()} ()}
     */
    private boolean canFinishThisPage() {
        return webView != null && !webView.canGoBack();
    }

    /**
     * 关闭页面
     */
    public void finishThisPage() {
        needToDestroyWebView = true;
        finishFragment();
    }

    /**
     * 显示对话框
     */
    private void showDialog(String message, boolean canCancel, boolean canCancelTouchOutside, String negativeBtnText, DialogInterface.OnClickListener negativeBtnClickListener,
                            String positiveBtnText, DialogInterface.OnClickListener positiveBtnClickListener, DialogInterface.OnCancelListener cancelListener, DialogInterface.OnDismissListener dismissListener) {
        if (message == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setMessage(message);
        if (negativeBtnText != null) {
            builder.setNegativeButton(negativeBtnText, negativeBtnClickListener);
        }
        if (positiveBtnText != null) {
            builder.setPositiveButton(positiveBtnText, positiveBtnClickListener);
        }
        builder.setOnCancelListener(cancelListener);
        builder.setOnDismissListener(dismissListener);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(canCancel);
        dialog.setCanceledOnTouchOutside(canCancelTouchOutside);
        showDialog(dialog);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ivShowMenuDialog:
                DiscoveryJumpMenuDialog dialog = new DiscoveryJumpMenuDialog(getParentActivity());
                dialog.setOnItemClickListener((view, position) -> {
                    switch (position) {
                        case 0:
                            hideGameWebView(this);
                            break;
                        case 1:
                            refresh();
                            break;
                    }
                });
                showDialog(dialog);
                break;
            case R.id.btnPlayGameGuideKnown:
                SharedPreferences preferences = getParentActivity().getSharedPreferences("DiscoveryJumpPage", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("guide", false);
                editor.apply();
                if (containerGuideRoot != null) {
                    containerGuideRoot.setVisibility(View.GONE);
                }
                break;
            case R.id.ivClose:
                finishThisPage();
                break;
        }
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CODE_LOCATION) {
            if (chromeClient != null) {
                chromeClient.showRequestLocationPermissionDialog(permissions[0], chromeClient.mGeolocationPermissionsCallBack);
            }
        }
    }

    @Override
    protected void onDialogDismiss(Dialog dialog) {
        changeSystemStatusBar(false);
    }

    @Override
    public void saveSelfArgs(@NonNull Bundle args) {
        super.saveSelfArgs(args);
        args.putString("url", url);
        args.putString("title", title);
    }

    @Override
    public void restoreSelfArgs(@NonNull Bundle args) {
        super.restoreSelfArgs(args);
        title = args.getString("title");
        url = args.getString("url");
    }

    @Override
    public boolean onBackPressed() {
        if (canFinishThisPage()) {
            finishThisPage();
            return false;
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return false;
        }
        return super.onBackPressed();
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_FILE) {
            if (chromeClient.fileChooserCallback40 != null) {
                Uri result = null;
                if (resultCode == Activity.RESULT_OK) {
                    result = data == null ? null : data.getData();
                }
                chromeClient.fileChooserCallback40.onReceiveValue(result);
                chromeClient.fileChooserCallback40 = null;
            } else if (chromeClient.fileChooserCallback != null) {
                Uri[] results = null;
                if (resultCode == Activity.RESULT_OK) {
                    if (data != null) {
                        String dataString = data.getDataString();
                        ClipData clipData = data.getClipData();
                        if (clipData != null) {
                            results = new Uri[clipData.getItemCount()];
                            for (int i = 0; i < clipData.getItemCount(); i++) {
                                ClipData.Item item = clipData.getItemAt(i);
                                results[i] = item.getUri();
                            }
                        }
                        if (dataString != null)
                            results = new Uri[]{Uri.parse(dataString)};
                    }
                }
                chromeClient.fileChooserCallback.onReceiveValue(results);
                chromeClient.fileChooserCallback = null;
            }
        }
    }

    @Override
    public boolean canBeginSlide() {
        return false;
    }

    private boolean checkShowGuide() {
        SharedPreferences preferences = getParentActivity().getSharedPreferences("DiscoveryJumpPage", Context.MODE_PRIVATE);
        return preferences.getBoolean("guide", true);
    }

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    public void onFragmentDestroy() {
        if (needToDestroyWebView) {
            destroyGameWebView();
        }
        if (mAnimatorSet != null) {
            try {
                mAnimatorSet.cancel();
            } catch (Exception ignore) {
            }
            mAnimatorSet = null;
        }
        if (mRefreshAnimation != null) {
            try {
                mRefreshAnimation.cancel();
            } catch (Exception ignore) {
            }
            mRefreshAnimation = null;
        }
        super.onFragmentDestroy();
        if (mUrlList != null) {
            mUrlList.clear();
            mUrlList = null;
        }
        webClient = null;
        if (chromeClient != null) {
            chromeClient.fileChooserCallback = null;
            chromeClient.fileChooserCallback40 = null;
            chromeClient.mGeolocationPermissionsCallBack = null;
            chromeClient = null;
        }
        chromeClient = null;
        viewIsInit = false;
        webViewIsInit = false;
        if (getParentActivity() != null) {
            getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
    }


    private class WebClient extends WebViewClient {

        @Override
        public void onLoadResource(WebView view, String url) {
            super.onLoadResource(view, url);
//            log("WebClient onLoadResource " + " , url = " + url);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (isFinishing()) return false;
            try {
                if (url != null && (!url.startsWith("https") && !url.startsWith("http"))) {
                    if (getParentActivity() != null) {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.putExtra(android.provider.Browser.EXTRA_CREATE_NEW_TAB, true);
                        intent.putExtra(android.provider.Browser.EXTRA_APPLICATION_ID, getParentActivity().getPackageName());
                        getParentActivity().startActivity(intent);
                        return true;
                    }
                }
            } catch (Throwable e) {
                FileLog.e(DiscoveryJumpToPage.class.getName(), e);
                ToastUtils.show(R.string.NoAppCanHandleThis);
                return true;
            }
            try {
                if (mUrlList != null) {
                    if (mUrlList.contains(url)) {
                        if (!mUrlList.get(mUrlList.size() - 1).equals(url)) {
                            mUrlList.remove(url);
                        }
                    }
                    mUrlList.add(url);
                }
            } catch (Exception e1) {
                FileLog.e(DiscoveryJumpToPage.class.getName() + " shouldOverrideUrlLoading error: " + e1.getMessage());
            }
            view.loadUrl(url);
            return true;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            if (!isFinishing()) {
                if (ivShowMenuDialog != null && ivShowMenuDialog.getVisibility() != View.GONE) {
                    ivShowMenuDialog.setVisibility(View.GONE);
                }
                if (progressView != null && progressView.getVisibility() != View.VISIBLE) {
                    progressView.setVisibility(View.VISIBLE);
                }
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (!isFinishing()) {
                if (progressView != null && progressView.getVisibility() != View.GONE) {
                    progressView.setVisibility(View.GONE);
                }
                if (ivShowMenuDialog != null && ivShowMenuDialog.getVisibility() != View.VISIBLE) {
                    ivShowMenuDialog.setVisibility(View.VISIBLE);
                }
            }
        }

        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            FileLog.e(DiscoveryJumpToPage.class.getName() + " onReceivedError: code:" + errorCode + ", des:" + description + ", u:" + failingUrl);
        }
    }


    private class ChromeClient extends WebChromeClient {

        private GeolocationPermissions.Callback mGeolocationPermissionsCallBack;
        private boolean mIsRequestingLocationPermission;
        private ValueCallback<Uri[]> fileChooserCallback;
        private ValueCallback<Uri> fileChooserCallback40;

        public void onShowCustomView(View view, CustomViewCallback callback) {
            video_view.addView(view);
            video_view.setVisibility(View.VISIBLE);
            mCustomView = view;
            webViewContainer.setVisibility(View.GONE);
            getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        }

        public void onHideCustomView() {
            if (mCustomView == null) return;
            mCustomView.setVisibility(View.GONE);
            video_view.removeView(mCustomView);
            mCustomView = null;
            video_view.setVisibility(View.GONE);
            webViewContainer.setVisibility(View.VISIBLE);
            if (mCustomViewCallback != null) {
                mCustomViewCallback.onCustomViewHidden();
                mCustomViewCallback = null;
            }
            getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
//                // 恢复状态栏和导航栏
//                Activity activity = (Activity) getContext();
//                activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            WebView  myWeb= new WebView(getParentActivity());

            Message href = view.getHandler().obtainMessage();
            view.requestFocusNodeHref(href);
            String url = href.getData().getString("url");
            myWeb.loadUrl(url);
            return true;
        }

        @Override
        public void onReceivedTitle(WebView view, String title) {
            if (isFinishing()) return;
        }

        @Override
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            if (isFinishing()) return false;
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setMessage(message);
            showDialog(builder.create());
            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
            if (isFinishing()) return false;
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setMessage(message);
            builder.setPositiveButton(LocaleController.getString(R.string.OK), (dialog, which) -> result.confirm());
            builder.setNegativeButton(LocaleController.getString(R.string.Cancel), (dialog, which) -> result.cancel());
            showDialog(builder.create());
            return true;
        }

        @Override
        public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
            return super.onJsPrompt(view, url, message, defaultValue, result);
        }

        @Override
        public boolean onJsBeforeUnload(WebView view, String url, String message, JsResult result) {
            return super.onJsBeforeUnload(view, url, message, result);
        }

        @Override
        public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
            if (isFinishing() || mIsRequestingLocationPermission) return;
            mIsRequestingLocationPermission = true;
            mGeolocationPermissionsCallBack = callback;
            if (ContextCompat.checkSelfPermission(getParentActivity(), origin) != PackageManager.PERMISSION_GRANTED) {
                String[] per = new String[]{origin};
                ActivityCompat.requestPermissions(getParentActivity(), per, REQUEST_CODE_LOCATION);
            } else {
                showRequestLocationPermissionDialog(origin, callback);
            }
        }

        @Override
        public void onPermissionRequest(PermissionRequest request) {
            if (isFinishing()) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    request.grant(request.getResources());
                } catch (Exception ignore) {
                }
            }
        }

        private void showRequestLocationPermissionDialog(String origin, GeolocationPermissions.Callback callback) {
            if (isFinishing() || callback == null) return;
            showDialog(LocaleController.getString(R.string.RequestPermissionOfLocationDoYouAgreement), false, false,
                    LocaleController.getString(R.string.Decline), (dialog, which) -> {
                        if (callback != null) {
                            callback.invoke(origin, false, false);
                        }
                        mIsRequestingLocationPermission = false;
                    },
                    LocaleController.getString(R.string.Agree), (dialog, which) -> {
                        if (callback != null) {
                            callback.invoke(origin, true, false);
                        }
                        mIsRequestingLocationPermission = false;
                    }, dialog -> {
                        if (callback != null) {
                            callback.invoke(origin, false, false);
                        }
                        mIsRequestingLocationPermission = false;
                    },
                    dialog -> mIsRequestingLocationPermission = false);
        }

        // For Android < 3.0
        public void openFileChooser(ValueCallback<Uri> valueCallback) {
            fileChooserCallback40 = valueCallback;
            openFileChoosers();
        }

        // For Android  >= 3.0
        public void openFileChooser(ValueCallback<Uri> valueCallback, String acceptType) {
            fileChooserCallback40 = valueCallback;
            openFileChoosers();
        }

        //For Android  >= 4.1
        public void openFileChooser(ValueCallback<Uri> valueCallback, String acceptType, String capture) {
            fileChooserCallback40 = valueCallback;
            openFileChoosers();
        }

        @Override
        public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
            fileChooserCallback = filePathCallback;
            openFileChoosers();
            return true;
        }
    }

    private void openFileChoosers() {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(Intent.createChooser(i, "Image Chooser"), REQUEST_CODE_FILE);
        } catch (Throwable e) {
            ToastUtils.show("Open Failed.");
            FileLog.e(getClass().getName() + " openFileChoosers error: " + e.getMessage());
        }
    }
}
