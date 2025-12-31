package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span;

import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.view.View;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanUrlCallBack;


public class LinkSpan extends ClickableSpan {

    private String url;
    private SpanUrlCallBack spanUrlCallBack;
    private int color;

    public LinkSpan(String url, int color, SpanUrlCallBack spanUrlCallBack) {
        this.url = url;
        this.spanUrlCallBack = spanUrlCallBack;
        this.color = color;
    }

    @Override
    public void onClick(View widget) {
        if ((url.contains("tel:") && TextUtils.isDigitsOnly(url.replace("tel:", ""))) || TextUtils.isDigitsOnly(url)) {
            if (spanUrlCallBack != null)
                spanUrlCallBack.phone(widget, url);
        } else {
            if (spanUrlCallBack != null)
                spanUrlCallBack.url(widget, url);
        }
    }


    @Override
    public void updateDrawState(TextPaint ds) {
        ds.setColor(color);
        /** 是否去掉下划线 ， 默认自带下划线 **/
        ds.setUnderlineText(false);//电话
        /*if ((url.contains("tel:") && TextUtils.isDigitsOnly(url.replace("tel:", ""))) || TextUtils.isDigitsOnly(url)) {
            ds.setUnderlineText(false);//电话
        }else {
            ds.setUnderlineText(true);//网址
        }*/
    }
}
