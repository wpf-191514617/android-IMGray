package im.rightkinghts.ui.hui.discovery;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/1/8 17:59
 * @description: 二维码扫描结果界面
 */

public class QrScanResultActivity extends BaseFragment {
    private Context mContext;

    private String text;
    private TextView mTvResult;

    public QrScanResultActivity(String text) {
        this.text = text;
    }

    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_qr_scan_result, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView();
        initActionBar();
        return fragmentView;
    }

    private void initView() {
        ScrollView scrollView = fragmentView.findViewById(R.id.scroll_view);
        mTvResult = fragmentView.findViewById(R.id.tv_result);

        scrollView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvResult.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));

        mTvResult.setText(text);
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("QrScanResult", R.string.QrScanResult));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(1, LocaleController.getString("Copy", R.string.Copy));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    copy();
                }
            }
        });
    }

    private void copy() {
        String result = mTvResult.getText().toString().trim();
        ClipboardManager clipboard = (ClipboardManager) mContext.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("result", result);
        clipboard.setPrimaryClip(clip);
        ToastUtils.show(R.string.CopySuccess);
    }
}
