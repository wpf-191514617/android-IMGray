package im.rightkinghts.ui.components;

import android.content.Context;
import android.os.Bundle;
import android.widget.LinearLayout;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * Version: 1.0
 * CreateDate: 2019/10/11 9:35
 * Description:
 * 类似接口约束，限制SlideView的特征
 */
public class SlideView extends LinearLayout {

    public SlideView(Context context) {
        super(context);
    }

    public String getHeaderName() {
        return "";
    }

    // 通过bundle存放值
    public void setParams(Bundle params, boolean restore) {

    }

    public Bundle getParams() {
        return null;
    }

    // 回退的回调
    public boolean onBackPressed(boolean force) {
        return true;
    }

    // 显示方法
    public void onShow() {

    }

    //
    public void onDestroyActivity() {

    }

    // 每个view下一步方式抽取
    public void onNextPressed() {

    }

    public void onCancelPressed() {

    }

    public void saveStateParams(Bundle bundle) {

    }

    public void restoreStateParams(Bundle bundle) {

    }

    public boolean needBackButton() {
        return false;
    }
}
