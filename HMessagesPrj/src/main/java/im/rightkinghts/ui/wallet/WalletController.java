package im.rightkinghts.ui.wallet;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.BaseController;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;


/**
 * 钱包相关控制类
 */
public class WalletController extends BaseController {


    private static volatile WalletController[] Instance = new WalletController[UserConfig.MAX_ACCOUNT_COUNT];


    public static WalletController getInstance(int num) {
        WalletController localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (WalletController.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new WalletController(num);
                }
            }
        }
        return localInstance;
    }


    private final Object sync = new Object();
    private WalletAccountInfo accountInfo;


    public WalletController(int num) {
        super(num);
    }

    public void cleanup() {
        accountInfo = null;
    }


    public void setAccountInfo(WalletAccountInfo newAccountInfo) {
        synchronized (sync) {
            accountInfo = newAccountInfo;
        }
    }

    @Nullable
    public WalletAccountInfo getAccountInfo() {
        synchronized (sync) {
            return accountInfo;
        }
    }


}
