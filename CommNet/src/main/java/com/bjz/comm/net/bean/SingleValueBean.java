package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-01-19 15:37
 * @description:
 */
public class SingleValueBean implements Serializable {
    private Object Value;

    public Object getValue() {
        return Value;
    }

    public void setValue(String value) {
        Value = value;
    }
}
