package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ColorUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.model.PayPasswordReqBean;
import im.rightkinghts.ui.wallet.model.PaymentPasswordResBean;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletPaymentPasswordActivity extends BaseFragment {

    public static final int TYPE_SET_PASSWORD = 0;
    public static final int TYPE_MODIFY_PASSWORD = 1;
    public static final int TYPE_RESET_PASSWORD = 2;


    private RecyclerListView keyboardList;

    private TextView tvTips;
    private TextView tvDesc;
    private TextView btn;

    private int type;
    private int step;

    public WalletPaymentPasswordActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        if (arguments != null) {
            type = arguments.getInt("type", 0);
            step = arguments.getInt("step", 0);
            passwordOne = arguments.getString("password", "");
            passwordOld = arguments.getString("password_old", "");
        }

        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_payment_password_layout, null);

        initActionBar();

        initViews();


        return fragmentView;
    }

    private void initActionBar() {
        String title = "";
        if (type == TYPE_SET_PASSWORD) {
            title = LocaleController.getString(R.string.SetPayPassword);
        } else if (type == TYPE_MODIFY_PASSWORD) {
            title = LocaleController.getString(R.string.ModifyPayPassword);
        } else if (type == TYPE_RESET_PASSWORD) {
            title = LocaleController.getString(R.string.ResetPaymentPassword);
        } else {
            title = LocaleController.getString(R.string.SetPayPassword);
        }
        actionBar.setTitle(title);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

    }

    private TextView[] mTvPasswords;


    private void initViews() {
        keyboardList = fragmentView.findViewById(R.id.keyboardList);
        tvTips = fragmentView.findViewById(R.id.tvTips);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btn = fragmentView.findViewById(R.id.btn);

        mTvPasswords = new TextView[6];
        mTvPasswords[0] = fragmentView.findViewById(R.id.tv_password_1);
        mTvPasswords[1] = fragmentView.findViewById(R.id.tv_password_2);
        mTvPasswords[2] = fragmentView.findViewById(R.id.tv_password_3);
        mTvPasswords[3] = fragmentView.findViewById(R.id.tv_password_4);
        mTvPasswords[4] = fragmentView.findViewById(R.id.tv_password_5);
        mTvPasswords[5] = fragmentView.findViewById(R.id.tv_password_6);


        initTips();

        initKeyboard();


    }

    private void initTips() {
        if (type == TYPE_SET_PASSWORD) {
            if (step == 0) {
                tvTips.setText(LocaleController.getString(R.string.PayPassword));
                tvDesc.setText(LocaleController.getString(R.string.PleaseSetYourPaymentPassword));
                btn.setText(LocaleController.getString(R.string.Next));
            } else {
                tvTips.setText(LocaleController.getString(R.string.ConfirmPaymentPassword));
                tvDesc.setText(LocaleController.getString(R.string.EmptyConfirmPayPasswordTips));
                btn.setText(LocaleController.getString(R.string.Done));
            }
        } else if (type == TYPE_MODIFY_PASSWORD) {
            if (step == 0) {
                tvTips.setText(LocaleController.getString(R.string.PleaseInputPayPasswordToVerfiyIdentity));
                tvDesc.setText(LocaleController.getString(R.string.EmptyOldPayPasswordTips));
                tvDesc.setVisibility(View.GONE);
                btn.setText(LocaleController.getString(R.string.Next));
            } else if (step == 1) {
                tvTips.setText(LocaleController.getString(R.string.NewPayPassword));
                tvDesc.setText(LocaleController.getString(R.string.EmptyNewPayPasswordTips));
                btn.setText(LocaleController.getString(R.string.Next));
            } else {
                tvTips.setText(LocaleController.getString(R.string.ConfirmNewPayPassword));
                tvDesc.setText(LocaleController.getString(R.string.EmptyConfirmNewPayPasswordTips));
                btn.setText(LocaleController.getString(R.string.Done));
            }
        } else if (type == TYPE_RESET_PASSWORD) {
            if (step == 0) {
                tvTips.setText(LocaleController.getString(R.string.PayPassword));
                tvDesc.setText(LocaleController.getString(R.string.PleaseSetYourPaymentPassword));
                btn.setText(LocaleController.getString(R.string.Next));
            } else {
                tvTips.setText(LocaleController.getString(R.string.ConfirmPaymentPassword));
                tvDesc.setText(LocaleController.getString(R.string.SetPayPasswordTipsAgain));
                btn.setText(LocaleController.getString(R.string.Done));
            }
        }


        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                StringBuilder password = new StringBuilder();
                for (TextView textView : mTvPasswords) {
                    String text = textView.getText().toString();
                    if (!TextUtils.isEmpty(text)) {
                        password.append(text);
                    }
                }
                if (password.toString().trim().length() != 6) {
                    ToastUtils.show(LocaleController.getString(R.string.PaymentPasswordNeed6Digits));
                    return;
                }


                if (type == TYPE_SET_PASSWORD) {
                    if (step == 0) {
                        Bundle args = new Bundle();
                        args.putInt("type", type);
                        args.putInt("step", 1);
                        args.putString("password", password.toString().trim());
                        WalletPaymentPasswordActivity fragment = new WalletPaymentPasswordActivity(args);
                        presentFragment(fragment, true);
                        return;
                    }
                    if (TextUtils.isEmpty(passwordOne) || TextUtils.isEmpty(password)) {
                        ToastUtils.show(LocaleController.getString(R.string.SystemErrorTryLater));
                        finishFragment();
                        return;
                    }
                    if (!passwordOne.equals(password.toString())) {
                        // ToastUtils.show(LocaleController.getString(R.string.DiffNewPayPasswordTips));

                        tvDesc.setTextColor(ColorUtils.getColor(R.color.text_red_color));
                        tvDesc.setText(LocaleController.getString(R.string.PasswordErrorTryAgain));
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                tvDesc.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
                                tvDesc.setText(LocaleController.getString(R.string.EmptyConfirmPayPasswordTips));
                            }
                        }, 1000);

                        clearText();
                        notEmptyTvCount = 0;
                        return;
                    }
                    passwordTwo = password.toString();
                    setPassword();
                } else if (type == TYPE_MODIFY_PASSWORD) {
                    if (step == 0) {
                        checkOldPassword(password.toString().trim());
                        return;
                    } else if (step == 1) {
                        Bundle args = new Bundle();
                        args.putInt("type", type);
                        args.putInt("step", 2);
                        args.putString("password_old", passwordOld);
                        args.putString("password", password.toString().trim());
                        WalletPaymentPasswordActivity fragment = new WalletPaymentPasswordActivity(args);
                        presentFragment(fragment, true);
                        return;
                    }
                    if (TextUtils.isEmpty(passwordOne) || TextUtils.isEmpty(passwordOld) || TextUtils.isEmpty(password)) {
                        ToastUtils.show(LocaleController.getString(R.string.SystemErrorTryLater));
                        finishFragment();
                        return;
                    }
                    if (!passwordOne.equals(password.toString())) {
                        // ToastUtils.show(LocaleController.getString(R.string.DiffNewPayPasswordTips));

                        tvDesc.setTextColor(ColorUtils.getColor(R.color.text_red_color));
                        tvDesc.setText(LocaleController.getString(R.string.PasswordErrorTryAgain));
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                tvDesc.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
                                tvDesc.setText(LocaleController.getString(R.string.EmptyConfirmNewPayPasswordTips));
                            }
                        }, 1000);

                        clearText();
                        notEmptyTvCount = 0;
                        return;
                    }
                    passwordTwo = password.toString();
                    modifyPassword();
                } else if (type == TYPE_RESET_PASSWORD) {
                    if (step == 0) {
                        Bundle args = new Bundle();
                        args.putInt("type", type);
                        args.putInt("step", 1);
                        args.putString("password", password.toString().trim());
                        WalletPaymentPasswordActivity fragment = new WalletPaymentPasswordActivity(args);
                        presentFragment(fragment, true);
                        return;
                    }
                    if (TextUtils.isEmpty(passwordOne) || TextUtils.isEmpty(password)) {
                        ToastUtils.show(LocaleController.getString(R.string.SystemErrorTryLater));
                        finishFragment();
                        return;
                    }
                    if (!passwordOne.equals(password.toString())) {
                        // ToastUtils.show(LocaleController.getString(R.string.DiffNewPayPasswordTips));

                        tvDesc.setTextColor(ColorUtils.getColor(R.color.text_red_color));
                        tvDesc.setText(LocaleController.getString(R.string.PasswordErrorTryAgain));
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                tvDesc.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
                                tvDesc.setText(LocaleController.getString(R.string.SetPayPasswordTipsAgain));
                            }
                        }, 1000);

                        notEmptyTvCount = 0;
                        clearText();
                        return;
                    }
                    passwordTwo = password.toString();
                    resetPassword();
                }
            }
        });


    }


    private void checkOldPassword(String psd){

        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_PASSWORD_CHECK);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("payPassword", AesUtils.encrypt(psd));
        // builder.addParam("type", "");
        TLRPCWallet.TL_paymentTrans req = builder.build();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        clearText();
                        notEmptyTvCount = 0;
                        ToastUtils.show(LocaleController.getString(R.string.PaymentPasswordChangeFailed));

                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PaymentPasswordResBean> parse = TLJsonResolve.parse(result.data, PaymentPasswordResBean.class);
                        if (parse.isSuccess()) {
                            Bundle args = new Bundle();
                            args.putInt("type", type);
                            args.putInt("step", 1);
                            args.putString("password_old", psd);
                            WalletPaymentPasswordActivity fragment = new WalletPaymentPasswordActivity(args);
                            presentFragment(fragment, true);
                        } else {
                            clearText();
                            notEmptyTvCount = 0;
                            ExceptionUtils.handlePaymentPasswordException(parse.message);
                        }
                    }
                }
            }, 1000);
        });
        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        showDialog(progressDialog);
    }




    private void clearText() {
        for (TextView textView : mTvPasswords) {
            textView.setText("");
        }
    }


    private int notEmptyTvCount;

    private void initKeyboard() {
        GridLayoutManager layoutManager = new GridLayoutManager(getParentActivity(), 3);
        ListAdapter adapter = new ListAdapter(getParentActivity());

        keyboardList.setLayoutManager(layoutManager);
        keyboardList.setAdapter(adapter);
        keyboardList.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {

                if (position < 9 || position == 10) {
                    if (notEmptyTvCount == mTvPasswords.length) {
                        return;
                    }
                    for (TextView textView : mTvPasswords) {
                        if (TextUtils.isEmpty(textView.getText())) {
                            textView.setText(String.valueOf(mNumbers.get(position)));
                            notEmptyTvCount++;
                            break;
                        }
                    }
                } else if (position == 11) {
                    for (int i = mTvPasswords.length - 1; i >= 0; i--) {
                        if (!TextUtils.isEmpty(mTvPasswords[i].getText())) {
                            mTvPasswords[i].setText(null);
                            notEmptyTvCount--;
                            break;
                        }
                    }
                }

            }
        });

    }


    private String passwordOne;
    private String passwordTwo;
    private String passwordOld;


    private void setPassword() {
        PayPasswordReqBean bean = new PayPasswordReqBean();
        bean.setBusinessKey(Constants.KEY_PASSWORD_SET);
        bean.setUserId(getUserConfig().clientUserId);
        bean.setPayPassWord(AesUtils.encrypt(passwordOne.trim()));
        bean.setConfirmPayPassWord(AesUtils.encrypt(passwordTwo.trim()));
        bean.setType(0);
        bean.setSafetyCode(Constants.KEY_SAFETY_CODE);
        bean.setCode("");
        TLRPCWallet.TL_paymentTrans<PayPasswordReqBean> req = new TLRPCWallet.TL_paymentTrans();
        req.requestModel = bean;
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);

        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {

            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        ToastUtils.show(LocaleController.getString(R.string.PaymentPasswordSetupFailed));
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PaymentPasswordResBean> parse = TLJsonResolve.parse(result.data, PaymentPasswordResBean.class);
                        if (parse.isSuccess()) {
                            finishFragment();
                            ToastUtils.show(LocaleController.getString(R.string.PayPasswordSetSuccess));
                            getNotificationCenter().postNotificationName(NotificationCenter.paymentPasswordDidSet);
                        } else {
                            ExceptionUtils.handlePaymentPasswordException(parse.message);
                        }
                    }
                }
            });
        });
        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        showDialog(progressDialog);
    }

    private void modifyPassword() {
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_PASSWORD_MODIFY);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("payPassword", AesUtils.encrypt(passwordOne.trim()));
        builder.addParam("confirmPayPassWord", AesUtils.encrypt(passwordTwo.trim()));
        builder.addParam("oldPayPassWord", AesUtils.encrypt(passwordOld.trim()));
        builder.addParam("code", "");
        TLRPCWallet.TL_paymentTrans req = builder.build();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        ToastUtils.show(LocaleController.getString(R.string.PaymentPasswordChangeFailed));
                        finishFragment();
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PaymentPasswordResBean> parse = TLJsonResolve.parse(result.data, PaymentPasswordResBean.class);
                        if (parse.isSuccess()) {
                            ToastUtils.show(LocaleController.getString(R.string.PwdResetSuccessful));
                            finishFragment();
                        } else {
                            ExceptionUtils.handlePaymentPasswordException(parse.message);
                        }
                    }
                }
            }, 1000);
        });
        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        showDialog(progressDialog);
    }


    private void resetPassword() {
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_PASSWORD_RESET);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("payPassword", AesUtils.encrypt(passwordOne.trim()));
        builder.addParam("confirmPayPassWord", AesUtils.encrypt(passwordTwo.trim()));
        builder.addParam("safetyCode", Constants.KEY_SAFETY_CODE);
        builder.addParam("code", "");
        TLRPCWallet.TL_paymentTrans req = builder.build();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        ToastUtils.show(LocaleController.getString(R.string.ResetPaymentPasswordFailedTryLater));
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PaymentPasswordResBean> parse = TLJsonResolve.parse(result.data, PaymentPasswordResBean.class);
                        if (parse.isSuccess()) {
                            ToastUtils.show(LocaleController.getString(R.string.PayPasswordResetSuccess));
                            finishFragment();
                        } else {
                            ExceptionUtils.handlePaymentPasswordException(parse.message);
                        }
                    }
                }
            }, 1000);
        });
        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        showDialog(progressDialog);
    }


    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        getConnectionsManager().cancelRequestsForGuid(classGuid);
    }

    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));


    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return false;
        }

        @Override
        public int getItemCount() {
            return mNumbers.size();
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0: {
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_payment_password_number, parent, false);
                    break;
                }
                case 1:
                    view = new View(mContext);
                    break;
                case 2:
                    view = new View(mContext);
                    break;
                default: {
                    view = new View(mContext);
                    break;
                }
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    TextView tvNumber = holder.itemView.findViewById(R.id.btn_number);
                    ImageView ivDelete = holder.itemView.findViewById(R.id.iv_delete);
                    tvNumber.setText(String.valueOf(mNumbers.get(position)));
                    if (position == 11) {
                        tvNumber.setVisibility(View.GONE);
                        ivDelete.setVisibility(View.VISIBLE);
                    } else {
                        ivDelete.setVisibility(View.GONE);
                        tvNumber.setVisibility(View.VISIBLE);
                    }
                    break;
                }
                case 1: {

                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int i) {
            if (i == 9) {
                return 1;
            }
            return 0;
        }
    }


}
