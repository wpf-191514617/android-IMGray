package im.rightkinghts.ui.wallet.model;

public class PayPasswordReqBean {
    // businessKey 是 string 固定值 set_password
    // userId 是 number 用户id
    // payPassWord 是 string 支付密码
    // confirmPayPassWord 是 string 确认支付密码
    // type 是 number 类型(0:首次；1:第二次)
    // safetyCode 否 string 接口安全标识(type=1 必传)
    // code 否 string 短信验证码(type=1 必传)


    private String businessKey;
    private int userId;
    private String payPassWord;
    private String confirmPayPassWord;
    private int type;
    private String safetyCode;
    private String code;

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPayPassWord() {
        return payPassWord;
    }

    public void setPayPassWord(String payPassWord) {
        this.payPassWord = payPassWord;
    }

    public String getConfirmPayPassWord() {
        return confirmPayPassWord;
    }

    public void setConfirmPayPassWord(String confirmPayPassWord) {
        this.confirmPayPassWord = confirmPayPassWord;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getSafetyCode() {
        return safetyCode;
    }

    public void setSafetyCode(String safetyCode) {
        this.safetyCode = safetyCode;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
