package im.rightkinghts.ui.hui.sysnotify;

import android.os.Bundle;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.View;

import androidx.annotation.NonNull;

import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;


public class SysNotifyAtTextClickableSpan extends ClickableSpan {
    public int mUserId;
    public BaseFragment mBaseFragment;

    public SysNotifyAtTextClickableSpan(int userid, BaseFragment baseFragment) {
        this.mUserId = userid;
        this.mBaseFragment = baseFragment;
    }

    @Override
    public void onClick(@NonNull View widget) {
        Bundle bundle = new Bundle();//跳转个人信息页面
        bundle.putInt("user_id", mUserId);
        mBaseFragment.presentFragment(new NewProfileActivity(bundle));
    }

    @Override
    public void updateDrawState(TextPaint ds) {
//        /** 给文字染色 **/
//        ds.setColor(color);
        /** 去掉下划线 ， 默认自带下划线 **/
        ds.setUnderlineText(false);
    }
}
