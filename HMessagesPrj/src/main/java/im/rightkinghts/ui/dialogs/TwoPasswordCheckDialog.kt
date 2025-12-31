package im.rightkinghts.ui.dialogs

import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.alibaba.fastjson.JSONObject
import im.rightkinghts.messenger.AndroidUtilities
import im.rightkinghts.messenger.LocaleController
import im.rightkinghts.messenger.R
import im.rightkinghts.messenger.UserConfig
import im.rightkinghts.messenger.utils.RegexUtils
import im.rightkinghts.tgnet.ConnectionsManager
import im.rightkinghts.tgnet.TLObject
import im.rightkinghts.tgnet.TLRPC.TL_error
import im.rightkinghts.tgnet.TLRPCWallet.TL_paymentTrans
import im.rightkinghts.tgnet.TLRPCWallet.TL_paymentTransResult
import im.rightkinghts.ui.actionbar.AlertDialog
import im.rightkinghts.ui.components.toast.ToastUtils
import im.rightkinghts.ui.hviews.MryAlphaImageView
import im.rightkinghts.ui.hviews.MryEditText
import im.rightkinghts.ui.hviews.MryRoundButton
import im.rightkinghts.ui.utils.AesUtils


/**
 * @ProjectName: kpl
 * @Package: net.iss.baidu.ui.main.dialog
 * @ClassName: HomeNoticeDialog
 * @Description: java类作用描述
 * @Author: lucky
 * @CreateDate: 12/06/2021 4:08 下午
 * @UpdateUser: 更新者
 * @UpdateDate: 12/06/2021 4:08 下午
 * @UpdateRemark: 更新说明
 * @Version: 1.0
 */
