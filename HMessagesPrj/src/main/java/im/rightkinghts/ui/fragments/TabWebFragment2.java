package im.rightkinghts.ui.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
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
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC2;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.dragView.DragCallBack;
import im.rightkinghts.ui.hviews.dragView.DragHelperFrameLayout;

/**
 * 首页TabWebFramgnet
 */
public class TabWebFragment2 extends BaseFmts {

    private static final int REQUEST_CODE_LOCATION = 99;
    private static final int REQUEST_CODE_FILE = 67;

    private DragHelperFrameLayout webViewContainer;
    private WebView webView;
    private ChromeClient chromeClient;
    private DiscoveryFragment.Delegate delegate;
    private int extraDataReqToken;

    private ImageView imgReFresh;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        webViewContainer = new DragHelperFrameLayout(getParentActivity());
        webViewContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView = webViewContainer;
        webView = new WebView(getParentActivity());
        webViewContainer.setPadding(0, AndroidUtilities.statusBarHeight, 0, 0);
        webViewContainer.addView(webView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        imgReFresh=new ImageView(getParentActivity());
        imgReFresh.setImageResource(R.mipmap.icon_refresh_web);
        FrameLayout.LayoutParams layoutParams=new FrameLayout.LayoutParams(AndroidUtilities.dp(68), AndroidUtilities.dp(68));
        layoutParams.gravity= Gravity.END|Gravity.BOTTOM;
        layoutParams.setMargins(0,0,requireActivity().getResources().getDimensionPixelSize(R.dimen.dp_5),requireActivity().getResources().getDimensionPixelSize(R.dimen.dp_96));
        webViewContainer.addView(imgReFresh, layoutParams);

        webViewContainer.setViewDragCallBack(new DragCallBack(webViewContainer, imgReFresh) {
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
        return fragmentView;
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        imgReFresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webView.reload();
            }
        });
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
//        webSettings.setAppCacheEnabled(true);
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDefaultTextEncodingName("utf-8");
        webSettings.setDomStorageEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setTextZoom(100);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);

        webView.setWebViewClient(new WebClient());
        webView.setWebChromeClient(chromeClient = new ChromeClient());
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        if (delegate != null && delegate.getDiscoveryPageData() != null && delegate.getDiscoveryPageData().getS().size() > 1) {
            TLRPC2.TL_DiscoveryPageSetting_SM s = delegate.getDiscoveryPageData().getS().get(1);
            if (s != null) {
                if (TextUtils.isEmpty(s.getUrl())) {
                    getExtraDataLoginUrl(s);
                } else {
                    if (!TextUtils.isEmpty(s.getUrl()) && (s.getUrl().startsWith("http:") || s.getUrl().startsWith("https:"))) {
                        if (webView != null) {
                            webView.loadUrl(s.getUrl());
                        }
                    } else {
                        ToastUtils.show(R.string.CancelLinkExpired);
                    }
                }
            }
        }
    }

    /**
     * 获取额外数据链接
     */
    private void getExtraDataLoginUrl(TLRPC2.TL_DiscoveryPageSetting_SM s) {
        if (!getUserConfig().isClientActivated() || s == null || TextUtils.isEmpty(s.getTitle()) || extraDataReqToken != 0) {
            return;
        }
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> {
            if (extraDataReqToken != 0) {
                getConnectionsManager().cancelRequest(extraDataReqToken, false);
            }
        });
        showDialog(progressDialog);
        TLRPC2.TL_GetLoginUrl req = new TLRPC2.TL_GetLoginUrl();
        req.app_code = s.getTitle();
        extraDataReqToken = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLRPC2.TL_LoginUrlInfo) {
                TLRPC2.TL_LoginUrlInfo res = (TLRPC2.TL_LoginUrlInfo) response;
                String url = res.url;
                if (!TextUtils.isEmpty(url) && (url.startsWith("http:") || url.startsWith("https:"))) {
                    if (webView != null) {
                        webView.loadUrl(url);
                    }
                } else {
                    ToastUtils.show(R.string.CancelLinkExpired);
                }
            } else {
                ToastUtils.show(R.string.FailedToGetLink);
                FileLog.e("TabWebFmts getExtraDataLoginUrl error: " + (error != null ? "errCode:" + error.code + ", errText:" + error.text : "error is null"));
            }
            extraDataReqToken = 0;
        }));
        getConnectionsManager().bindRequestToGuid(extraDataReqToken, classGuid);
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
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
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
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_LOCATION) {
            if (chromeClient != null) {
                chromeClient.showRequestLocationPermissionDialog(permissions[0], chromeClient.mGeolocationPermissionsCallBack);
            }
        }
    }

    private void showProgressDialog() {
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
    }

    public void setDelegate(DiscoveryFragment.Delegate delegate) {
        this.delegate = delegate;
    }

    @Override
    public boolean onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onBackPressed();
    }

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    public void onDestroyView() {
        if (webView != null) {
            webView.setLayerType(View.LAYER_TYPE_NONE, null);
            try {
                ViewParent parent = webView.getParent();
                if (parent != null) {
                    ((FrameLayout) parent).removeView(webView);
                }
                webView.stopLoading();
                webView.loadUrl("about:blank");
                webView.setWebViewClient(null);
                webView.setWebChromeClient(null);
                webView.destroy();
                webView = null;
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        super.onDestroyView();
        if (chromeClient != null) {
            chromeClient.fileChooserCallback = null;
            chromeClient.fileChooserCallback40 = null;
            chromeClient.mGeolocationPermissionsCallBack = null;
            chromeClient = null;
        }
        chromeClient = null;
        delegate = null;
        if (getParentActivity() != null) {
            getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
    }


    private class WebClient extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (!isAdded()) return false;
            try {
                if (url != null && (!url.contains("https") && !url.contains("http"))) {
                    if (getParentActivity() != null) {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.putExtra(android.provider.Browser.EXTRA_CREATE_NEW_TAB, true);
                        intent.putExtra(android.provider.Browser.EXTRA_APPLICATION_ID, getParentActivity().getPackageName());
                        getParentActivity().startActivity(intent);
                        return true;
                    }
                }
            } catch (Throwable e) {
                FileLog.e(TabWebFragment.class.getName(), e);
                ToastUtils.show(R.string.NoAppCanHandleThis);
                return true;
            }
            view.loadUrl(url);
            return true;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
//            showProgressDialog();
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            dismissCurrentDialog();
        }

        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            FileLog.e(TabWebFragment.class.getName() + " onReceivedError: code:" + errorCode + ", des:" + description + ", u:" + failingUrl);
        }
    }


    private class ChromeClient extends WebChromeClient {

        private GeolocationPermissions.Callback mGeolocationPermissionsCallBack;
        private boolean mIsRequestingLocationPermission;
        private ValueCallback<Uri[]> fileChooserCallback;
        private ValueCallback<Uri> fileChooserCallback40;

        @Override
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            if (!isAdded()) return false;
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setMessage(message);
            showDialog(builder.create());
            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
            if (!isAdded()) return false;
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
            if (!isAdded() || mIsRequestingLocationPermission) return;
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
            if (!isAdded()) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    request.grant(request.getResources());
                } catch (Exception ignore) {
                }
            }
        }

        private void showRequestLocationPermissionDialog(String origin, GeolocationPermissions.Callback callback) {
            if (!isAdded() || callback == null) return;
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
