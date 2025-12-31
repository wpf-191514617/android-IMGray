package com.bjz.comm.net.exception;

import androidx.annotation.Nullable;

import java.io.IOException;

public class ApiException extends IOException {

    private final String msg;
    private int code;

    public ApiException(int code,String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Nullable
    @Override
    public String getMessage() {
        if(msg!=null&&!msg.equals("")) {
            return msg;
        }else {
            return super.getMessage();
        }
    }

    public int getCode() {
        return code;
    }


}
