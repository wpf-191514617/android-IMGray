package im.rightkinghts.ui.dialogs;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blankj.utilcode.util.ScreenUtils;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryRoundButtonDrawable;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/3/5 10:06
 * @last-modify-date: 2020/3/5 10:06
 * @description: 选择充值的其它金额的dialog
 */
public class SelectRechargeOtherMoneyDialog extends BottomSheet {

    private RecyclerListView rv;
    private PageSelectionAdapter<Object, PageHolder> mAdapter;
    private int mSelectIndex = -1;
    private SelectRechargeOtherMoneyCallBack callBack;
    //原来选择或者输入的不支持的充值金额
    private String mOriginalMoney;


    public SelectRechargeOtherMoneyDialog(Context context, int selectIndex) {
        this(context, true, selectIndex);
    }

    public SelectRechargeOtherMoneyDialog(Context context, boolean needFocus, int selectIndex) {
        this(context, needFocus, 1, selectIndex);
    }

    public SelectRechargeOtherMoneyDialog(Context context, boolean needFocus, int backgroundType, int selectIndex) {
        super(context, needFocus, backgroundType);
        this.mSelectIndex = selectIndex;
    }

    public void setOriginalMoney(String originalMoney) {
        this.mOriginalMoney = originalMoney;
    }

    @Override
    protected void init(Context context, boolean needFocus, int backgroundType) {
        super.init(context, needFocus, backgroundType);
        setApplyBottomPadding(false);
        @SuppressLint("InflateParams") View view = LayoutInflater.from(context).inflate(R.layout.dialog_wallet_select_recharge_other_money, null);
        setCustomView(view);
        setApplyBottomPadding(false);
//        setApplyTopPadding(false);

        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable());
        window.setGravity(Gravity.CENTER);
        WindowManager wm = ((Activity) context).getWindowManager();
        Display display = wm.getDefaultDisplay();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = display.getWidth();
        lp.height = ScreenUtils.getScreenHeight() / 4 * 3;
        window.setAttributes(lp);

        initView(view);
    }

    @SuppressLint("SetTextI18n")
    private void initView(View view) {
        view.setBackgroundColor(Theme.getColor(Theme.key_dialogBackground));
        ImageView ivBack = view.findViewById(R.id.ivBack);
        MryTextView tvTitle = view.findViewById(R.id.tvTitle);
        MryTextView tvSubTitle = view.findViewById(R.id.tvSubTitle);
        rv = view.findViewById(R.id.rv);
        MryRoundButton btn = view.findViewById(R.id.btn);
        ivBack.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        tvTitle.setBold();
        if (!TextUtils.isEmpty(mOriginalMoney)) {
            tvTitle.setText("￥" + mOriginalMoney + LocaleController.getString(R.string.SelectRechargeOtherMoneyDialogTitle));
        }
        tvSubTitle.setTextColor(Theme.key_windowBackgroundWhiteGrayText3);
        btn.setPrimaryRadiusAdjustBoundsFillStyle();
        ivBack.setOnClickListener(v -> dismiss());
        btn.setOnClickListener(v -> {
            if (callBack != null && mAdapter != null && mSelectIndex > 0 && mSelectIndex < mAdapter.getData().size()) {
                callBack.onItemSelected(SelectRechargeOtherMoneyDialog.this, mAdapter.getData().get(mSelectIndex), mSelectIndex);
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        mAdapter = new PageSelectionAdapter<Object, PageHolder>(getContext()) {
            @NonNull
            @Override
            public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
                return new PageHolder(LayoutInflater.from(getContext()).inflate(R.layout.item_wallet_recharge_edtion_2_select_money, parent, false));
            }

            @Override
            public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull Object item) {
                if (item == null) return;
                holder.setGone(R.id.iv, mSelectIndex != position);
                Drawable ivBg = holder.getView(R.id.iv).getBackground();
                if (ivBg != null) {
                    ivBg.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN);
                }
                final MryRoundButtonDrawable bg = new MryRoundButtonDrawable();
                bg.setStrokeWidth(AndroidUtilities.dp(0.5f));
                bg.setIsRadiusAdjustBounds(false);
                bg.setCornerRadius(AndroidUtilities.dp(5f));
                if (mSelectIndex == position) {
                    bg.setStrokeColors(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
                    int color = AndroidUtilities.alphaColor(0.1f, Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
                    bg.setBgData(ColorStateList.valueOf(color));
                    holder.setTextColor(R.id.tv, Theme.key_windowBackgroundWhiteBlueText);
                } else {
                    bg.setStrokeColors(ColorStateList.valueOf(Theme.getColor(Theme.key_dialogGrayLine)));
                    bg.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
                    holder.setTextColor(R.id.tv, Theme.key_windowBackgroundWhiteBlackText);
                }
                holder.itemView.setBackground(bg);
                holder.setText(R.id.tv, item.toString());
            }
        };
        mAdapter.setShowLoadMoreViewEnable(false);
        rv.setOnItemClickListener((view1, position) -> {
            mSelectIndex = position;
            if (mAdapter != null) {
                mAdapter.notifyDataSetChanged();
            }
        });
        rv.setAdapter(mAdapter);
    }

    @Override
    protected boolean canDismissWithTouchOutside() {
        return true;
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void dismiss() {
        super.dismiss();
    }

    public void setData(List<Object> list) {
        if (mAdapter != null) {
            mAdapter.setData(list);
        }
    }

    public void setCallBack(SelectRechargeOtherMoneyCallBack callBack) {
        this.callBack = callBack;
    }

    public interface SelectRechargeOtherMoneyCallBack {

        void onItemSelected(SelectRechargeOtherMoneyDialog dialog, Object info, int position);

    }
}
