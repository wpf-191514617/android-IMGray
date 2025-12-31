package im.rightkinghts.ui.hui.wallet_public.utils;

import android.content.DialogInterface;
import android.text.Html;
import android.text.TextUtils;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.utils.number.NumberUtil;
import im.rightkinghts.ui.fragments.BaseFmts;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * <p>
 * version: 1.0
 * create-date:  2019/11/15 18:55
 * last-modify-date:  2019/11/15 18:55
 * description: 钱包错误信息匹配工具
 */
public class WalletErrorUtil implements Constants {

    /**
     * 显示钱包错误吐司
     *
     * @param errorMsgKey 错误信息的string id
     */
    public static void parseErrorToast(int errorMsgKey) {
        parseErrorToast(LocaleController.getString(errorMsgKey + "", errorMsgKey));
    }

    /**
     * 显示钱包错误吐司
     *
     * @param errorMsg 错误信息
     */
    public static void parseErrorToast(String errorMsg) {
        ToastUtils.show(getErrorDescription(errorMsg));
    }

    /**
     * 显示钱包错误吐司
     *
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsg            错误信息
     */
    public static void parseErrorToast(@StringRes int prefixOfErrorMsgKey, String errorMsg) {
        parseErrorToast(LocaleController.getString(prefixOfErrorMsgKey + "", prefixOfErrorMsgKey), errorMsg);
    }

    /**
     * 显示钱包错误吐司
     *
     * @param prefixOfErrorMsg 错误前缀
     * @param errorMsg         错误信息
     */
    public static void parseErrorToast(String prefixOfErrorMsg, String errorMsg) {
        ToastUtils.show(getErrorDescription(prefixOfErrorMsg, errorMsg));
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host        只能是{@link BaseFragment} or {@link BaseFmts}
     * @param errorMsgKey 错误信息的string id
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int errorMsgKey) {
        return parseErrorDialog(host, LocaleController.getString(errorMsgKey + "", errorMsgKey));
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host        只能是{@link BaseFragment} or {@link BaseFmts}
     * @param errorMsgKey 错误信息的string id
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int errorMsgKey, boolean cancelable) {
        return parseErrorDialog(host, LocaleController.getString(errorMsgKey + "", errorMsgKey), cancelable);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host     只能是{@link BaseFragment} or {@link BaseFmts}
     * @param errorMsg 错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, String errorMsg) {
        return WalletDialogUtil.showConfirmBtnWalletDialog(host, getErrorDescription(errorMsg));
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host     只能是{@link BaseFragment} or {@link BaseFmts}
     * @param errorMsg 错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, String errorMsg, boolean cancelable) {
        return WalletDialogUtil.showConfirmBtnWalletDialog(host, getErrorDescription(errorMsg), cancelable);
    }


    public static WalletDialog parseErrorDialog(Object host, String errMsg, boolean cancel, String btnText, DialogInterface.OnClickListener listener) {
        return WalletDialogUtil.showSingleBtnWalletDialog(host, getErrorDescription(errMsg), btnText, cancel, listener);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host                只能是{@link BaseFragment} or {@link BaseFmts}
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsgKey         错误信息的string id
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int prefixOfErrorMsgKey, @StringRes int errorMsgKey) {
        return parseErrorDialog(host, prefixOfErrorMsgKey, LocaleController.getString(errorMsgKey + "", errorMsgKey));
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host                只能是{@link BaseFragment} or {@link BaseFmts}
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsgKey         错误信息的string id
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int prefixOfErrorMsgKey, @StringRes int errorMsgKey, boolean cancelable) {
        return parseErrorDialog(host, prefixOfErrorMsgKey, LocaleController.getString(errorMsgKey + "", errorMsgKey), cancelable);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host                只能是{@link BaseFragment} or {@link BaseFmts}
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsg            错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int prefixOfErrorMsgKey, String errorMsg) {
        return parseErrorDialog(host, LocaleController.getString(prefixOfErrorMsgKey + "", prefixOfErrorMsgKey), errorMsg);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param host                只能是{@link BaseFragment} or {@link BaseFmts}
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsg            错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, @StringRes int prefixOfErrorMsgKey, String errorMsg, boolean cancelable) {
        return parseErrorDialog(host, LocaleController.getString(prefixOfErrorMsgKey + "", prefixOfErrorMsgKey), errorMsg, cancelable);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param prefixOfErrorMsg 错误前缀
     * @param errorMsg         错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, String prefixOfErrorMsg, String errorMsg) {
        return WalletDialogUtil.showConfirmBtnWalletDialog(host, getErrorDescription(prefixOfErrorMsg, errorMsg), true);
    }

    /**
     * 显示错误钱包对话框
     *
     * @param prefixOfErrorMsg 错误前缀
     * @param errorMsg         错误信息
     */
    @Nullable
    public static WalletDialog parseErrorDialog(Object host, String prefixOfErrorMsg, String errorMsg, boolean cancelable) {
        return WalletDialogUtil.showConfirmBtnWalletDialog(host, getErrorDescription(prefixOfErrorMsg, errorMsg), cancelable);
    }

