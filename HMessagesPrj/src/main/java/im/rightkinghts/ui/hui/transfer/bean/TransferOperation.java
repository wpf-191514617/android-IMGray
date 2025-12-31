package im.rightkinghts.ui.hui.transfer.bean;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/9 17:17
 * @description: 接收、退款
 */
public class TransferOperation {

    private String serialCode;      // 转帐编号(必填)
    private String userId;          // 用户信息(必填)
    private String nonceStr;        // 随机字符串(必填)
    private String businessKey;     // 路由识别编码(必填)：cancel_carry_over:退还转账  rob_carry_over:接收转账
    private String version;         // 版本号


    public TransferOperation(String serialCode, String userId, String nonceStr, String businessKey, String version) {
        this.serialCode = serialCode;
        this.userId = userId;
        this.nonceStr = nonceStr;
        this.businessKey = businessKey;
        this.version = version;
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
