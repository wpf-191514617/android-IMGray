package im.rightkinghts.ui.hui;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewParent;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.components.LayoutHelper;

public class WebViewAppCompatActivity extends AppCompatActivity {

    private LinearLayout root;
    private ActionBar actionBar;
    private ActionBarMenu actionBarMenu;
    private WebView webView;
    private ActionBarMenuItem refreshMenuItem;
    private ActionBarMenuItem menuItem;
    private String url;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setTheme(R.style.Theme_TMessages);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview_compat);
        root = findViewById(R.id.root);
        webView = findViewById(R.id.webView);
        root.setBackgroundColor(0xffffffff);

        actionBar = new ActionBar(this);
        actionBar.setBackgroundColor(0xffffffff);
        actionBar.setItemsBackgroundColor(0xff406d94, false);
        actionBar.setItemsBackgroundColor(0xfff0f0f0, true);
        // 正常模式下item颜色;
        actionBar.setItemsColor(0xff000000, false);
        // actionMode模式下下icon颜色
        actionBar.setItemsColor(0xff000000, true);
        actionBar.setOccupyStatusBar(true);
//        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("Chats", R.string.Chats));
        actionBar.setCastShadows(true);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBarMenu = actionBar.createMenu();
        refreshMenuItem = actionBarMenu.addItem(1, R.drawable.ic_againinline);
        menuItem = actionBarMenu.addItem(2, R.drawable.bar_right_menu);
        menuItem.addSubItem(3, R.drawable.msg_openin, LocaleController.getString("OpenInExternalApp", R.string.OpenInExternalApp));
        menuItem.addSubItem(4, R.drawable.msg_copy, LocaleController.getString("CopyLink", R.string.CopyLink));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                super.onItemClick(id);
                if (id == -1) {
                    finish();
                } else if (id == 1) {
                    if (!TextUtils.isEmpty(url)) {
                        if (webView != null) {
                            webView.loadUrl(url);
                        }
                    }
                }
            }
        });
        root.addView(actionBar, 0, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setUseWideViewPort(true);
//        settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
        settings.setSupportZoom(true);
        settings.setLoadWithOverviewMode(true);
//        settings.setDomStorageEnabled(true);
//        settings.setAppCacheMaxSize(8388608L);
//        settings.setAppCachePath(this.getApplicationContext().getCacheDir().getAbsolutePath());
//        settings.setAllowFileAccess(true);
//        settings.setAppCacheEnabled(true);
//        settings.setSavePassword(false);
        settings.setTextZoom(100);
        /*int screenDensity = getResources().getDisplayMetrics().densityDpi;
        WebSettings.ZoomDensity zoomDensity = WebSettings.ZoomDensity.MEDIUM;
        switch (screenDensity) {
            case DisplayMetrics.DENSITY_LOW:
                zoomDensity = WebSettings.ZoomDensity.CLOSE;
                break;
            case DisplayMetrics.DENSITY_MEDIUM:
                zoomDensity = WebSettings.ZoomDensity.MEDIUM;
                break;
            case DisplayMetrics.DENSITY_HIGH:
                zoomDensity = WebSettings.ZoomDensity.FAR;
                break;
        }
        settings.setDefaultZoom(zoomDensity);*/
        webView.setFocusable(true);
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (actionBar != null && !TextUtils.isEmpty(title)) {
                    actionBar.setTitle(title);
                }
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                WebViewAppCompatActivity.this.url = url;
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                FileLog.e("WebViewAppCompatActivity ===> WebViewClient onReceivedError , errorCode = " + errorCode + " , description = " + description);
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                super.onReceivedHttpError(view, request, errorResponse);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (refreshMenuItem != null && refreshMenuItem.getAnimation() == null) {
                    final Animation rotate = AnimationUtils.loadAnimation(WebViewAppCompatActivity.this, R.anim.rotate_360_forever);
                    rotate.setInterpolator(new LinearInterpolator());
                    refreshMenuItem.startAnimation(rotate);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (refreshMenuItem != null) {
                    refreshMenuItem.clearAnimation();
                }
            }

            @Override
            public void onLoadResource(WebView view, String url) {
                super.onLoadResource(view, url);
            }
        });

    }

    @Override
    protected void onStart() {
        super.onStart();
        url = getIntent().getStringExtra("url");
        if (TextUtils.isEmpty(url)) {
            finish();
            return;
        }
        if (url.contains("file")) {
            if (refreshMenuItem != null) {
                refreshMenuItem.setVisibility(View.GONE);
            }
            if (menuItem != null) {
                menuItem.setVisibility(View.GONE);
            }
        }
        webView.loadUrl(url);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        url = null;
        if (root != null) {
            root.removeAllViews();
            root.removeAllViewsInLayout();
            root = null;
        }
        if (refreshMenuItem != null) {
            refreshMenuItem.removeAllViews();
            refreshMenuItem.removeAllViewsInLayout();
            refreshMenuItem = null;
        }
        if (actionBar != null) {
            actionBar.removeAllViews();
            actionBar.removeAllViewsInLayout();
            actionBar = null;
        }
        try {
            webView.setLayerType(View.LAYER_TYPE_NONE, null);
            ViewParent parent = webView.getParent();
            if (parent != null) {
                ((FrameLayout) parent).removeView(webView);
            }
            webView.stopLoading();
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        } catch (Exception e) {
            FileLog.e(e);
        }
    }
}
