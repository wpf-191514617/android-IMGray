package com.bjz.comm.net.utils;

import android.text.TextUtils;
import android.util.Log;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.exception.ApiException;
import com.bjz.comm.net.exception.KeyNotValidThrowable;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.concurrent.Callable;

import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

public class RxHelper {
    private static String TAG = RxHelper.class.getSimpleName();
    private HashMap<String, CompositeDisposable> mTaskDisposable = new HashMap<>();

    private static class RxHelperHolder {
        private static RxHelper instance = new RxHelper();
    }

    private RxHelper() {

    }

    public static RxHelper getInstance() {
        return RxHelperHolder.instance;
    }

    private void addTaskDisposable(String tag, Disposable disposable) {
        if (mTaskDisposable.get(tag) != null) {
            mTaskDisposable.get(tag).add(disposable);
        } else {
            CompositeDisposable compositeDisposable = new CompositeDisposable();
            compositeDisposable.add(disposable);
            mTaskDisposable.put(tag, compositeDisposable);
        }
    }

    public <T> void sendSimpleRequest(String tag, Observable<T> observable, Consumer<T> onNext, Consumer<Throwable> onError) {
        addTaskDisposable(tag, observable
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnComplete(() -> unSubscribeTask(tag))
                .subscribe(onNext, onError));
    }

    public <R> void sendRequest(String tag, Observable<BResponse<R>> observable, Consumer<BResponse<R>> onNext, Consumer<Throwable> onError) {
//        Disposable disposable = observable
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(onNext, onError);
//        addTaskDisposable(tag, disposable);

        Disposable disposable =
                send(observable)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnComplete(() -> unSubscribeTask(tag))
                        .subscribe(onNext, onError);
        addTaskDisposable(tag, disposable);
    }

    private <R> Observable send(Observable<R> observable) {
        return Observable.defer((Callable<ObservableSource<String>>) () -> {
            return Observable.just(HttpUtils.getInstance().getAuthorization());//传入token缓存
        }).flatMap((Function<String, ObservableSource<?>>) key -> {
//            if (TextUtils.isEmpty(key) && !request.skipCheckKeyValid()) {
            if (TextUtils.isEmpty(key)) {
                //token没有缓存，需要请求Token
                if (BuildVars.DEBUG_VERSION) {
                    Log.e(TAG, "TokenRequest = null");
                }
                return Observable.<R>error(new KeyNotValidThrowable());
            } else {
                //Token存在缓存，直接请求
                if (BuildVars.DEBUG_VERSION) {
                    Log.e(TAG, "TokenRequest = " + key);
                }
                return observable;
            }
        })
                .retryWhen(new Function<Observable<? extends Throwable>, ObservableSource<?>>() { //进入失败重试流程
                    private int retryCount = 0;

                    @Override
                    public ObservableSource<?> apply(Observable<? extends Throwable> throwableObservable) throws Exception {
                        return throwableObservable.flatMap((Function<Throwable, ObservableSource<?>>) throwable -> {
                            if (BuildVars.DEBUG_VERSION) {
                                Log.e(TAG, "TokenRequest retryCount = " + retryCount);
                            }
                            if (throwable instanceof KeyNotValidThrowable) {
                                //同一Request，有过一次KeyNotValidThrowable,则不再重试
                                if (BuildVars.DEBUG_VERSION) {
                                    Log.e(TAG, "TokenRequest KeyNotValidThrowable");
                                }
                                if (retryCount > 0) {
                                    return Observable.error(throwable);
                                } else {
                                    //token缓存不在，进入TokenLoader请求token
                                    retryCount++;
                                    return TokenLoader.getInstance().getNetTokenLocked();
                                }
                            } else if (throwable instanceof ApiException) {
                                //token过期的情况，重新获取token，并重试
                                if (BuildVars.DEBUG_VERSION) {
                                    Log.e(TAG, "TokenRequest ApiException");
                                }
                                ApiException apiException = (ApiException) throwable;
                                if (apiException.getCode() == 400) {
                                    if (retryCount > 0) {
                                        return Observable.error(throwable);
                                    } else {
                                        //token缓存失效，进入TokenLoader请求token
                                        retryCount++;
                                        return TokenLoader.getInstance().getNetTokenLocked();
                                    }
                                }
                            }
                            //其他类型错误，直接抛出，不再重试
                            return Observable.error(throwable);
                        });
                    }
                });


    }


    public void sendRequestNoData(String tag, Observable<BResponseNoData> observable, Consumer<BResponseNoData> onNext, Consumer<Throwable> onError) {
//        Disposable disposable = observable
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(onNext, onError);
//        addTaskDisposable(tag, disposable);

        Disposable disposable =
                send(observable)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnComplete(() -> unSubscribeTask(tag))
                        .subscribe(onNext, onError);
        addTaskDisposable(tag, disposable);
    }

    public <R> void sendCommRequest(String tag, Observable<R> observable, Consumer<R> onNext, Consumer<Throwable> onError) {
        Disposable disposable =
                send(observable)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnComplete(() -> unSubscribeTask(tag))
                        .subscribe(onNext, onError);
        addTaskDisposable(tag, disposable);
    }

    public void unSubscribeTask(String tag) {
        Disposable dis = mTaskDisposable.get(tag);
        if (dis != null) {
            if (!dis.isDisposed()) {
                dis.dispose();
            }
            mTaskDisposable.remove(tag);
        }
    }

//    public void unSubscribeTask(String tag, Disposable d) {
//        if (mTaskDisposable.get(tag) != null) {
//            mTaskDisposable.get(tag).remove(d);
//            if (mTaskDisposable.get(tag).size() <= 0) {
//                mTaskDisposable.remove(tag);
//            }
//        }
//    }

    public String getErrorInfo(Throwable throwable) {
        if (BuildVars.DEBUG_VERSION) {
            Log.e("TAG", "" + throwable.getMessage());
        }
        String errorInfo;
        if (throwable instanceof SocketTimeoutException) {
            errorInfo = "请求超时";
        } else if (throwable instanceof UnknownHostException) {
            errorInfo = "网络异常";
        } else if (throwable instanceof IOException) {
            errorInfo = "服务器异常";
        } else if (throwable instanceof JsonSyntaxException) {
            errorInfo = "返回数据异常";
        } else {
            errorInfo = "请求失败";
        }
        return errorInfo;
    }
}
