package im.rightkinghts.javaBean;

import java.io.Serializable;

/**
 * shareinstall分享链接参数
 */
public class ShareInstallConfigBean implements Serializable {
    private String ProxyUid;
    private long AccessHash;
    private String UserName;

    public ShareInstallConfigBean(String proxyUid, long accessHash) {
        ProxyUid = proxyUid;
        AccessHash = accessHash;
    }

    public ShareInstallConfigBean(String proxyUid, long accessHash, String userName) {
        ProxyUid = proxyUid;
        AccessHash = accessHash;
        UserName = userName;
    }

    public String getProxyUid() {
        return ProxyUid;
    }

    public void setProxyUid(String proxyUid) {
        ProxyUid = proxyUid;
    }

    public long getAccessHash() {
        return AccessHash;
    }

    public void setAccessHash(long accessHash) {
        AccessHash = accessHash;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    @Override
    public String toString() {
        return "ShareInstallConfigBean{" +
                "ProxyUid='" + ProxyUid + '\'' +
                ", AccessHash=" + AccessHash +
                ", UserName='" + UserName + '\'' +
                '}';
    }
}
