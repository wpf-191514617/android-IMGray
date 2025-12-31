package im.rightkinghts.tgnet;

import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.constants.Constants;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/4 10:03
 * last-modify-date:  2019/12/4 10:03
 * description:
 */
public class ParamsUtil implements Constants {

    public static String toUserIdJson(String[] keyArray, Object... valueArray) {
        if (keyArray != null && valueArray != null && keyArray.length == valueArray.length) {
            List<String> keyList = new ArrayList<>(Arrays.asList(keyArray));
            List<Object> valueList = new ArrayList<>(Arrays.asList(valueArray));
            keyList.add("userId");
            valueList.add(UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId());
            keyList.add("version");
            valueList.add(API_VERSION);
            return toJson((String[]) keyList.toArray(), valueList.toArray());
        }
        return "";
    }

    public static String toUserIdJson(String businessKey, String[] keyArray, Object... valueArray) {
        if (keyArray != null && valueArray != null && keyArray.length == valueArray.length) {
            List<String> keyList = new ArrayList<>(Arrays.asList(keyArray));
            List<Object> valueList = new ArrayList<>(Arrays.asList(valueArray));
            keyList.add("userId");
            valueList.add(UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId());
            keyList.add("version");
            valueList.add(API_VERSION);
            if (businessKey != null) {
                keyList.add("businessKey");
                valueList.add(businessKey);
            }
            return toJson(keyList.toArray(new String[]{}), valueList.toArray());
        }
        return "";
    }

    public static String toJson(String[] keyArray, Object... valueArray) {
        if (keyArray != null && valueArray != null && keyArray.length == valueArray.length) {
            Map<String, Object> map = new HashMap<>();
            for (int i = 0; i < keyArray.length; i++) {
                if (keyArray[i] != null && valueArray[i] != null) {
                    map.put(keyArray[i], valueArray[i]);
                }
            }
            return toJson(map);
        }
        return "";
    }

    public static String toJson(Map<String, Object> map) {
        String jsonParam = "";
        if (map != null) {
            jsonParam = new JSONObject(map).toString();
        }
        return jsonParam;
    }

    public static com.alibaba.fastjson.JSONObject toJsonObj(String[] arg4, Object... arg5) {
        if (arg4 != null && arg5 != null && arg4.length == arg5.length) {
            com.alibaba.fastjson.JSONObject v0 = new com.alibaba.fastjson.JSONObject();
            int v1;
            for (v1 = 0; v1 < arg4.length; ++v1) {
                if (arg4[v1] != null && arg5[v1] != null) {
                    v0.put(arg4[v1], arg5[v1]);
                }
            }
            return v0;
        }
        return null;
    }

    public static String toJson(Object classBean) {
        return new Gson().toJson(classBean);
    }
}
