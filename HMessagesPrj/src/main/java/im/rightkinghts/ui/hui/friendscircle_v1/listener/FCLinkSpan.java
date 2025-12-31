package im.rightkinghts.ui.hui.friendscircle_v1.listener;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanUrlCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;


/**
 * 朋友圈电话，链接点击操作
 */
public class FCLinkSpan extends LinkSpan {
    private String url;
    private Context context;

    public FCLinkSpan(Context context, String url, int color, SpanUrlCallBack spanUrlCallBack) {
        super(url, color, spanUrlCallBack);
        this.context = context;
        this.url = url;
    }

    @Override
    public void onClick(View view) {
        super.onClick(view);
        if (view instanceof TextView) {
            ((TextView) view).setHighlightColor(Color.TRANSPARENT);
        }
        if (!TextUtils.isEmpty(url) && context != null) {
            if ((url.contains("tel:") && TextUtils.isDigitsOnly(url.replace("tel:", ""))) || TextUtils.isDigitsOnly(url)) {//电话号码
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(url));
                context.startActivity(intent);
            } else {//url
                if (Browser.isInternalUrl(url, null)) {
                    Browser.openUrl(context, url, true);
                } else {
                    String realUrl = url;
                    if (!realUrl.contains("://") && (!realUrl.startsWith("http://") || !realUrl.startsWith("https://"))) {
                        realUrl = "http://" + realUrl;
                    }
                    Intent intent = new Intent();
                    intent.setAction("android.intent.action.VIEW");
                    Uri content_url = Uri.parse(realUrl);
                    intent.setData(content_url);
                    context.startActivity(intent);
                }
            }
        }
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        super.updateDrawState(ds);
    }
}