class TwoPasswordCheckDialog(
    private val activity: FragmentActivity,
    val userName: String,
    val onPasswordCheckListener: OnPasswordCheckListener
) : BaseDialog(activity, R.layout.dialog_two_password) {

    lateinit var progressDialog: AlertDialog
    lateinit var editPassword: MryEditText
    lateinit var imgClear: MryAlphaImageView
    lateinit var imgShowPassword: MryAlphaImageView
    var etPwdIsHide: Boolean = false

    //当前用户标志， 多用户系统
    private var currentAccount = UserConfig.selectedAccount

    override fun onStart() {
        super.onStart()
        setWidthAndHeight(0.9F, 0F,Gravity.BOTTOM)
        setCanceledOnTouchOutside(true)
        setCancelable(true)
        editPassword = findViewById<MryEditText>(R.id.edit_password)!!
        imgClear = findViewById<MryAlphaImageView>(R.id.ivClearPassword1)!!
        imgShowPassword = findViewById<MryAlphaImageView>(R.id.ivPwdShow1)!!
        val btnOk = findViewById<MryRoundButton>(R.id.btn_ok)
        btnOk!!.setPrimaryRadiusAdjustBoundsFillStyle()
        btnOk!!.isEnabled = false
        this.window!!.clearFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
        )
        this.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);

        editPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!TextUtils.isEmpty(s)) {
                    imgClear.visibility = View.VISIBLE
                } else {
                    imgClear.visibility = View.GONE
                }
            }

            override fun afterTextChanged(s: Editable?) {
                if (!TextUtils.isEmpty(s)) {
                    btnOk!!.isEnabled = true
                }
            }
        })

        imgShowPassword.setOnClickListener {
            etPwdIsHide = !etPwdIsHide
            if (etPwdIsHide) {
                imgShowPassword.setImageResource(R.mipmap.eye_close)
                editPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            } else {
                imgShowPassword.setImageResource(R.mipmap.eye_open)
                editPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }
            editPassword.setSelectionEnd()
        }

        imgClear.setOnClickListener {
            editPassword.text!!.clear()
        }

        btnOk!!.setOnClickListener {
            if (!btnOk!!.isEnabled) {
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(editPassword!!.text.toString())) {
                ToastUtils.show(
                    LocaleController.getString(
                        "text_password_not_empty", R.string.text_password_not_empty
                    )
                )
                return@setOnClickListener
            }
//            if (checkPasswordRule(editPassword,true)){
//                return@setOnClickListener
//            }

            checkPassword()
        }
    }


    /**
     * 检测输入的密码是否符合规则
     */
    protected fun checkPasswordRule(et: TextView?, showErrorToast: Boolean): Boolean {
        if (et == null || et.length() == 0) {
            return false
        }
        val input = et.text.toString().trim { it <= ' ' }
        if (input.length < 8 || input!!.length > 16 || !RegexUtils.hasLetterAndNumber(
                input, false
            )
        ) {
            if (showErrorToast) {
                ToastUtils.show( LocaleController.getString(
                    "LoginPwdRule", R.string.LoginPwdRule
                ))
            }
            return false
        }
        return true
    }


    private fun needShowProgress() {
        progressDialog = AlertDialog(activity, 3)
        progressDialog.setCanCancel(true)
        progressDialog.show()
    }

    /**
     * 校验二次验证码  通过就重新登录
     */
    fun checkPassword() {
        if (TextUtils.isEmpty(editPassword.getText().toString())) {
            ToastUtils.show(
                LocaleController.getString(
                    "text_password_not_empty", R.string.text_password_not_empty
                )
            )
            return
        }

        val req: TL_paymentTrans<*> = TL_paymentTrans<Any?>()
        val jsonObject = JSONObject()
        jsonObject["businessKey"] = "password_check_login"
        jsonObject["currPwdHash"] = AesUtils.encryptToBase64(editPassword.text.toString())
        jsonObject["newPasswordHash"] = ""
        jsonObject["userName"] = userName
        req.data.data = jsonObject.toJSONString()
        Log.e("debug", "request===" + jsonObject.toJSONString())
        needShowProgress()

        //进入页面 先获取二次验证信息 判断是否已经存在 密码
        ConnectionsManager.getInstance(currentAccount).sendRequest(
            req,
            { response: TLObject, error: TL_error? ->
                AndroidUtilities.runOnUIThread {
                    if (error == null) {
                        Log.e(
                            "debug", "password_check_login response===" + JSONObject.toJSONString(
                                (response as TL_paymentTransResult).data
                            )
                        )
                        progressDialog.dismiss()
                        if (response is TL_paymentTransResult) {
                            val data = JSONObject.parse(
                                JSONObject.toJSONString(response.data)
                            ) as JSONObject
                            val resp = JSONObject.parse(data.getString("data")) as JSONObject
                            //402  NO_SETTING_PWD  未设置密码   0代表 已经设置过密码
                            if (resp.getInteger("code") == 403) {
                                ToastUtils.show(
                                    LocaleController.getString(
                                        "LoginPwdError", R.string.LoginPwdError
                                    )
                                )
                            } else if (resp.getInteger("code") == 404) {
                                ToastUtils.show(
                                    LocaleController.getString(
                                        "text_system_error", R.string.text_system_error
                                    )
                                )
                            } else if (resp.getInteger("code") == 408) {
                                ToastUtils.show(
                                    LocaleController.getString(
                                        "text_password_error_limit",
                                        R.string.text_password_error_limit
                                    )
                                )
                            } else if (resp.getInteger("code") == 0) {
                                dismiss()
                                onPasswordCheckListener.onPasswordCheck()
                            }
                        }
                    } else {
                        Log.e("debug", "password_check_login error===" + JSONObject.toJSONString(error))
                        progressDialog.dismiss()
                        if (error.text.contains("INVALID_PASSWORD")) {
                            ToastUtils.show(
                                LocaleController.getString(
                                    "LoginPwdError", R.string.LoginPwdError
                                )
                            )
                        } else if (error.text.contains("INTERNAL_ERROR")) {
                            ToastUtils.show(
                                LocaleController.getString(
                                    "text_system_error", R.string.text_system_error
                                )
                            )
                        } else if (error.text.contains("MANY_PASSWORD_ERROR")) {
                            ToastUtils.show(
                                LocaleController.getString(
                                    "text_password_error_limit", R.string.text_password_error_limit
                                )
                            )
                        }
                    }
                }
            },
            ConnectionsManager.RequestFlagFailOnServerErrors or ConnectionsManager.RequestFlagWithoutLogin
        )
    }

    interface OnPasswordCheckListener {
        fun onPasswordCheck()
    }

}