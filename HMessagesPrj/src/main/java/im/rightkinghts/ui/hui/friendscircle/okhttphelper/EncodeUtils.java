package im.rightkinghts.ui.hui.friendscircle.okhttphelper;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.util.Base64;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-09 10:39
 * @description:
 */
public class EncodeUtils {

    /**
     * 加密后的字节转成16进制
     * @param enc0
     * @return
     */
    public static String byte2Hex(byte[] enc0) {
        String strHex = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < enc0.length; n++) {
            strHex = Integer.toHexString(enc0[n] & 0xFF);
            sb.append((strHex.length() == 1) ? "0" + strHex : strHex); // 每个字节由两个字符表示，位数不够，高位补0
        }
        return sb.toString().trim();
    }

    /**
     * hex转byte
     *
     * @param hex
     * @return    接收输入的时候需要用到
     */
    public static byte[] hex2Byte(String hex) {
        int m = 0, n = 0;
        int byteLen = hex.length() / 2; // 每两个字符描述一个字节
        byte[] ret = new byte[byteLen];
        for (int i = 0; i < byteLen; i++) {
            m = i * 2 + 1;
            n = m + 1;
            int intVal = Integer.decode("0x" + hex.substring(i * 2, m) + hex.substring(m, n));
            ret[i] = Byte.valueOf((byte) intVal);
        }
        return ret;
    }

    /**

     * 将图片转换成Base64编码的字符串

     */
    public static String imageToBase64(String path){
        if(TextUtils.isEmpty(path)){
            return null;
        }
        InputStream is = null;
        byte[] data = null;
        String result = null;
        try{
            is = new FileInputStream(path);
            //创建一个字符流大小的数组。
            data = new byte[is.available()];
            //写入数组
            is.read(data);
            //用默认的编码格式进行编码
            result = Base64.encodeToString(data,Base64.DEFAULT);
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            if(null !=is){
                try {
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return result;
    }

    /**

     * 将Base64编码的字符串转换成图片

     */
    public static Bitmap stringtoBitmap(String strBase64) {
        //将字符串转换成Bitmap类型
        Bitmap bitmap = null;
        String strTmp = "";
        if(strBase64.startsWith("data:image")){ //包含data:image/png;base64, 这种字符需要去掉
            strTmp = strBase64.substring(strBase64.indexOf("base64,") + 7);
        }else
            strTmp = strBase64;
        try {
            byte[] bitmapArray;
            bitmapArray = Base64.decode(strTmp, Base64.DEFAULT);
            bitmap = BitmapFactory.decodeByteArray(bitmapArray, 0, bitmapArray.length);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bitmap;
    }
}
