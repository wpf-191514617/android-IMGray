package im.rightkinghts.tgnet;

import android.text.TextUtils;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.TokenRequest;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.listener.GetHttpTokenCallBack;
import com.google.gson.Gson;
import com.socks.library.KLog;

import java.util.concurrent.TimeUnit;

import im.rightkinghts.javaBean.AllTokenResponse;
import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.UserConfig;
import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.ObservableSource;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

/**
 * 通过im请求朋友圈token
 */
public class FCTokenRequestCallback implements GetHttpTokenCallBack {
    private static final String TAG = FCTokenRequestCallback.class.getSimpleName();

    private boolean im = true;

    public static FCTokenRequestCallback getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final FCTokenRequestCallback INSTANCE = new FCTokenRequestCallback();
    }

    private Disposable disposable = null;

    // TODO: 2020/4/17 朋友圈获取TOKEN方式
    @Override
    public void requestToken(ObservableEmitter<String> ef) {
        KLog.e("TAG", "获取Token start");
        if (im) {
            //socket请求token方式
            if (disposable != null && !disposable.isDisposed()) {
                disposable.dispose();
                disposable = null;
            }
            disposable = Observable.create(new ObservableOnSubscribe<String>() {
                @Override
                public void subscribe(ObservableEmitter<String> e) throws Exception {
                    TLRPCBasic.TL_GetToken req = new TLRPCBasic.TL_GetToken();
                    req.friendCircle = true;
                    AccountInstance instance = AccountInstance.getInstance(UserConfig.selectedAccount);
                    instance.getConnectionsManager().sendRequest(req, (response, error) -> {
                        if (response instanceof TLRPCBasic.TL_AllToken) {
                            TLRPCBasic.TL_AllToken tl_allToken = (TLRPCBasic.TL_AllToken) response;
                            TLRPC.TL_dataJSON tokens = tl_allToken.tokens;
                            if (tokens != null) {
//                                KLog.e(TAG, "获取朋友圈Token data == " + new Gson().toJson(tokens));
                                String data = tokens.data;
                                if (!TextUtils.isEmpty(data)) {
                                    try {
                                        AllTokenResponse tokenResponse = new Gson().fromJson(data, AllTokenResponse.class);
                                        if (tokenResponse != null) {
                                            String momenttoken = tokenResponse.getMomenttoken();
                                            KLog.e(TAG, "获取朋友圈Token == " + momenttoken);
                                            e.onNext(momenttoken);
                                        }
                                    } catch (Exception exception) {
                                        KLog.e(TAG, "获取朋友圈Token error == " + exception.getMessage());
                                        e.onError(exception);
                                    }

                                } else {
                                    KLog.e(TAG, "获取朋友圈Token data == null ");
                                    e.onError(new Throwable("获取Token失败"));
                                }
                            } else {
                                KLog.e(TAG, "获取朋友圈Token error == " + error.text);
                                e.onError(new Throwable(error.text == null ? "获取Token失败" : error.text));
                            }
                        } else {
                            KLog.e(TAG, "获取朋友圈Token error == " + error.text);
//                                        e.onError(new Throwable(error.text == null ? "获取Token失败" : error.text));
                        }

                    });
                }
            })
                    .timeout(5, TimeUnit.SECONDS)//每次请求5s超时
                    .retryWhen(new Function<Observable<Throwable>, ObservableSource<String>>() {
                        private int retryCount = 0;

                        @Override
                        public ObservableSource<String> apply(Observable<Throwable> throwableObservable) throws Exception {
                            return throwableObservable.flatMap(new Function<Throwable, ObservableSource<String>>() {
                                @Override
                                public ObservableSource<String> apply(Throwable throwable) throws Exception {
                                    retryCount++;
                                    KLog.e(TAG, "获取朋友圈Token retryThrowable = " + throwable.getMessage());
                                    KLog.e(TAG, "获取朋友圈Token retryCount = " + retryCount);
                                    if (retryCount == 3) {
                                        //失败次数达到阈值，更改请求策略
                                        return Observable.just("");
                                    } else if (retryCount > 3) {
                                        //失败次数超过阈值，抛出失败，放弃请求
                                        return Observable.error(throwable);
                                    } else {
                                        //再次请求token
                                        return Observable.just("");
                                    }
                                }
                            });
                        }
                    }).subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        if (disposable != null && !disposable.isDisposed()) {
                            disposable.dispose();
                            disposable = null;
                        }
                        ef.onNext(o);
                    }, throwable -> {
                        if (disposable != null && !disposable.isDisposed()) {
                            disposable.dispose();
                            disposable = null;
                        }
                        ef.onError(throwable);
                    });

        } else {
            //http请求token方式
            int clientUserId = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
            Observable<BResponse<TokenRequest>> token = ApiFactory.getInstance().getApiMomentForum().getToken(clientUserId);
            token.subscribeOn(Schedulers.io())
                    .subscribe(tokenRequestBResponse -> {
                                if (tokenRequestBResponse.isState() && tokenRequestBResponse.Data != null) {
                                    ef.onNext(tokenRequestBResponse.Data.getToken());
                                } else {
                                    ef.onError(new Throwable("获取token失败"));
                                }
                            },
                            throwable ->
                                    ef.onError(throwable));

        }
    }

}
