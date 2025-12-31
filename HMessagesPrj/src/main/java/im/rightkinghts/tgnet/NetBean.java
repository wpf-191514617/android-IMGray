package im.rightkinghts.tgnet;

public class NetBean {
    /**
     * dName 组节点  仅游戏盾代理连接时有效
     * dDomain ip地址
     * dPort 端口
     */
    private String dName;
    private String dDomain;
    private String dPort;

    public NetBean(String dName, String dDomain, String dPort) {
        this.dName = dName;
        this.dDomain = dDomain;
        this.dPort = dPort;
    }

    String getdName() {
        return dName;
    }

    public String getdDomain() {
        return dDomain;
    }

    public String getdPort() {
        return dPort;
    }
}
