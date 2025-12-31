package im.rightkinghts.ui.hui.friendscircle.okhttphelper;

import android.content.Context;

import com.google.android.exoplayer2.util.Log;
import com.socks.library.KLog;
import com.zhy.http.okhttp.callback.StringCallback;

import java.net.UnknownHostException;

import im.rightkinghts.ui.actionbar.AlertDialog;
import okhttp3.Call;
import okhttp3.Request;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-09 09:53
 * @description:
 */
public class OkHttpStringCallBack extends StringCallback {

    private AlertDialog progressDialog = null;
    private Context mContext = null;

    public OkHttpStringCallBack(Context mContext) {
        this.mContext = mContext;
        if (mContext != null) {
            progressDialog = new AlertDialog(mContext, 3);
            progressDialog.setCanCancel(false);
        }
    }

    public OkHttpStringCallBack() {
    }

    @Override
    public void onBefore(Request request, int id) {
        try {
            if (mContext == null) {
                return;
            }
            if (progressDialog == null) {
                progressDialog = new AlertDialog(mContext, 3);
                progressDialog.setCanCancel(false);
            }
            progressDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onAfter(int id) {
        try {
            if (progressDialog != null) {
                progressDialog.dismiss();
                progressDialog = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            progressDialog = null;
        }
    }

    @Override
    public void onError(Call call, Exception e, int id) {
        KLog.e("---------请求异常" + e.getMessage() + "   " + id);
        if (e instanceof UnknownHostException) {
            //ToastUtils.show("请检查网络！");
            return;
        }
        e.printStackTrace();
    }

    @Override
    public void onResponse(String response, int id) {
        KLog.d("");
        Log.e("okhttp", "onResponse：complete");

//        mTv.setText("onResponse:" + response);

//        switch (id)
//        {
//            case 100:
//                Toast.makeText(MainActivity.this, "http", Toast.LENGTH_SHORT).show();
//                break;
//            case 101:
//                Toast.makeText(MainActivity.this, "https", Toast.LENGTH_SHORT).show();
//                break;
//        }
    }

    @Override
    public void inProgress(float progress, long total, int id) {

    }
}
