package com.bjz.comm.net.bean;

/**
 * 换汇上传图片返回
 */
public class HuanHuiUploadFileResponseBean {

    public String Access_Hash;
    public int code;
    public String desc;
    public String furl;

    public boolean isSuccess() {
        return 0 == code;
    }
}
