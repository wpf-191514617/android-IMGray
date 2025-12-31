package im.rightkinghts.javaBean.hongbao;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/7 11:36
 * @description: 统一订单基类 ，所有订单必须填写
 */
public class UnifyBean {

    /**
     * 交易的类型：
     * TRADE_TRANSF_TYPE: 转账类型
     * TRADE_REDPKG_TYPE：红包类型
     *
     * @see #tradeType
     */
    public static final String TRADE_TRANSF_TYPE = "0";
    public static final String TRADE_REDPKG_TYPE = "1";


    /**
     * 发送红包类型
     * <p>
     * REDPKG_PERSON_TYPE           单聊发送红包
     * <p>
     * REDPKG_GROUP_TYPE            群里发送红包{包括普通红包和随机红包}
     * REDPKG_GROUP_PERSON_TYPE     群里发送专属红包
     * <p>
     */
    public static final String REDPKG_PERSON_TYPE = "0";
    public static final String REDPKG_GROUP_TYPE = "1";
    public static final String REDPKG_GROUP_PERSON_TYPE = "2";


    /**
     * 红包金额分配方式：
     * <p>
     * REDPKG_SEND_FIXAMOUNT_TYPE：  所有红包金额固定
     * REDPKG_SEND_RANDOM_TYPE：     所有红包金额随机
     */
    public static final String REDPKG_SEND_FIXAMOUNT_TYPE = "0";
    public static final String REDPKG_SEND_RANDOM_TYPE = "1";


    /**
     * business key 业务键
     * <p>
     * BUSINESS_KEY_REDPACKET：          发送红包
     * BUSINESS_KEY_REDPACKET_RECEIVE：  抢红包
     * BUSINESS_KEY_REDPACKET_CHECK：    检测红包状态
     * BUSINESS_KEY_REDPACKET_DETAIL：   查询红包详情
     * BUSINESS_KEY_REDPACKET_RECORDS：  查询红包记录
     * <p>
     * BUSINESS_KEY_TRANSFER：           发送转账
     * BUSINESS_KEY_TRANSFER_CHECK：     查询转账
     * BUSINESS_KEY_TRANSFER_REFUSE：    退还转账
     * BUSINESS_KEY_TRANSFER_RECEIVE：   接收转账
     */
    public static final String BUSINESS_KEY_REDPACKET = "unified_order_red";
    public static final String BUSINESS_KEY_REDPACKET_RECEIVE = "receive_red_v2";
    public static final String BUSINESS_KEY_REDPACKET_CHECK = "check_red";
    public static final String BUSINESS_KEY_REDPACKET_DETAIL = "red_details";
    public static final String BUSINESS_KEY_REDPACKET_RECORDS = "red_records";

    public static final String BUSINESS_KEY_TRANSFER = "unified_order_carry_over";
    public static final String BUSINESS_KEY_TRANSFER_CHECK = "carry_over_details";
    public static final String BUSINESS_KEY_TRANSFER_REFUSE = "cancel_carry_over";
    public static final String BUSINESS_KEY_TRANSFER_RECEIVE = "rob_carry_over";


    /**
     * api version 接口版本
     * <p>
     * REDPACKET_TRANSFER_API_VERSION：
     * REDPACKET_TRANSFER_API_VERSION_TEMP:
     */
    public static final String API_VERSION = "0.0.1";
    public static final String REDPACKET_TRANSFER_API_VERSION = "1";
    public static final String REDPACKET_TRANSFER_API_VERSION_TEMP = "2.0.1";

    private String outTradeNo;             // 商户订单号(必填)
    private String nonceStr;               // 随机字符串(必填)
    private String body;                   // 具体交易的描述(必填)
    private String detail;                 // 商品详情
    private String attach;                 // 附加数据
    private String totalFee;               // 总金额(必填)(单位分)
    private String remarks;                // 红包备注 (tradeType:1必填项)
    private String initiator;              // 发起者或买方用户ID(必填)
    private String tradeType;              // 交易类型(0转账 1发红包 2冻结(IM无显示) 3交易 4平台维护帐(IM无显示) ；5：扫码付款、6：游戏) (必填)
    private String payPassWord;            // 支付密码(AES加密)
    private String businessKey;            // 路由识别编码(必填)：add_pay_trading_order
    private String version;                // 版本号
    private String recipient;              // 红包或者转账接受对象

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getAttach() {
        return attach;
    }

    public void setAttach(String attach) {
        this.attach = attach;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public String getNonceStr() {
        return nonceStr;
    }

    public void setNonceStr(String nonceStr) {
        this.nonceStr = nonceStr;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(String totalFee) {
        this.totalFee = totalFee;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public String getInitiator() {
        return initiator;
    }

    public void setInitiator(String initiator) {
        this.initiator = initiator;
    }

    public String getPayPassWord() {
        return payPassWord;
    }

    public void setPayPassWord(String payPassWord) {
        this.payPassWord = payPassWord;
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
