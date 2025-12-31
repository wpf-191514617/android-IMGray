package im.rightkinghts.tgnet;

import java.util.List;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * <p>
 * version: 1.0
 * create-date:  2019/12/4 20:20
 * last-modify-date:  2019/12/4 20:20
 * description: 标准返回Model
 */
public class TLApiModel2<T> {

    //解析失败
    public transient static final String PARSE_FAILED = "-9999";

    //服务器返回的code
    public String result_code = "0";
    //成功判断标准code
    private transient String successCode = "0";
    //成功 or 错误信息
    public String result_desc;
    //保存到是服务器返回数据的字符串
    public String result_data;
    public String business_key;
    //解析后得到的对象
    public transient T model;
    public transient List<T> modelList;

    public boolean isSuccess() {
        return successCode.equals(result_code);
    }
}
