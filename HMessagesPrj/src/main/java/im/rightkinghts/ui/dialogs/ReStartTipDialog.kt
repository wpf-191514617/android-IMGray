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
class ReStartTipDialog(
    private val activity: FragmentActivity,
    private val onReStartListener: OnReStartListener
) : BaseDialog(activity, R.layout.dialog_restart_tip) {

    override fun onStart() {
        super.onStart()
        setWidthAndHeight(0.9F, 0F,Gravity.CENTER)
        setCanceledOnTouchOutside(true)
        setCancelable(false)
       findViewById<TextView>(R.id.tv_cancel)?.setOnClickListener {
           dismiss()
       }
       findViewById<TextView>(R.id.tv_restart)?.setOnClickListener {
           onReStartListener.onReStart()
       }
    }

    interface OnReStartListener {
        fun onReStart()
    }

}