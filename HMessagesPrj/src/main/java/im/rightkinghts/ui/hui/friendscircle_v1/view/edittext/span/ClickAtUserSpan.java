package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span;

import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.View;

import com.bjz.comm.net.bean.FCEntitysResponse;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanAtUserCallBack;


public class ClickAtUserSpan extends ClickableSpan {
    private int color;

    public ClickAtUserSpan(FCEntitysResponse FCEntitysResponse, int color, SpanAtUserCallBack spanClickCallBack) {
        this.color = color;
    }

    @Override
    public void onClick(View view) {
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        /** 给文字染色 **/
        ds.setColor(color);
        /** 去掉下划线 ， 默认自带下划线 **/
        ds.setUnderlineText(false);
    }

}
