package com.bjz.comm.net.utils;

import java.io.File;
import java.io.IOException;

public class FileUtils {
    private static FileUtils mInstance;

    private FileUtils() {
    }

    public static FileUtils getInstance() {
        if (mInstance == null) {
            synchronized (FileUtils.class) {
                if (mInstance == null) {
                    mInstance = new FileUtils();
                }
            }
        }
        return mInstance;
    }


    /**
     * 获取图片文件上传的名字
     *
     * @param file
     * @return
     */
    public String getPicName(File file) {
        String md5 = null;
        try {
            md5 = MD5Utils.getFileMD5String(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        String namePro = md5 + "_" + file.length() + "_1_1" + "." + file.getName().substring(file.getName().lastIndexOf(".") + 1);
        return namePro;
    }

}
