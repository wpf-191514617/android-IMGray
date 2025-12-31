package im.rightkinghts.messenger;

import android.content.SharedPreferences;

import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.wallet.WalletController;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version 1.0
 * @date 2019/11/26 16:38
 * @description 账户实例
 * <p>
 * <methods:>
 * 获取消息控制器的         getMessagesControllers
 * 获取消息存储控制器        getMessagesStorage
 * 获取联系人控制器         getContactsController
 * 获取媒体数据控制器     getMediaDataController
 * 获取链接管理器          getConnectionsManager
 * 获取通知控制器          getNotifiactionsController
 * 获取通知中心实例         getNotificationsCenter
 * 获取地理位置控制器        getLocationController
 * <p>
 * 获取用户配置信息         getUserConfig
 * 获取下载控制器          getDownloadController
 * <p>
 * 获取消息发送辅助类   getSendMessagesHelper
 * 获取私密聊天辅助类   getSecretChatHelper
 * <p>
 * 获取状态控制器     getStatsController
 * 获取文件下载器     getFileLoader
 * getFileRefController
 * <p>
 * 获取通知设置      getNotificationsSettings
 */
public class AccountInstance {

    // 当前账户实例索引
    private int currentAccount;

    private static volatile AccountInstance[] Instance = new AccountInstance[UserConfig.MAX_ACCOUNT_COUNT];

    // 根据索引获取账户的实例
    public static AccountInstance getInstance(int num) {
        AccountInstance localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (AccountInstance.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new AccountInstance(num);
                }
            }
        }
        return localInstance;
    }

    public AccountInstance(int instance) {
        currentAccount = instance;
    }

    public MessagesController getMessagesController() {
        return MessagesController.getInstance(currentAccount);
    }

    public MessagesStorage getMessagesStorage() {
        return MessagesStorage.getInstance(currentAccount);
    }

    public ContactsController getContactsController() {
        return ContactsController.getInstance(currentAccount);
    }

    public MediaDataController getMediaDataController() {
        return MediaDataController.getInstance(currentAccount);
    }

    public ConnectionsManager getConnectionsManager() {
        return ConnectionsManager.getInstance(currentAccount);
    }

    public NotificationsController getNotificationsController() {
        return NotificationsController.getInstance(currentAccount);
    }

    public NotificationCenter getNotificationCenter() {
        return NotificationCenter.getInstance(currentAccount);
    }

    public LocationController getLocationController() {
        return LocationController.getInstance(currentAccount);
    }

    public UserConfig getUserConfig() {
        return UserConfig.getInstance(currentAccount);
    }

    public DownloadController getDownloadController() {
        return DownloadController.getInstance(currentAccount);
    }

    public SendMessagesHelper getSendMessagesHelper() {
        return SendMessagesHelper.getInstance(currentAccount);
    }

    public SecretChatHelper getSecretChatHelper() {
        return SecretChatHelper.getInstance(currentAccount);
    }

    public StatsController getStatsController() {
        return StatsController.getInstance(currentAccount);
    }

    public FileLoader getFileLoader() {
        return FileLoader.getInstance(currentAccount);
    }

    public FileRefController getFileRefController() {
        return FileRefController.getInstance(currentAccount);
    }

    public SharedPreferences getNotificationsSettings() {
        return MessagesController.getNotificationsSettings(currentAccount);
    }

    public WalletController getWalletController() {
        return WalletController.getInstance(currentAccount);
    }
}
