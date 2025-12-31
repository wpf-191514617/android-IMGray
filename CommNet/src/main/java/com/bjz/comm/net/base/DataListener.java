package com.bjz.comm.net.base;

/**
 * Data数据接口,所有由Model获取到的数据由此接口交付给Presenter
 */
public interface DataListener<T> {

    /**
     * 返回结果 如果result为null则表示失败
     * @param result 返回结果null表示失败
     */
    void onResponse(T result);
    void onError(Throwable throwable);
}
