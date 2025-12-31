package im.rightkinghts.ui.wallet;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewParent;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.util.Timer;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.ContextProgressView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;


/**
 * Copyright (C), 2020
 *
 * @author:
 * @last-modifier:
 * @version: 1.0
 * @create-date: 2020/3/14 16:34
 * @last-modify-date: 2020/3/14 16:34
 * @description: 实际充值H5页面
 */
public class WalletRechargeH5Activity extends BaseFragment {

    private final static int LOADING = 1;

    private WebView webView;
    private ActionBarMenuItem progressItem;
    private ContextProgressView progressView;

    private boolean loadStats;

    private String currentUrl;

    private Timer mTimer;

    private int mRequestToken;

    //支付方式
    private int mPayWay;

    private int mCount;

    private boolean mIsDestroy, mTimerIsRunning;


    public WalletRechargeH5Activity(int payWay, String url) {
        super();
        mPayWay = payWay;
        currentUrl = url;
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    public View createView(Context context) {
        swipeBackEnabled = false;
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else {

                }
            }
        });
        ActionBarMenu menu = actionBar.createMenu();
        progressItem = menu.addItemWithWidth(LOADING, R.drawable.ic_ab_other, AndroidUtilities.dp(54));
        actionBar.setTitle(LocaleController.getString(R.string.redpacket_go_recharge));

        progressView = new ContextProgressView(context, 3);
        progressItem.addView(progressView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        progressView.setAlpha(1.0f);
        progressView.setScaleX(1.0f);
        progressView.setScaleY(1.0f);
        progressView.setVisibility(View.VISIBLE);
        progressItem.getContentView().setVisibility(View.GONE);
        progressItem.setEnabled(false);

        webView = new WebView(context);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setTextZoom(100);

        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        if (Build.VERSION.SDK_INT >= 19) {
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        }

        if (Build.VERSION.SDK_INT >= 21) {
            webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptThirdPartyCookies(webView, true);
        }

        webView.setWebViewClient(new WebViewClient() {

            private boolean isInternalUrl(String url) {
                if (TextUtils.isEmpty(url)) {
                    return false;
                }
                Uri uri = Uri.parse(url);
                if (url.startsWith("alipays:") || url.startsWith("alipay")) {
//                    finishFragment(false);
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        intent.addFlags(FLAG_ACTIVITY_NEW_TASK);
                        ApplicationLoader.applicationContext.startActivity(intent);
                    } catch (Exception e) {
                        WalletDialogUtil.showWalletDialog(getParentActivity(), LocaleController.getString(R.string.NotInstallAliPayAppTips), LocaleController.getString(R.string.InstallImmediate),
                                false, null,
                                (dialog, which) -> {
                                    try {
                                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://d.alipay.com"));
                                        intent.addFlags(FLAG_ACTIVITY_NEW_TASK);
                                        ApplicationLoader.applicationContext.startActivity(intent);
                                    } catch (Exception e1) {
                                        FileLog.e(e1);
                                    }
                                },
                                null
                        );
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onLoadResource(WebView view, String url) {
                if (isInternalUrl(url)) {
                    return;
                }
                super.onLoadResource(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (!isInternalUrl(url)) {
                    webView.loadUrl(url);
                }
                return super.shouldOverrideUrlLoading(view, url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (progressItem != null && progressItem.getVisibility() == View.VISIBLE) {
                    AnimatorSet animatorSet = new AnimatorSet();
                    animatorSet.playTogether(
                            ObjectAnimator.ofFloat(progressView, "scaleX", 1.0f, 0.1f),
                            ObjectAnimator.ofFloat(progressView, "scaleY", 1.0f, 0.1f),
                            ObjectAnimator.ofFloat(progressView, "alpha", 1.0f, 0.0f));
                    animatorSet.addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animator) {
                            progressItem.setVisibility(View.INVISIBLE);
                        }
                    });
                    animatorSet.setDuration(150);
                    animatorSet.start();
                }
            }
        });

//        webView.setWebChromeClient(new WebChromeClient() {
//            @Override
//            public void onReceivedTitle(WebView view, String title) {
//                super.onReceivedTitle(view, title);
//                if (mTitle == null && actionBar != null) {
//                    actionBar.setTitle(title);
//                }
//            }
//        });

        frameLayout.addView(webView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        return fragmentView;
    }

    @Override
    public boolean onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
            return false;
        }
        return super.onBackPressed();
    }

    @Override
    public void onResume() {
        super.onResume();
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

    @Override
    public void onFragmentDestroy() {
        mIsDestroy = true;
        super.onFragmentDestroy();
        webView.setLayerType(View.LAYER_TYPE_NONE, null);
        try {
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

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        if (isOpen && !backward && webView != null) {
            webView.loadUrl(currentUrl);
        }
    }
}
