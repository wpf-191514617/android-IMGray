package im.rightkinghts.ui.hui.wallet_public.bean;

import android.text.TextUtils;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

import im.rightkinghts.ui.utils.number.NumberUtil;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * author: X
 * version: 1.0
 * create-date: 2019/12/4 20:30
 * description: 钱包账户信息,进入钱包首页保存一次,建议使用{@link im.rightkinghts.ui.hui.wallet_public.controller.WalletController#getInstance()}来获取相应的数据
 */
public class WalletAccountInfo {

    @IntDef(flag = true, value = {AUTH_CHECKING, AUTH_SUCCESS, AUTH_FAILED, AUTH_NONCE})
    @Retention(RetentionPolicy.SOURCE)
    private @interface CheckStatus {
    }

    private static final int AUTH_CHECKING = 0;
    private static final int AUTH_SUCCESS = 1;
    private static final int AUTH_FAILED = 2;
    private static final int AUTH_NONCE = -1;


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
    //基础认证状态 0待审核；1：通过；2：未通过；需要重新填写 为空则未认证
    private String basicsStatus;
    //高级认证状态 0待审核；1：通过；2：未通过；需要重新填写 为空则未认证
    private String seniorStatus;
    //银行卡绑定状态 0待审核；1：通过；2：未通过；需要重新填写 为空则未绑定
    private String bindBankStatus;
    //账户信息：0:用户；1：商户
    private Integer type;
    //现金余额（单位：分）
    private String cashAmount;
    //已经冻结的现金（单位：分）
    private String frozenCash;
    //风控参数
    private List<WalletConfigBean.Bean> riskList;

    public double getFreezeOthers() {
        return freezeOthers;
    }

    public String getIsSetPayWord() {
        return isSetPayWord;
    }

    public void setIsSetPayWord(String isSetPayWord) {
        this.isSetPayWord = isSetPayWord;
    }

    /**
     * 这个版本使用的是现金，请使用{@link #getCashAmount()}
     */
    @Deprecated
    public double getOtherAmount() {
        return otherAmount;
    }

    /**
     * 获取现金余额（单位：分）
     */
    public double getCashAmount() {
        if (NumberUtil.isNumber(cashAmount)){
            return Double.parseDouble(cashAmount);
        }
        return 0.0;
    }

    /**
     * 获取冻结的现金金额（单位：分）
     */
    public double getFrozenCash() {
        if (NumberUtil.isNumber(frozenCash)){
            return Double.parseDouble(frozenCash);
        }
        return 0.0;
    }

    public int getStatus() {
        return status;
    }

    public String getUserName() {
        return userName;
    }

    /**
     * 获取普通用户认证状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getAuthNormalStatus() {
        int state = -1;
        if (!TextUtils.isEmpty(basicsStatus)) {
            state = Integer.valueOf(basicsStatus);
        }
        return state;
    }

    /**
     * 获取高级用户认证状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getAuthVipStatus() {
        int state = -1;
        if (!TextUtils.isEmpty(seniorStatus)) {
            state = Integer.valueOf(seniorStatus);
        }
        return state;
    }

    /**
     * 获取用户绑定银行卡状态
     *
     * @return -1:则未认证 0待审核；1：通过；2：未通过；需要重新填写
     */
    public int getBindBankStatus() {
        int state = -1;
        if (!TextUtils.isEmpty(bindBankStatus)) {
            state = Integer.valueOf(bindBankStatus);
        }
        return state;
    }

    /**
     * 获取用户角色信息
     *
     * @return 0:用户；1：商户
     */
    public int getUserRollType() {
        return type == null ? type = 0 : type;
    }

    /**
     * 账户是否被冻结
     *
     * @return boolean
     */
    public boolean isLocked() {
        return status == 0;
    }

    /**
     * 是否设置支付密码
     *
     * @return boolean
     */
    public boolean hasPaypassword() {
        return "1".equals(isSetPayWord);
    }

    /**
     * 是否绑定银行卡
     *
     * @return boolean
     */
    public boolean hasBindBank() {
        return "1".equals(bindBankStatus);
    }

    /**
     * 是否完成基础认证：身份实名认证
     *
     * @return boolean
     */
    public boolean hasNormalAuth() {
        return "1".equals(basicsStatus);
    }

    public List<WalletConfigBean.Bean> getRiskList() {
        return riskList;
    }
}
