package com.bjz.comm.net.utils;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.RequestBody;

/**
 * Copyright (C), 2019
 * <p>
 * Author : D
 * CreateDate: 2019/12/17
 * Description:   通过键值对方式构建json字符串或者okhttp的json格式请求体，支持链式调用。
 */
public class JsonCreateUtils {
    public static MapForJsonObject build(){
        return new MapForJsonObject();
    }

    public static class MapForJsonObject{
        Map<String, Object> map = new HashMap<String, Object>();
        Gson gson = new Gson();

        public MapForJsonObject addParam(String strKey, Object obj){
            map.put(strKey, obj);
            return this;
        }
        public RequestBody getHttpBody(){
            String json = gson.toJson(map);
            return RequestBody.create(MediaType.parse("application/json;charset=utf-8"), json);
        }

        public String getJsonString(){
            return gson.toJson(map);
        }
    }
}
