package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.TextCell;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletManagementActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {


    private TextCell passwordCell;


    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.paymentPasswordDidSet);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.paymentPasswordDidSet);
    }


    @Override
    public View createView(Context context) {

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_actions_layout, null);

        initActionBar();

        initViews();

        if (getWalletController().getAccountInfo() == null) {
            loadWalletInfo();
        }

        return fragmentView;
    }


    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.WalletManagement));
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


    private void initViews() {
        passwordCell = fragmentView.findViewById(R.id.passwordCell);
        setPasswordCell();

        passwordCell.setBackground(Theme.getSelectorDrawable(false));
        passwordCell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getWalletController().getAccountInfo() == null) {
                    return;
                }
                if (getWalletController().getAccountInfo().hasPaypassword()) {
                    Bundle args = new Bundle();
                    args.putInt("step", 0);
                    args.putInt("type", WalletPaymentPasswordActivity.TYPE_MODIFY_PASSWORD);
                    presentFragment(new WalletPaymentPasswordActivity(args));
                } else {
                    Bundle args = new Bundle();
                    args.putInt("step", 0);
                    args.putInt("type", WalletPaymentPasswordActivity.TYPE_SET_PASSWORD);
                    presentFragment(new WalletPaymentPasswordActivity(args));
                }
            }
        });

    }

    private void setPasswordCell() {
        if (getWalletController().getAccountInfo() != null) {
            if (getWalletController().getAccountInfo().hasPaypassword()) {
                passwordCell.setText(R.mipmap.profile_shareout, LocaleController.getString(R.string.ModifyPayPassword), true, false);
            } else {
                passwordCell.setText(R.mipmap.profile_shareout, LocaleController.getString(R.string.SetPayPassword), true, false);
            }
        }
    }


    private void loadWalletInfo() {
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {

            if (error != null) {
                ExceptionUtils.handleGetAccountInfoError(error.text);
            } else if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                createWallet();
            } else {
                TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                if (model.isSuccess()) {
                    WalletAccountInfo accountInfo = model.model;
                    getWalletController().setAccountInfo(accountInfo);

                    WalletConfigBean.setWalletAccountInfo(accountInfo);
                    WalletConfigBean.setConfigValue(model.model.getRiskList());
                    setPasswordCell();
                } else {
                    ExceptionUtils.handleGetAccountInfoError(model.message);
                }
            }
        })), classGuid);
    }

    private void createWallet() {
        TLRPCWallet.TL_createAccount req = new TLRPCWallet.TL_createAccount();

        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    if (error != null) {
                        ToastUtils.show(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentAccountInfo) {
                        TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                        if (model.isSuccess()) {
                            WalletAccountInfo accountInfo = model.model;
                            WalletConfigBean.setWalletAccountInfo(accountInfo);
                            WalletConfigBean.setConfigValue(model.model.getRiskList());
                            getWalletController().setAccountInfo(accountInfo);
                            setPasswordCell();
                        } else {
                            ExceptionUtils.handleCreateAccountError(model.message);
                        }
                    }
                }
            });

        }), classGuid);
    }


    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.paymentPasswordDidSet) {
            if (getWalletController().getAccountInfo() != null) {
                getWalletController().getAccountInfo().setIsSetPayWord("1");
                setPasswordCell();
            }
        }
    }
}
