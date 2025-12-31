package im.rightkinghts.ui.hui.wallet_public.bean;

import java.util.List;

import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.utils.number.MoneyUtil;
import im.rightkinghts.ui.utils.number.NumberUtil;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/10 15:43
 * last-modify-date:  2019/12/10 15:43
 * description: 钱包配置信息 {@link im.rightkinghts.ui.hui.wallet_public.controller.WalletController}
 */
public class WalletConfigBean {

    private static volatile WalletConfigBean[] Instance = new WalletConfigBean[UserConfig.MAX_ACCOUNT_COUNT];

    public static WalletConfigBean getInstance() {
        return getInstance(UserConfig.selectedAccount);
    }

    public static WalletConfigBean getInstance(int num) {
        WalletConfigBean localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (WalletConfigBean.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new WalletConfigBean(num);
                }
            }
        }
        return localInstance;
    }

    //当前选择的账号
    private int currentAccount;

    //支付费率(手续费)
    private double payRate;

    //交易单价
    private double transUnitPrice;

    //每一笔交易中的最低购买数量
    private int buyMinCountOneTrade;
    //当日最高可购金额
    private double buyMaxMoneyOneDay;
    //购买付款时间期限
    private int buyPayTermTime;

    //每一笔交易中的最低出售数量
    private int sellMinCountOneTrade;
    //当日出售最多出售笔数
    private int sellMaxCountOneDay;
    //当日出售最多出售金额
    private double sellMaxMoneyOneDay;

    //放币时间期限
    private int putCoinsTermTime;

    //红包 每日最多发红包个数
    private int redPacketMaxCountOneDay;
    //红包 每日最多发红包个数
    private double redPacketMaxMoneyOneDay;
    //红包 单个红包的最大金额
    private double redPacketMaxMoneySingleTime;

    //转账 单次转账的最大金额
    private double transferMaxMoneySingleTime;

    //当日最多取消订单次数
    private int cancelMaxAllowCountsOneDay;

    //账户如果被冻结了,这表示冻结的时长,默认为30分钟
    private int forzenTime;

    //支付密码错误时,最多允许用户在一定时间内连续输入支付密码的错误次数,之后将被冻结
    private int forzenPayPasswordInputWrongTimes;

    //账户如果被限制交易,这表示限制交易的时长,默认为30分钟
    private int tradeLimitTime;

    //发布交易时,最多允许用户在一定时间内连续输入支付密码的错误次数,之后将被限制交易
    private int tradePayPasswordInputWrongTimes;

    /**
     * freezeOthers : 0
     * isSetPayWord : 1
     * otherAmount : 0
     * status : 1
     * userName :
     */

    //电子货币 冻结金额(单位：分)
    private double freezeOthers;
    //是否设置支付密码：0:未设置：1：已设置；
    private String isSetPayWord;
    //可用电子货币金额(单位：分)
    private double otherAmount;
    //账户状态：0冻结 ；1正常：
    private int status;
    //用户名字
    private String userName;
    //基础认证状态 -1:未认证 0待审核；1：通过；2：未通过；需要重新填写
    private int basicsStatus;
    //高级认证状态 -1:未认证 0待审核；1：通过；2：未通过；需要重新填写
    private int seniorStatus;
    //银行卡绑定状态 -1:未绑定 0待审核；1：通过；2：未通过；需要重新填写
    private int bindBankStatus;
    //账户信息：0:用户；1：商户
    private int type;
    //现金余额（单位：分）
    private double cashAmount;
    //已经冻结的现金（单位：分）
    private double frozenCash;


    private WalletConfigBean(int currentAccount) {
        this.currentAccount = currentAccount;
    }

    /**
     * 获取普通用户认证状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getAuthNormalStatus() {
        return basicsStatus;
    }

    /**
     * 判断用户普通认证是否通过
     *
     * @return true：通过  false：未通过
     */
    public boolean isAuthNormalEnable() {
        return getAuthNormalStatus() == 1;
    }

    /**
     * 获取高级用户认证状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getAuthVipStatus() {
        return seniorStatus;
    }

    /**
     * 获取用户绑定银行卡状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getBindBankStatus() {
        return bindBankStatus;
    }

    /**
     * 判断用户绑定的银行卡是否已经通过认证
     *
     * @return true：通过  false：未通过
     */
    public boolean isBindBankCardEnable() {
        return getBindBankStatus() == 1;
    }

    /**
     * 获取用户角色信息
     *
     * @return 0:用户；1：商户
     */
    public int getUserRollType() {
        return type;
    }

    /**
     * 检测用户是否已经设置过支付密码
     *
     * @return true:已经设置了  false:未设置-
     */
    public boolean hasSetPayPassword() {
        return "1".equals(isSetPayWord);
    }

    /**
     * 支付费率(手续费)
     */
    public double getPayRate() {
        return payRate;
    }

    /**
     * 每一笔交易中的最低购买数量
     */
    public int getBuyMinCountOneTrade() {
        return buyMinCountOneTrade;
    }

    /**
     * 交易单价
     */
    public double getTransUnitPrice() {
        return transUnitPrice;
    }

    /**
     * 当日最高可购金额
     */
    public double getBuyMaxMoneyOneDay() {
        return buyMaxMoneyOneDay;
    }

    /**
     * 当日出售最多出售笔数
     */
    public int getSellMaxCountOneDay() {
        return sellMaxCountOneDay;
    }

    /**
     * 当日出售最多出售金额
     */
    public double getSellMaxMoneyOneDay() {
        return sellMaxMoneyOneDay;
    }

    /**
     * 红包 每日最多发红包个数
     */
    public int getRedPacketMaxCountOneDay() {
        return redPacketMaxCountOneDay;
    }

    /**
     * 红包 每日最多发红包个数
     */
    public double getRedPacketMaxMoneyOneDay() {
        return redPacketMaxMoneyOneDay;
    }

    /**
     * 红包 单个红包的最大金额 单位：分
     */
    public double getRedPacketMaxMoneySingleTime() {
        return redPacketMaxMoneySingleTime;
    }

    /**
     * 转账 单次转账的最大金额 单位：分
     */
    public double getTransferMaxMoneySingleTime() {
        return transferMaxMoneySingleTime;
    }

    /**
     * 当日最多取消订单次数
     */
    public int getCancelMaxAllowCountsOneDay() {
        return cancelMaxAllowCountsOneDay;
    }

    /**
     * 购买付款时间期限
     */
    public int getBuyPayTermTime() {
        return buyPayTermTime;
    }

    /**
     * 最低出售数量
     */
    public int getSellMinCountOneTrade() {
        return sellMinCountOneTrade;
    }

    /**
     * 放币时间期限
     */
    public int getPutCoinsTermTime() {
        return putCoinsTermTime;
    }

    /**
     * 可用电子货币金额(单位：分)
     * 这个版本使用的是现金，请使用{@link #getCashAmount()} or {@link #getCashAmountStandard()}
     */
    @Deprecated
    public double getOtherAmount() {
        return otherAmount;
    }

    /**
     * 格式化后的可用电子货币金额(单位：分)  1,000.00这样的格式
     * 这个版本使用的是现金，请使用{@link #getCashAmount()} or {@link #getCashAmountStandard()}
     */
    @Deprecated
    public String getOtherAmountStandard() {
        return MoneyUtil.formatToString(NumberUtil.replacesSientificE(otherAmount / 100, 2), 2);
    }

    /**
     * 获取去除格式化之后的可用电子货币金额 格式: 10000.00
     * 这个版本使用的是现金，请使用{@link #getCashAmount()} or {@link #getCashAmountStandard()}
     */
    @Deprecated
    public String getOtherAmountWithoutSientificE() {
        return NumberUtil.replacesSientificE(otherAmount / 100, 2);
    }

    /**
     * 获取现金余额（单位：分）
     */
    public double getCashAmount() {
        return cashAmount;
    }

    /**
     * 获取标准格式的现金余额  1,000.00  （单位：元）
     */
    public String getCashAmountStandard() {
        return MoneyUtil.formatToString(cashAmount / 100, 2);
    }

    /**
     * 获取冻结的现金金额（单位：分）
     */
    public double getFrozenCash() {
        return frozenCash;
    }

    /**
     * 获取标准格式的现金余额  1,000.00  （单位：元）
     */
    public String getFrozenCashStandard() {
        return MoneyUtil.formatToString(frozenCash / 100, 2);
    }

    /**
     * 账户状态：0冻结 ；1正常：
     */
    public int getStatus() {
        return status;
    }

    /**
     * 用户名字
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 电子货币 冻结金额(单位：分)
     */
    public double getFreezeOthers() {
        return freezeOthers;
    }

    /**
     * 获取账户如果被冻结了,这表示冻结的时长,默认为30分钟
     */
    public int getForzenTime() {
        return forzenTime == 0 ? 30 : forzenTime;
    }

    /**
     * 获取支付密码错误时,最多允许用户在一定时间内连续输入支付密码的错误次数,之后将被冻结
     */
    public int getForzenPayPasswordInputWrongTimes() {
        return forzenPayPasswordInputWrongTimes == 0 ? 5 : forzenPayPasswordInputWrongTimes;
    }

    /**
     * 获取账户如果被限制交易,这表示限制交易的时长,默认为30分钟
     */
    public int getTradeLimitTime() {
        return tradeLimitTime == 0 ? 30 : tradeLimitTime;
    }

    /**
     * 获取发布交易时,最多允许用户在一定时间内连续输入支付密码的错误次数,之后将被限制交易
     */
    public int getTradePayPasswordInputWrongTimes() {
        return tradePayPasswordInputWrongTimes == 0 ? 5 : tradePayPasswordInputWrongTimes;
    }


    public static void setWalletAccountInfo(WalletAccountInfo walletAccountInfo) {
        if (walletAccountInfo != null) {
            getInstance().basicsStatus = walletAccountInfo.getAuthNormalStatus();
            getInstance().seniorStatus = walletAccountInfo.getAuthVipStatus();
            getInstance().bindBankStatus = walletAccountInfo.getBindBankStatus();
            getInstance().isSetPayWord = walletAccountInfo.getIsSetPayWord();
            getInstance().type = walletAccountInfo.getUserRollType();
            getInstance().freezeOthers = walletAccountInfo.getFreezeOthers();
            getInstance().otherAmount = walletAccountInfo.getOtherAmount();
            getInstance().userName = walletAccountInfo.getUserName();
            getInstance().status = walletAccountInfo.getStatus();
            getInstance().cashAmount = walletAccountInfo.getCashAmount();
            getInstance().frozenCash = walletAccountInfo.getFrozenCash();
        }
    }

    public static void setConfigValue(List<Bean> list) {
        if (list == null) return;
        for (Bean b : list) {
            if (b != null) {
                String value = b.ruleValue;
                Double valueD;
                try {
                    valueD = Double.parseDouble(value);
                } catch (Exception e) {
                    valueD = 0.00;
                }
                switch (b.ruleCode) {
                    //支付费率
                    case "basis_pay_rate":
                        if (valueD == 0.00) {
                            valueD = 0.01;
                        }
                        getInstance().payRate = valueD;
                        break;

                    //交易单价（分）
                    case "basis_trans_price":
                        if (valueD == 0.00) {
                            valueD = 100.00;
                        }
                        getInstance().transUnitPrice = valueD;
                        break;

                    //最低购买数量
                    case "buy_min_money":
                        if (valueD == 0.00) {
                            valueD = 50.00;
                        }
                        getInstance().buyMinCountOneTrade = valueD.intValue();
                        break;
                    //当日最高可购金额
                    case "buy_day_max_money":
                        if (valueD == 0.00) {
                            valueD = 50000.00;
                        }
                        getInstance().buyMaxMoneyOneDay = valueD;
                        break;
                    //购买付款期限(分钟)
                    case "basis_pay_time":
                        if (valueD == 0.00) {
                            valueD = 30.00;
                        }
                        getInstance().buyPayTermTime = valueD.intValue();
                        break;

                    //最低出售数量
                    case "sell_min_money":
                        if (valueD == 0.00) {
                            valueD = 50.00;
                        }
                        getInstance().sellMinCountOneTrade = valueD.intValue();
                        break;
                    //当日出售最多出售笔数
                    case "sell_day_max_count":
                        if (valueD == 0.00) {
                            valueD = 50.00;
                        }
                        getInstance().sellMaxCountOneDay = valueD.intValue();
                        break;
                    //当日出售最多出售金额
                    case "sell_day_max_money":
                        if (valueD == 0.00) {
                            valueD = 50000.00;
                        }
                        getInstance().sellMaxMoneyOneDay = valueD;
                        break;
                    //出售放币期限(分钟)
                    case "basis_issue_time":
                        if (valueD == 0.00) {
                            valueD = 120.00;
                        }
                        getInstance().putCoinsTermTime = valueD.intValue();
                        break;

                    //每日发红包个数
                    case "red_day_max_count":
                        if (valueD == 0.00) {
                            valueD = 50.00;
                        }
                        getInstance().redPacketMaxCountOneDay = valueD.intValue();
                        break;
                    //每日发红包额度
                    case "red_day_max_money":
                        if (valueD == 0.00) {
                            valueD = 50000.00;
                        }
                        getInstance().redPacketMaxMoneyOneDay = valueD;
                        break;

                    //当日取消订单次数限制
                    case "cancel_day_num":
                        if (valueD == 0.00) {
                            valueD = 5.00;
                        }
                        getInstance().cancelMaxAllowCountsOneDay = valueD.intValue();
                        break;

                    //单次红包的最大金额
                    case "red_once_max_money":
                        getInstance().redPacketMaxMoneySingleTime = valueD.intValue();
                        break;

                    //单次转账的最大金额
                    case "transfer_once_max_money":
                        getInstance().transferMaxMoneySingleTime = valueD.intValue();
                        break;
//                    case "pay_rate":
//                        getInstance().payRate = valueD;
//                        break;
//                    case "buy_num":
//                        getInstance().minBuyCount = valueD.intValue();
//                        break;
//                    case "buy_price":
//                        getInstance().buyPrice = valueD.intValue();
//                        break;
//                    case "pay_time":
//                        if (valueD == 0.00) {
//                            valueD = 30.00;
//                        }
//                        getInstance().payTermTime = valueD.intValue();
//                        break;
//                    case "sell_price":
//                        getInstance().sellPrice = valueD.intValue();
//                        break;
//                    case "sell_num":
//                        getInstance().minSellCount = valueD.intValue();
//                        break;
//                    case "sell_time":
//                        if (valueD == 0.00) {
//                            valueD = 120.00;
//                        }
//                        getInstance().putCoinsTermTime = valueD.intValue();
//                        break;
                }
            }
        }
    }


    public static class Bean {

        /**
         * ruleCode : pay_rate
         * ruleValue : 0.01
         */
        private String ruleCode;
        private String ruleValue;

        public String getRuleCode() {
            return ruleCode;
        }

        public void setRuleCode(String ruleCode) {
            this.ruleCode = ruleCode;
        }

        public String getRuleValue() {
            return ruleValue;
        }

        public void setRuleValue(String ruleValue) {
            this.ruleValue = ruleValue;
        }
    }
}