    /**
     * 处理钱包,红包,转账的错误信息
     *
     * @param errorMsgKey 错误信息的string id
     */
    public static String getErrorDescription(@StringRes int errorMsgKey) {
        return getErrorDescription(LocaleController.getString(errorMsgKey + "", errorMsgKey));
    }

    /**
     * 处理钱包,红包,转账的错误信息
     *
     * @param errorMsg 返回的错误信息
     */
    public static String getErrorDescription(String errorMsg) {
        return getErrorDescription(null, errorMsg);
    }

    /**
     * 处理钱包,红包,转账的错误信息 进行拼接显示
     *
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsgKey         错误信息的string id
     */
    public static String getErrorDescription(@StringRes int prefixOfErrorMsgKey, @StringRes int errorMsgKey) {
        return getErrorDescription(prefixOfErrorMsgKey, LocaleController.getString(errorMsgKey + "", errorMsgKey));
    }

    /**
     * 处理钱包,红包,转账的错误信息 进行拼接显示
     *
     * @param prefixOfErrorMsgKey 错误前缀的string id
     * @param errorMsg            返回的错误信息
     */
    public static String getErrorDescription(@StringRes int prefixOfErrorMsgKey, String errorMsg) {
        return getErrorDescription(LocaleController.getString(prefixOfErrorMsgKey + "", prefixOfErrorMsgKey), errorMsg);
    }

