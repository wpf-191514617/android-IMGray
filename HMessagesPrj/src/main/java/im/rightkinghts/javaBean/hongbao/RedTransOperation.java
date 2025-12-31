package im.rightkinghts.javaBean.hongbao;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/9 17:17
 * @description: 关于红包和转账的相关操作
 */
public class RedTransOperation {

    private String serialCode;      // 转帐编号(必填)
    private String userId;          // 用户信息(必填)
    private String groups;          // 群id
    private String nonceStr;        // 随机字符串(必填)
    private String businessKey;     // 路由识别编码(必填)：（receive_red_v2   接收红包）（check_red  检测红包状态）（red_details  获取红包的详情）
    private String version;         // 版本号

    public RedTransOperation(String serialCode, String userId, String nonceStr, String businessKey, String version) {
        this.serialCode = serialCode;
        this.userId = userId;
        this.nonceStr = nonceStr;
        this.businessKey = businessKey;
        this.version = version;
    }

    public RedTransOperation(String serialCode, String userId, String groups, String nonceStr, String businessKey, String version) {
        this.serialCode = serialCode;
        this.userId = userId;
        this.groups = groups;
        this.nonceStr = nonceStr;
        this.businessKey = businessKey;
        this.version = version;
    }

    public String getGroups() {
        return groups;
    }

    public void setGroups(String groups) {
        this.groups = groups;
    }

    public String getSerialCode() {
        return serialCode;
    }

    public void setSerialCode(String serialCode) {
        this.serialCode = serialCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNonceStr() {
        return nonceStr;
    }

    public void setNonceStr(String nonceStr) {
        this.nonceStr = nonceStr;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
