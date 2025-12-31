package im.rightkinghts.messenger;

import im.rightkinghts.tgnet.ConnectionsManager;
/**
 * Copyright (C), 2019
 * <p>
 * @version      1.0
 * @date  2019/11/26 16:18
 * @description
 *      APP 内部控制器基类
 *
 */
public class BaseController {

    /**
     * currentAccount：当前选中的用户 标识
     * parentAccountInstance：
     */
    protected int currentAccount;
    private AccountInstance parentAccountInstance;

    public BaseController(int num) {
        parentAccountInstance = AccountInstance.getInstance(num);
        currentAccount = num;
    }

    protected AccountInstance getAccountInstance() {
        return parentAccountInstance;
    }

    protected MessagesController getMessagesController() {
        return parentAccountInstance.getMessagesController();
    }

    protected ContactsController getContactsController() {
        return parentAccountInstance.getContactsController();
    }

    protected MediaDataController getMediaDataController() {
        return parentAccountInstance.getMediaDataController();
    }

    protected ConnectionsManager getConnectionsManager() {
        return parentAccountInstance.getConnectionsManager();
    }

    protected LocationController getLocationController() {
        return parentAccountInstance.getLocationController();
    }

    protected NotificationsController getNotificationsController() {
        return parentAccountInstance.getNotificationsController();
    }

    protected NotificationCenter getNotificationCenter() {
        return parentAccountInstance.getNotificationCenter();
    }

    protected UserConfig getUserConfig() {
        return parentAccountInstance.getUserConfig();
    }

    protected MessagesStorage getMessagesStorage() {
        return parentAccountInstance.getMessagesStorage();
    }

    protected DownloadController getDownloadController() {
        return parentAccountInstance.getDownloadController();
    }

    protected SendMessagesHelper getSendMessagesHelper() {
        return parentAccountInstance.getSendMessagesHelper();
    }

    protected SecretChatHelper getSecretChatHelper() {
        return parentAccountInstance.getSecretChatHelper();
    }

    protected StatsController getStatsController() {
        return parentAccountInstance.getStatsController();
    }

    protected FileLoader getFileLoader() {
        return parentAccountInstance.getFileLoader();
    }

    protected FileRefController getFileRefController() {
        return parentAccountInstance.getFileRefController();
    }
}