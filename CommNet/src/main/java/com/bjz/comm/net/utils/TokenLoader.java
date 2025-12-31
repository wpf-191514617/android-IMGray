package com.bjz.comm.net.utils;

import android.util.Log;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.listener.GetHttpTokenCallBack;

import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.Observable;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;

public class TokenLoader {
    public static final String TAG = TokenLoader.class.getSimpleName();
    private AtomicBoolean mRefreshing = new AtomicBoolean(false);
    private PublishSubject<String> mPublishSubject;
    private Observable<String> mTokenObservable;
    private GetHttpTokenCallBack callBack;

    private TokenLoader() {
        mTokenObservable = Observable.create((ObservableOnSubscribe<String>) e -> {
            if (callBack != null && e != null) {
                callBack.requestToken(e);
            }
        }).doOnNext(token -> {
            if (BuildVars.DEBUG_VERSION) {
                Log.d(TAG, "存储Token=" + token);
            }
            setCacheToken(token);
            mRefreshing.set(false);
        }).doOnError(throwable ->
                mRefreshing.set(false))
                .subscribeOn(Schedulers.io());
    }

    public static TokenLoader getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final TokenLoader INSTANCE = new TokenLoader();
    }

    public String getCacheToken() {
        return HttpUtils.getInstance().getAuthorization();
    }

    public void setCacheToken(String key) {
        HttpUtils.getInstance().setAuthorization(key);
    }

    /**
     * @return
     */
    public Observable<String> getNetTokenLocked() {
        if (mRefreshing.compareAndSet(false, true)) {
            if (BuildVars.DEBUG_VERSION) {
                Log.e(TAG, "没有请求，发起一次新的Token请求");
            }
            startTokenRequest();
        } else {
            if (BuildVars.DEBUG_VERSION) {
                Log.e(TAG, "已经有请求，直接返回等待");
            }
        }
        return mPublishSubject;
    }

    private void startTokenRequest() {
        mPublishSubject = PublishSubject.create();
        mTokenObservable.subscribe(mPublishSubject);
    }

    public void setCallBack(GetHttpTokenCallBack callBack) {
        this.callBack = callBack;
    }
}