    /**
     * 支付密码错误弹窗
     *
     * @param fragment
     * @param errorMsg 返回的错误信息
     */
    public static boolean parsePayPasswordErrorDialog(BaseFragment fragment, @NotNull String errorMsg) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return false;
        }
        boolean tag = false;
        WalletDialog dialog = new WalletDialog(fragment.getParentActivity());
        if (errorMsg != null) {
            if (errorMsg.contains("FROZEN")) {
                tag = true;
                String[] numbers = NumberUtil.getNumbersFromStr(errorMsg);
                int count = 0;
                if (numbers.length == 2) {
                    count = Integer.valueOf(numbers[1]);
                }
                String content;
                String confirmText;
                if (count > 0) {
                    content = LocaleController.getString(R.string.ErrorPayPasswordAndTryAgain) + "<br/><br/>" + String.format(LocaleController.getString(R.string.YouCanEnterTimesWithColor), count);
                    confirmText = LocaleController.getString(R.string.ForgetPassword);
                } else {
                    content = LocaleController.getString(R.string.TheAccountHasBeenFrozenWith24H);
                    confirmText = LocaleController.getString(R.string.ContactCustomerService);
                }
                dialog.setMessage(Html.fromHtml(content), true, true);
                int finalCount = count;
                dialog.setPositiveButton(confirmText, (dialogInterface, i) -> {
                    if (finalCount > 0) {
                    } else {
                        fragment.presentFragment(new AboutAppActivity());
//                    performService(this);
                    }
                });
            }
            //当日绑定银行卡次数超过上限
            else if ("DAY_BAND_BANK_NUMBER_OVER_LIMIT".equals(errorMsg)) {
                tag = true;
                dialog.setMessage(LocaleController.getString(R.string.NumberOfAddBankCardTodayHadExceededLimitTips));
                dialog.setPositiveButton(LocaleController.getString(R.string.OK), null);
            } else {
                dialog.setMessage(WalletErrorUtil.getErrorDescription(errorMsg), true, true);
            }
        }
        if (tag) {
            dialog.getNegativeButton().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            dialog.setNegativeButton(LocaleController.getString(R.string.Retry), null);
            fragment.showDialog(dialog);
        }
        return tag;
    }

    /**
     * 处理钱包,红包,转账的错误信息 进行拼接显示
     *
     * @param prefixOfErrorMsg 错误前缀
     * @param errorMsg         返回的错误信息
     */
    public static String getErrorDescription(String prefixOfErrorMsg, String errorMsg) {
        String realErrorMsg = LocaleController.getString("ServerErrorResponseIsEmpty", R.string.ServerErrorResponseIsEmpty);
        if (errorMsg == null) {
            return realErrorMsg;
        }
        if (errorMsg.contains("ACCOUNT_PASSWORD_IN_MINUTES,ERROR_TIMES,WILL_BE_FROZEN_")) {
            String[] arr = NumberUtil.getNumbersFromStr(errorMsg);
            if (arr.length == 2) {
                realErrorMsg = LocaleController.formatString("ErrorPayPasswordTimesYouAccountWillBeForzen", R.string.ErrorPayPasswordTimesYouAccountWillBeForzen, arr[0], arr[1]);
            }
        } else if (errorMsg.contains("ERROR_NO_CANCELLATION_BALANCE_GREATER_THAN_")) {
            String[] arr = NumberUtil.getNumbersFromStr(errorMsg);
            if (arr.length == 1) {
                realErrorMsg = LocaleController.formatString("CancelAccountFailWithCashIsNotEmpty", R.string.CancelAccountFailWithCashIsNotEmpty, arr[0]);
            }
        } else {
            switch (errorMsg) {
                case "ERROR_CODE":
                    realErrorMsg = LocaleController.getString("OperationFailed", R.string.OperationFailed);
                    break;
                case "ERROR_ILLEGAL_CODE":
                    realErrorMsg = LocaleController.getString("IllegalOperation", R.string.IllegalOperation);
                    break;
                case "REPEATED_REQUESTS":
                    realErrorMsg = LocaleController.getString("OtherDeviceDoTheSame", R.string.OtherDeviceDoTheSame);
                    break;
                case "PARAMETER_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("ParameterError", R.string.ParameterError);
                    break;
                case "USER_INFONNOT_CODE":
                    realErrorMsg = LocaleController.getString("CurrentUserNotOpenedWalletAccount", R.string.CurrentUserNotOpenedWalletAccount);
                    break;
                //订单
                case "ORDER_OK_CODE":
                    realErrorMsg = LocaleController.getString("OrderHasCompletedCanNotCancel", R.string.OrderHasCompletedCanNotCancel);
                    break;
                case "ORDER_CANCELLED_CODE":
                    realErrorMsg = LocaleController.getString("OrderHasCanceledCanNotCancelRepetedly", R.string.OrderHasCanceledCanNotCancelRepetedly);
                    break;
                case "ORDER_NOT_EXIST_CODE":
                    realErrorMsg = LocaleController.getString("OrderNotExist", R.string.OrderNotExist);
                    break;
                case "ORDER_NOT_CANCELLED_CODE":
                    realErrorMsg = LocaleController.getString("OrderCanNotBeCancelled", R.string.OrderCanNotBeCancelled);
                    break;

                case "ERROR_USER_NOT_MATCH_CODE":
                    realErrorMsg = LocaleController.getString("AccountInformationMismatch", R.string.AccountInformationMismatch);
                    break;
                case "EFFECT_USER_INFONNOT_CODE":
                    realErrorMsg = LocaleController.getString("RecipientInformationDoesNotExist", R.string.RecipientInformationDoesNotExist);
                    break;
                case "RED_UNAVAILABLE_ERROR_CODE":
                case "TRANSFER_ACCOUNTS_UNAVAILABLE_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("RefundIsNotSupportedForThisType", R.string.RefundIsNotSupportedForThisType);
                    break;

                //红包
                case "SUCCESS_RED_STATUS_RECEIVE_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketYouHadReceievedCanNotReceivedRepetedly", R.string.RedpacketYouHadReceievedCanNotReceivedRepetedly);
                    break;
                case "SUCCESS_RED_STATUS_COMPLETE_CODE":
                case "SUCCESS_RED_STATUS_NUMBER_FULL_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketHadBeenCollected", R.string.RedpacketHadBeenCollected);
                    break;
                case "SUCCESS_RED_STATUS_INVALID_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketHadExpired", R.string.RedpacketHadExpired);
                    break;
                case "SUCCESS_RED_STATUS_EXISTENCE_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketNotExist", R.string.RedpacketNotExist);
                    break;
                case "SUCCESS_RED_NOT_COLLECTED_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketIsNotForYou", R.string.RedpacketIsNotForYou);
                    break;
                case "EXCLUSIVE_RED_NOT_COLLECTED_CODE":
                    realErrorMsg = LocaleController.getString("RedpacketIsExclusivedIsNotForYou", R.string.RedpacketIsExclusivedIsNotForYou);
                    break;
                case "ERROR_RED_INFO_NOT_NULL":
                    realErrorMsg = LocaleController.getString("RedpacketInfoMustNotNull", R.string.RedpacketInfoMustNotNull);
                    break;

                //转账
                case "TRANSFER_COMPLETED_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("TransferCompletedCannotReceivedRepetedly", R.string.TransferCompletedCannotReceivedRepetedly);
                    break;
                case "TRANSFER_NON_CANCELLING_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("TransferCompletedCannotCancelled", R.string.TransferCompletedCannotCancelled);
                    break;
                case "SUCCESS_USERINFO_INFORMATION_GROUP_CODE":
                    realErrorMsg = LocaleController.getString("YouAreNotMemberOfThisGroupYouCannotReceived", R.string.YouAreNotMemberOfThisGroupYouCannotReceived);
                    break;
                case "TRANSFER_CANCELLING_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("TransferCancelledCannotCancelledRepetedly", R.string.TransferCancelledCannotCancelledRepetedly);
                    break;
                case "TRANSFER_REPEAT_PAY_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("OrderYouPaidCannotPayRepetedly", R.string.OrderYouPaidCannotPayRepetedly);
                    break;
                case "THE_TRANSFER_IS_NOT_AVAILABLE":
                    realErrorMsg = LocaleController.getString("TransferCannotBeReceived", R.string.TransferCannotBeReceived);
                    break;

                case "SYSTEM_ERROR_ACCOUNT_EXCEPTION_CODE":
                    realErrorMsg = LocaleController.getString("AbnormalAccountInformation", R.string.AbnormalAccountInformation);
                    break;
                case "SYSTEM_ERROR_NOT_SET_PAYWORD_COCE":
                    realErrorMsg = LocaleController.getString("PleaseSetPayPasswordFirst", R.string.PleaseSetPayPasswordFirst);
                    break;
                case "SYSTEM_REPEAT_SMS_COCE":
                    realErrorMsg = LocaleController.getString("CannotSendSMSRepeatedly", R.string.CannotSendSMSRepeatedly);
                    break;
                case "SYSTEM_SMS_BUSY_COCE":
                    realErrorMsg = LocaleController.getString("SMSSystemIsBusy", R.string.SMSSystemIsBusy);
                    break;
                case "SYSTEM_VERIFICATION_CODE_EXPIRED_SMS_COCE":
                    realErrorMsg = LocaleController.getString("VerificationcodeExpired", R.string.VerificationcodeExpired);
                    break;
                case "SYSTEM_VERIFICATION_ERROR_SMS_COCE":
                    realErrorMsg = LocaleController.getString("VerificationcodeError", R.string.VerificationcodeError);
                    break;
                case "SYSTEM_UNSUPPORTED_FILE_ERROR_COCE":
                    realErrorMsg = LocaleController.getString("NotSupportThisTypeFileToUpload", R.string.NotSupportThisTypeFileToUpload);
                    break;
                case "SYSTEM_ERROR_BANK_NO_BADING_CODE":
                    realErrorMsg = LocaleController.getString("NotSupportThisTypeBankCard", R.string.NotSupportThisTypeBankCard);
                    break;
                case "INCORRECT_PHONE_NUMBER_FORMATG_CODE":
                    realErrorMsg = LocaleController.getString("IncorrectPhoneNumberFormat", R.string.IncorrectPhoneNumberFormat);
                    break;
                case "ACCOUNT_HAS_BEEN_FROZEN_CODE":
                    realErrorMsg = LocaleController.getString("TheAccountHasBeenFrozenWith24H", R.string.TheAccountHasBeenFrozenWith24H);
                    break;
                case "PAY_PASSWORD_MAX_ACCOUNT_FROZEN":
                    realErrorMsg = LocaleController.getString("TheAccountHasBeenFrozenWith24H", R.string.TheAccountHasBeenFrozenWith24H);
                    break;
                case "ACCOUNT_UNCERTIFIED_CODE":
                    realErrorMsg = LocaleController.getString("TheAccountNotAuthedOrNotPassedPleaseAuthFirst", R.string.TheAccountNotAuthedOrNotPassedPleaseAuthFirst);
                    break;
                case "SYSTEM_ERROR_CODE":
                    realErrorMsg = LocaleController.getString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater);
                    break;
                case "ACCOUNT_PAY_PASSWORD_ERROR":
                    realErrorMsg = LocaleController.formatString("ErrorPayPasswordTimesYouAccountWillBeForzen", R.string.ErrorPayPasswordTimesYouAccountWillBeForzen,
                            WalletConfigBean.getInstance().getForzenTime(), WalletConfigBean.getInstance().getForzenPayPasswordInputWrongTimes());
                    break;
                case "SYSTEM_ERROR_PAY_PASSWORD_ERROR_CODE":
                    realErrorMsg = LocaleController.formatString("ErrorPayPasswordTimesYouAccountWillLimitTrade", R.string.ErrorPayPasswordTimesYouAccountWillLimitTrade,
                            WalletConfigBean.getInstance().getTradePayPasswordInputWrongTimes(), WalletConfigBean.getInstance().getTradeLimitTime());
                    break;
                case "SYSTEM_ERROR_BANK_NO_FROZEN_CODE":
                    realErrorMsg = LocaleController.formatString("YourAccountHasBeenForzenTime", R.string.YourAccountHasBeenForzenTime,
                            WalletConfigBean.getInstance().getForzenTime());
                    break;
                case "ERROR_USER_IS_NOT_NULL":
                    realErrorMsg = LocaleController.getString("UserNotNull", R.string.UserNotNull);
                    break;
                case "ERROR_PAY_PASSWORD_NOT_NULL":
                    realErrorMsg = LocaleController.getString("PayPasswordNotNull", R.string.PayPasswordNotNull);
                    break;
                case "ERROR_CONFIRM_PAY_PASSWORD_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ComfirmPayPasswordNotNull", R.string.ComfirmPayPasswordNotNull);
                    break;
                case "ERROR_NEW_PASSWORD_IS_INCONSISTENT":
                    realErrorMsg = LocaleController.getString("NewPasswordInconsistent", R.string.NewPasswordInconsistent);
                    break;
                case "ERROR_VERIFICATION_CODE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("VertificationCodeNotNull", R.string.VertificationCodeNotNull);
                    break;
                case "ERROR_USER_NAME_NOT_NULL":
                    realErrorMsg = LocaleController.getString("UserNameNotNull", R.string.UserNameNotNull);
                    break;
                case "ERROR_ID_CAD_NOT_NULL":
                    realErrorMsg = LocaleController.getString("IdCardNotNull", R.string.IdCardNotNull);
                    break;
                case "ERROR_TEL_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TelNotNull", R.string.TelNotNull);
                    break;
                case "ERROR_TRANSFER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TransferInfoNotNull", R.string.TransferInfoNotNull);
                    break;
                case "ERROR_RANDOM_TIME_NOT_NULL":
                    realErrorMsg = LocaleController.getString("RandomTimeNotNull", R.string.RandomTimeNotNull);
                    break;
                case "ERROR_BILL_NOT_NULL":
                    realErrorMsg = LocaleController.getString("BillInfoNotNull", R.string.BillInfoNotNull);
                    break;
                case "ERROR_RED_NUMBER_ILLEGAL":
                    realErrorMsg = LocaleController.getString("RpkNumberIllegal", R.string.RpkNumberIllegal);
                    break;
                case "ERROR_RECEIVER_USER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ReceiverInfoNotNull", R.string.ReceiverInfoNotNull);
                    break;
                case "ERROR_GROUPS_RED_NUMBER":
                    realErrorMsg = LocaleController.getString("GroupPersonRpkNumberError", R.string.GroupPersonRpkNumberError);
                    break;
                case "ERROR_RECEIVER_OR_SELLER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ReceiverOrSellerNotNull", R.string.ReceiverOrSellerNotNull);
                    break;
                case "ERROR_RED_TYPE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("RpkTypeNotNull", R.string.RpkTypeNotNull);
                    break;
                case "ERROR_GRANT_TYPE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("GrantTypeNotNull", R.string.GrantTypeNotNull);
                    break;
                case "ERROR_NOTALLOW_HAIR_LUCK_RED":
                    realErrorMsg = LocaleController.getString("NotAllowHairLuckRpk", R.string.NotAllowHairLuckRpk);
                    break;
                case "ERROR_RED_NUMBER":
                    realErrorMsg = LocaleController.getString("RpkInfoError", R.string.RpkInfoError);
                    break;
                case "ERROR_FIXED_AMOUNT_NOT_NULL":
                    realErrorMsg = LocaleController.getString("FixedAmountNotNull", R.string.FixedAmountNotNull);
                    break;
                case "ERROR_INCONSISTENT_AMOUNT":
                    realErrorMsg = LocaleController.getString("InconsistentAmount", R.string.InconsistentAmount);
                    break;
                case "ERROR_AMOUNT_BELOW_MINIMUM_LIMIT":
                    realErrorMsg = LocaleController.getString("AmountBelowMinLimit", R.string.AmountBelowMinLimit);
                    break;
                case "ERROR_REMARKS_NOT_NULL":
                    realErrorMsg = LocaleController.getString("RemarksNotNull", R.string.RemarksNotNull);
                    break;
                case "ERROR_MERCHANT_ORDER_NUMBER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("MerchantOrderNumberNotNull", R.string.MerchantOrderNumberNotNull);
                    break;
                case "ERROR_UNIT_PRICE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("UnitPriceNotNull", R.string.UnitPriceNotNull);
                    break;
                case "ERROR_SERVICE_CHARGE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ServiceChargeNotNull", R.string.ServiceChargeNotNull);
                    break;
                case "ERROR_TRANSACTION_AMOUNT_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TransactionAmountNotNull", R.string.TransactionAmountNotNull);
                    break;
                case "ERROR_TRANS_AMOUNT_MISMATCH":
                    realErrorMsg = LocaleController.getString("TransAmountMismatch", R.string.TransAmountMismatch);
                    break;
                case "ERROR_TADDITIONAL_DATA_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TadditionalDataNotNull", R.string.TadditionalDataNotNull);
                    break;
                case "ERROR_DIRECTION_OF_BUSINESS_NOT_NULL":
                    realErrorMsg = LocaleController.getString("DirectionOfBusinessNotNull", R.string.DirectionOfBusinessNotNull);
                    break;
                case "ERROR_TOTAL_AMOUNT_OF_CASH_SOLD_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TotalAmountOfCashSoldNotNull", R.string.TotalAmountOfCashSoldNotNull);
                    break;
                case "ERROR_RANDOM_CHARACTER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("RandomCharacterNotNull", R.string.RandomCharacterNotNull);
                    break;
                case "ERROR_PRODUCT_DESCRIPTION_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ProductDescNotNull", R.string.ProductDescNotNull);
                    break;
                case "ERROR_TOTALFEE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TotalfeeNotNull", R.string.TotalfeeNotNull);
                    break;
                case "ERROR_INITIATOR_OR_BUYER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("InitiatorOrBuyerNotNull", R.string.InitiatorOrBuyerNotNull);
                    break;
                case "ERROR_TRADE_TYPE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("TradeTypeNotNull", R.string.TradeTypeNotNull);
                    break;
                case "ERROR_NOT_SUPPORTED_PAY":
                    realErrorMsg = LocaleController.getString("NotSupportPay", R.string.NotSupportPay);
                    break;
                case "ERROR_IMG_TYPE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("ImgTypeNotNull", R.string.ImgTypeNotNull);
                    break;
                case "ERROR_ACCOUNT_SYNCHRONIZED":
                    realErrorMsg = LocaleController.getString("AccountSynchronized", R.string.AccountSynchronized);
                    break;
                case "ERROR_SYSTEM_CODE_ALREADY":
                    realErrorMsg = LocaleController.getString("SystemCodeAlready", R.string.SystemCodeAlready);
                    break;
                case "ERROR_TRANSFER_TO_EXIST_SUBMIT_REPEATEDLY":
                    realErrorMsg = LocaleController.getString("TransferToExistSubmitRepeatedly", R.string.TransferToExistSubmitRepeatedly);
                    break;
                case "ERROR_RED_TO_EXIST_SUBMIT_REPEATEDLY":
                    realErrorMsg = LocaleController.getString("RpkToExistSubmitRepeatedly", R.string.RpkToExistSubmitRepeatedly);
                    break;
                case "ERROR_ORDER_TO_EXIST_SUBMIT_REPEATEDLY":
                    realErrorMsg = LocaleController.getString("OrderExistSubmitRepeatedly", R.string.OrderExistSubmitRepeatedly);
                    break;
                case "ERROR_ORDER_DOES_NOT_EXIST":
                    realErrorMsg = LocaleController.getString("OrderDoesNotExist", R.string.OrderDoesNotExist);
                    break;
                case "ERROR_OPENBANK_OR_BANKCODE_NOT_NULL":
                    realErrorMsg = LocaleController.getString("OpenbankOrBankcodeNotNull", R.string.OpenbankOrBankcodeNotNull);
                    break;
                case "ERROR_GROUPS_NUMBER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("GroupsNumberNotNull", R.string.GroupsNumberNotNull);
                    break;
                case "ERROR_PAY_SET_NOT_NULL":
                    realErrorMsg = LocaleController.getString("PayChannelNotNull", R.string.PayChannelNotNull);
                    break;
                case "ERROR_NOT_SUPPORTED_PAY_SET":
                    realErrorMsg = LocaleController.getString("NotSupportPayChannel", R.string.NotSupportPayChannel);
                    break;
                case "ERROR_ACC_NUMBER_NOT_NULL":
                    realErrorMsg = LocaleController.getString("AccountNotNull", R.string.AccountNotNull);
                    break;
                case "ERROR_ADDRESS_NOT_NULL":
                    realErrorMsg = LocaleController.getString("AddressNotNull", R.string.AddressNotNull);
                    break;
                case "ERROR_BANK_INFO_NOT_NULL":
                    realErrorMsg = LocaleController.getString("BankInfoNotNull", R.string.BankInfoNotNull);
                    break;
                case "ERROR_OLD_PASSWORD_NOT_NULL":
                    realErrorMsg = LocaleController.getString("OldPasswordNotNull", R.string.OldPasswordNotNull);
                    break;
                case "ERROR_ORDER_HAS_BEEN_CONFIRMED":
                    realErrorMsg = LocaleController.getString("OrderHasBeenComfirmed", R.string.OrderHasBeenComfirmed);
                    break;
                case "ERROR_AMOUNT_DOES_NOT_MATCH_CONFIRMED_AMOUNT":
                    realErrorMsg = LocaleController.getString("AmountNotMatchComfireAmount", R.string.AmountNotMatchComfireAmount);
                    break;
                case "ERROR_CASH_AMOUNT_MISMATCH":
                    realErrorMsg = LocaleController.getString("CashAmountMismatch", R.string.CashAmountMismatch);
                    break;
                case "ERROR_TRADELOG_ID_NOT_NULL":
                    realErrorMsg = LocaleController.getString("BillInfoNotNull", R.string.BillInfoNotNull);
                    break;
                case "ERROR_NOT_SUPPORTED_TEMPORARILY_FUNCTION":
                    realErrorMsg = LocaleController.getString("NotSupport", R.string.NotSupport);
                    break;

                //非钱包中的
                case "TOO_MANY_REQUEST":
                    realErrorMsg = LocaleController.getString("TooManyRequest", R.string.TooManyRequest);
                    break;
                //发送过于频繁
                case "ErrorSendMessageTooFreq":
                    realErrorMsg = LocaleController.getString("TooManyRequest", R.string.TooManyRequest);
                    break;
                //新版钱包
                case "AUTHENTICATE_INFO_ERR"://认证用户名称不符
                    realErrorMsg = LocaleController.getString("AuthInfoMismatched", R.string.AuthInfoMismatched);
                    break;
                case "ACCOUNT_DISACCORD_AUTHENTICATION_INFORMATION_CODE"://认证信息不一致
                    realErrorMsg = LocaleController.getString("AuthInfoInconsistent", R.string.AuthInfoInconsistent);
                    break;
                case "EXCLUSIVE_PLEASE_BIND_FIRST_BANKINFO"://请先绑定银行卡
                    realErrorMsg = LocaleController.getString("PleaseBindBankCardFirst", R.string.PleaseBindBankCardFirst);
                    break;
                case "BANKINFO_DOES_NOT_EXIST"://银行卡信息不存在
                    realErrorMsg = LocaleController.getString("BankCardInfoNotExists", R.string.BankCardInfoNotExists);
                    break;
                case "CARRYOVER_INFO_DOES_NOT_EXIST"://转账信息不存在
                    realErrorMsg = LocaleController.getString("TransferInfoNotExists", R.string.TransferInfoNotExists);
                    break;
                case "THE_BANK_INFORMATION_HAS_BEEN_BOUND"://该银行卡信息已被绑定
                    realErrorMsg = LocaleController.getString("TheBankCardHadBeenBound", R.string.TheBankCardHadBeenBound);
                    break;
                case "CURRENCY_TYPE_IS_EMPTY_CODE"://货币类型 不可为空
                    realErrorMsg = LocaleController.getString("CoinTypeCannotBeEmpty", R.string.CoinTypeCannotBeEmpty);
                    break;
                case "TYPE_IS_NOT_NULL"://类型 不可为空
                    realErrorMsg = LocaleController.getString("TypeCannotBeEmpty", R.string.TypeCannotBeEmpty);
                    break;
                case "SYSTEM_SMS_NOT_SUPPORTED_COCE"://暂不支持该短信类型
                    realErrorMsg = LocaleController.getString("NotSupportThisSMSType", R.string.NotSupportThisSMSType);
                    break;
                case "NO_SMS_VERIFICATION_CODE"://未短信验证
                    realErrorMsg = LocaleController.getString("PleaseVerifyYourPhoneCode", R.string.PleaseVerifyYourPhoneCode);
                    break;
                case "AUTHENTICATION_CANCELLATION"://该认证信息已注销
                    realErrorMsg = LocaleController.getString("RealNameAuthCancelSuccessTips", R.string.RealNameAuthCancelSuccessTips);
                    break;
                case "INCONSISTENT_VALIDATION_INFORMATION_CODE"://验证码信息不一致
                    realErrorMsg = LocaleController.getString("ErrorVerifyPhoneCodeAndTryAgain", R.string.ErrorVerifyPhoneCodeAndTryAgain);
                    break;
                case "BANK_INFO_EXISTS":
                    realErrorMsg = LocaleController.getString("BankCardInfoIsExists", R.string.BankCardInfoIsExists);
                    break;
                case "BANK_NOT_WITHDRAWAL"://银行不支持提现
                    realErrorMsg = LocaleController.getString("CannotSupportThisBank", R.string.CannotSupportThisBank);
                    break;
                case "NO_USABLE_CHANNEL"://暂无可用支付渠道
                    realErrorMsg = LocaleController.getString("NoPaymentChannelsAvailable", R.string.NoPaymentChannelsAvailable);
                    break;
                case "NOT_SUFFICIENT_FUNDS"://余额不足
                    realErrorMsg = LocaleController.getString("BalanceIsNotEnough", R.string.BalanceIsNotEnough);
                    break;
                case "RED_MSG_NOT_EXIST"://红包已撤回，不能领取
                    realErrorMsg = LocaleController.getString("RedpacketHadBeenWithdrawCannotBeClaimed", R.string.RedpacketHadBeenWithdrawCannotBeClaimed);
                    break;
                case "THE_TRANSFER_HAS_BEEN_CANCELLED"://该转账信息已取消
                    realErrorMsg = LocaleController.getString("TransferHadBeenCanceledCannotBeReceived", R.string.TransferHadBeenCanceledCannotBeReceived);
                    break;
                case "CARRYOVER_THE_TRANSFER_HAS_BEEN_RECEIVED"://您已领取过该笔转账，不能重复领取
                    realErrorMsg = LocaleController.getString("AlreadyCollectedCantRepeat", R.string.AlreadyCollectedCantRepeat);
                    break;
                case "ID_NUMBER_NOT_STANDARD"://身份证号不标准
                    realErrorMsg = LocaleController.getString("IdCardNumberErrorTips", R.string.IdCardNumberErrorTips);
                    break;
                case "BANK_NUMBER_NOT_STANDARD"://银行卡号不标准
                    realErrorMsg = LocaleController.getString("BankCardNumberErrorTips", R.string.BankCardNumberErrorTips);
                    break;
                case "NAME_NOT_STANDARD"://请求的姓名不标准
                    realErrorMsg = LocaleController.getString("NameErrorTips", R.string.NameErrorTips);
                    break;
                case "AUTHENTICATE_INFO_NOT_MATCH"://认证信息(三要素)不一致
                    realErrorMsg = LocaleController.getString("DiffBankCardAndIdCardTips", R.string.DiffBankCardAndIdCardTips);
                    break;
                case "DAY_BAND_BANK_NUMBER_OVER_LIMIT"://当日绑定银行卡次数超过上限
                    realErrorMsg = LocaleController.getString("NumberOfAddBankCardTodayHadExceededLimitTips", R.string.NumberOfAddBankCardTodayHadExceededLimitTips);
                    break;
                case "EXCEED_RED_PACKET_ONCE_MAX_MONEY"://单个红包金额超过上限
                    realErrorMsg = LocaleController.getString("SingleRedPacketAmoutExceedsUpperLimit", R.string.SingleRedPacketAmoutExceedsUpperLimit);
                    break;
                case "EXCEED_TRANSFER_ONCE_MAX_MONEY"://单次转账金额超过上限
                    realErrorMsg = LocaleController.getString("SingleTransferAmoutExceedsUpperLimit", R.string.SingleTransferAmoutExceedsUpperLimit);
                    break;
