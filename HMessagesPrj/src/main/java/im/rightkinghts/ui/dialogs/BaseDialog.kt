package im.rightkinghts.ui.dialogs

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import com.blankj.utilcode.util.ScreenUtils
import im.rightkinghts.messenger.R


/**
 *
 * @author create by yangyang1040553
 * 版本：1.0
 * 创建日期： 3/9/21
 * 描述： 加载动画弹窗
 */
open class BaseDialog(private val activity: Context, @LayoutRes var res: Int) :
    AlertDialog(activity) {

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        setContentView(res)
        this.setCanceledOnTouchOutside(false)
    }


    override fun onStart() {
        super.onStart()
    }

    /**
     *  根据宽高比例 设置dialog 大小
     * @param width Int
     * @param height Int
     */
    fun setWidthAndHeight(width: Float, height: Float, params: Int) {
        var windowParams: WindowManager.LayoutParams = window!!.attributes;
        windowParams.gravity = params
        // 自定义宽高

        if (height == 0F) {
            windowParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            windowParams.height = (ScreenUtils.getScreenHeight() * height).toInt()
        }

        if (width == 0F) {
            windowParams.width = ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            windowParams.width = (ScreenUtils.getScreenWidth() * width).toInt()
        }
        // 可以减轻 遮罩层的颜色深度
        windowParams.dimAmount = 0.6f
//        window!!.setBackgroundDrawable(context?.getDrawable(R.drawable.base_white_shape))
        window!!.setBackgroundDrawableResource(android.R.color.transparent)
        window!!.attributes = windowParams
    }

    /**
     *  根据真实宽高 设置dialog 大小
     * @param width Int
     * @param height Int
     */
    fun setWidthAndHeight(width: Int, height: Int,params: Int) {
        var windowParams: WindowManager.LayoutParams = window!!.attributes;
        windowParams.gravity = Gravity.CENTER;
        // 自定义宽高
        if (height == 0) {
            windowParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            windowParams.height = height
        }
        if (width == 0) {
            windowParams.width = ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            windowParams.width = width
        }
        // 可以减轻 遮罩层的颜色深度
        windowParams.dimAmount = 0.6f
//        window!!.setBackgroundDrawable(context?.getDrawable(R.drawable.base_white_shape))
        window!!.setBackgroundDrawableResource(android.R.color.transparent)
        window!!.attributes = windowParams
    }


    /**
     * 事件分发
     */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (isOutsideEditTextClick(v, ev)) {
                //隐藏软键盘
                val imm =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
                imm?.hideSoftInputFromWindow(v!!.windowToken, 0)
            }
            return super.dispatchTouchEvent(ev)
        }
        // 必不可少，否则所有的组件都不会有TouchEvent了
        return if (window!!.superDispatchTouchEvent(ev)) {
            true
        } else onTouchEvent(ev)
    }

    /**
     * 判断非EditText本身区域的点击事件
     */
    open fun isOutsideEditTextClick(v: View?, event: MotionEvent): Boolean {
        if (v != null && v is EditText) {
            val leftTop = intArrayOf(0, 0)
            //获取输入框当前的location位置
            v.getLocationInWindow(leftTop)
            val left = leftTop[0]
            val top = leftTop[1]
            val bottom = top + v.getHeight()
            val right = left + v.getWidth()
            return !(event.x > left && event.x < right && event.y > top && event.y < bottom)
        }
        return false
    }


    fun setDarkBg(bg: Float) {
        val windowParams: WindowManager.LayoutParams = window!!.attributes;
        windowParams.dimAmount = bg
        window!!.attributes = windowParams
    }
}