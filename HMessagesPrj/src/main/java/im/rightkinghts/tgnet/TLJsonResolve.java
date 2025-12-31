package im.rightkinghts.tgnet;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.GsonUtils;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.utils.apache.StringEscapeUtils;


/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/3 20:30
 * last-modify-date:  2019/12/5 11:41
 * description: 数据解析工具
 */
public class TLJsonResolve {

    public static String TAG = TLJsonResolve.class.getName();

    public static String getData(TLObject response) {
        String jsonData = null;
        if (response != null) {
            if (response instanceof TLRPC.TL_dataJSON) {
                jsonData = ((TLRPC.TL_dataJSON) response).data;
            } else {
                Field[] fields = response.getClass().getDeclaredFields();
                for (Field f : fields) {
                    if (TLRPC.TL_dataJSON.class.getName().equals(f.getType().getName())) {
                        f.setAccessible(true);
                        try {
                            Object o = f.get(response);
                            if (o != null) {
                                jsonData = ((TLRPC.TL_dataJSON) o).data;
//                                jsonData = StringEscapeUtils.unescapeJava(jsonData);
                            }
                        } catch (IllegalAccessException e) {
                            e.printStackTrace();
                        }
                        break;
                    }
                }
            }
        }
        return jsonData;
    }

    @NonNull
    public static <T> TLApiModel<T> parse(String jsonData, Class<?> clz) {
        TLRPC.TL_dataJSON dataJSON = new TLRPC.TL_dataJSON();
        dataJSON.data = jsonData;
        return parse(dataJSON, clz);
    }

    /**
     * 具体的json数据解析方法
     *
     * @param response 服务器返回的数据,可以直接是{@link TLObject},也可以直接是{@link TLRPC.TL_dataJSON},
     * @param clz      如果是解析的类的话,需要传类的class,
     * @return 返回一个带有 {@link TLApiModel}包裹的model,通过{@link TLApiModel#isSuccess()}可以直接成功or失败,
     * 服务器返回的错误信息 或者 解析的错误信息都会保存在这里面
     */
    @NonNull
    public static <T> TLApiModel<T> parse(TLObject response, Class<?> clz) {
        TLApiModel model = null;
        String errorMsg = null;
        try {
            String data = getData(response);
//            JSONObject j = new JSONObject(data);
            model = GsonUtils.fromJson(data, TLApiModel.class);
            if (model.data != null) {
                model.data = StringEscapeUtils.unescapeJava(model.data);
                if (model.data != null) {
                    try {
                        model.data = model.data.replaceAll("\"\\{", "{");
                    } catch (Exception e) {
                    }
                    try {
                        model.data = model.data.replaceAll("}\"", "}");
                    } catch (Exception e) {
                    }
                    try {
                        model.data = model.data.replaceAll("\"\\[", "[");
                    } catch (Exception e) {
                    }
                    try {
                        model.data = model.data.replaceAll("]\"", "]");
                    } catch (Exception e) {
                    }
                    if (model.data.startsWith("{")) {
                        model.model = GsonUtils.fromJson(model.data, clz);
//                        model.model = JSON.parse(model.data);
                    } else if (model.data.startsWith("[")) {
                        model.modelList = GsonUtils.fromJson(model.data, new ParameterizedTypeImpl(clz));
                    }
                }
            }
        } catch (Exception e) {
            errorMsg = e.getMessage();
            FileLog.e(TAG + " =====> " + e.getMessage());
        }
        if (model == null) {
            model = new TLApiModel();
            model.code = TLApiModel.PARSE_FAILED;
            if (errorMsg != null) {
                model.message = errorMsg;
            } else {
                model.message = LocaleController.getString("TLJsonResolveParseFaild", R.string.TLJsonResolveParseFaild);
            }
        }
        return model;
    }

    @NonNull
    public static <T> TLApiModel<T> parse3(TLObject response, Class<?> clz) {
        TLApiModel model = null;
        String errorMsg = null;
        try {
            String data = getData(response);
            model = GsonUtils.fromJson(data, TLApiModel.class);
            if (model.data != null) {
                if (model.data != null) {
                    if (model.data.startsWith("{")) {
                        model.model = GsonUtils.fromJson(model.data, clz);
                    } else if (model.data.startsWith("[")) {
                        model.modelList = GsonUtils.fromJson(model.data, new ParameterizedTypeImpl(clz));
                    }
                }
            }
        } catch (Exception e) {
            errorMsg = e.getMessage();
            FileLog.e(TAG + " =====> " + e.getMessage());
        }
        if (model == null) {
            model = new TLApiModel();
            model.code = TLApiModel.PARSE_FAILED;
            if (errorMsg != null) {
                model.message = errorMsg;
            } else {
                model.message = LocaleController.getString("TLJsonResolveParseFaild", R.string.TLJsonResolveParseFaild);
            }
        }
        return model;
    }

    private static class ParameterizedTypeImpl implements ParameterizedType {
        Class clazz;

        public ParameterizedTypeImpl(Class clz) {
            clazz = clz;
        }

        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{clazz};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    }
}