//                case "PAYSERVERERROR":
//                    realErrorMsg = LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater);
//                    break;
                case "INSUFFICIENT"://余额不足
                    realErrorMsg = LocaleController.getString("BalanceIsNotEnough", R.string.BalanceIsNotEnough);
                    break;
                case "ALREADY_VIP"://已经是VIP
                    realErrorMsg = LocaleController.getString("AlreadyCdnVIP", R.string.AlreadyCdnVIP);
                    break;
                default:
//                    realErrorMsg = errorMsg;
                    realErrorMsg = LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater);
                    break;
            }
        }
        if (!TextUtils.isEmpty(prefixOfErrorMsg)) {
            realErrorMsg = prefixOfErrorMsg + "  " + realErrorMsg;
        }
        return realErrorMsg;
    }


    /**
     * 处理钱包,红包,转账的错误信息 进行拼接显示
     *
     * @param responseCode 微信平台返回的错误code
     */
    public static String getWeChatPayErrorDescription(String responseCode) {
        switch (responseCode) {
            case "40001":
                return "不合法的调用凭证";
            case "40002":
                return "不合法的 grant_type";
            case "40003":
                return "不合法的 OpenID";
            case "40004":
                return "不合法的媒体文件类型";
            case "40007":
                return "不合法的 media_id";
            case "40008":
                return "不合法的 message_type";
            case "40009":
                return "不合法的图片大小";
            case "40010":
                return "不合法的语音大小";
            case "40011":
                return "不合法的视频大小";
            case "40012":
                return "不合法的缩略图大小";
            case "40013":
                return "不合法的 AppID";
            case "40014":
                return "不合法的 access_token";
            case "40015":
                return "不合法的菜单类型";
            case "40016":
                return "不合法的菜单按钮个数";
            case "40017":
                return "不合法的按钮类型";
            case "40018":
                return "不合法的按钮名称长度";
            case "40019":
                return "不合法的按钮 KEY 长度";
            case "40020":
                return "不合法的 url 长度";
            case "40023":
                return "不合法的子菜单按钮个数";
            case "40024":
                return "不合法的子菜单类型";
            case "40025":
                return "不合法的子菜单按钮名称长度";
            case "40026":
                return "不合法的子菜单按钮 KEY 长度";
            case "40027":
                return "不合法的子菜单按钮 url 长度";
            case "40029":
                return "不合法或已过期的 code";
            case "40030":
                return "不合法的 refresh_token";
            case "40036":
                return "不合法的 template_id 长度";
            case "40037":
                return "不合法的 template_id";
            case "40039":
                return "不合法的 url 长度";
            case "40048":
                return "不合法的 url 域名";
            case "40054":
                return "不合法的子菜单按钮 url 域名";
            case "40055":
                return "不合法的菜单按钮 url 域名";
            case "40066":
                return "不合法的 url";
            case "41001":
                return "缺失 access_token 参数";
            case "41002":
                return "缺失 appid 参数";
            case "41003":
                return "缺失 refresh_token 参数";
            case "41004":
                return "缺失 secret 参数";
            case "41005":
                return "缺失二进制媒体文件";
            case "41006":
                return "缺失 media_id 参数";
            case "41007":
                return "缺失子菜单数据";
            case "41008":
                return "缺失 code 参数";
            case "41009":
                return "缺失 openid 参数";
            case "41010":
                return "缺失 url 参数";
            case "42001":
                return "access_token 超时";
            case "42002":
                return "refresh_token 超时";
            case "42003":
                return "code 超时";
            case "43001":
                return "需要使用 GET 方法请求";
            case "43002":
                return "需要使用 POST 方法请求";
            case "43003":
                return "需要使用 HTTPS";
            case "43004":
                return "需要订阅关系";
            case "44001":
                return "空白的二进制数据";
            case "44002":
                return "空白的 POST 数据";
            case "44003":
                return "空白的 news 数据";
            case "44004":
                return "空白的内容";
            case "44005":
                return "空白的列表";
            case "45001":
                return "二进制文件超过限制";
            case "45002":
                return "content 参数超过限制";
            case "45003":
                return "title 参数超过限制";
            case "45004":
                return "description 参数超过限制";
            case "45005":
                return "url 参数长度超过限制";
            case "45006":
                return "picurl 参数超过限制";
            case "45007":
                return "播放时间超过限制（语音为 60s 最大）";
            case "45008":
                return "article 参数超过限制";
            case "45009":
                return "接口调动频率超过限制";
            case "45010":
                return "建立菜单被限制";
            case "45011":
                return "频率限制";
            case "45012":
                return "模板大小超过限制";
            case "45016":
                return "不能修改默认组";
            case "45017":
                return "修改组名过长";
            case "45018":
                return "组数量过多";
            case "50001":
                return "接口未授权";
        }
        return "";
    }

}
