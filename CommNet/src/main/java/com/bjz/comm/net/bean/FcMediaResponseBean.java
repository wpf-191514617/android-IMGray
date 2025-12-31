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
public class FcMediaResponseBean implements Serializable {
    private String Name;
    private String Hash;
    private String FileName;

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getHash() {
        return Hash;
    }

    public void setHash(String hash) {
        Hash = hash;
    }

    public String getFileName() {
        return FileName;
    }

    public void setFileName(String fileName) {
        FileName = fileName;
    }

    @Override
    public String toString() {
        return "FcMediaResponseBean{" +
                "Name='" + Name + '\'' +
                ", Hash='" + Hash + '\'' +
                ", FileName='" + FileName + '\'' +
                '}';
    }
}
