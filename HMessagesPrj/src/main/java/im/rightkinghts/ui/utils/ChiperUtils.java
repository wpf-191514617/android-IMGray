package im.rightkinghts.ui.utils;

import android.text.TextUtils;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/27 20:44
 * last-modify-date:  2019/12/27 20:44
 * description:
 */
public class ChiperUtils {


    public static String md5(String string) {
        if (TextUtils.isEmpty(string)) {
            return "";
        }
        MessageDigest md5 = null;
        try {
            md5 = MessageDigest.getInstance("MD5");
            byte[] bytes = md5.digest(string.getBytes());
            String result = "";
            for (byte b : bytes) {
                String temp = Integer.toHexString(b & 0xff);
                if (temp.length() == 1) {
                    temp = "0" + temp;
                }
                result += temp;
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }


    /**
     * 加密
     *
     * @param text 需要加密的字符
     */
    public static String encrypt(String text) {
        if (TextUtils.isEmpty(text)) {
            return text;
        }
        try {
            byte[] result = encryptInternal(text);
            String pass = new String(Base64.encode(result, Base64.DEFAULT));
            pass = pass.replaceAll("\n", "");
            return pass;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static byte[] encryptInternal(String text) throws Exception {
        // 创建AES秘钥
        SecretKeySpec secretKeySpec = new SecretKeySpec("Wu^tdJ92hFBqb7kz".getBytes(), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec("0392039203920300".getBytes());
        // 创建密码器
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // 初始化加密器
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);
        // 加密
        return cipher.doFinal(text.getBytes("UTF-8"));
    }

    public static String decrypt(String content) {
        if (TextUtils.isEmpty(content)) {
            return content;
        }
        try {
            byte[] result = decryptInternal(content);
            return new String(result, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static byte[] decryptInternal(String content) throws Exception {
        // 创建AES秘钥
        byte[] byteMi = Base64.decode(content, Base64.DEFAULT);
        SecretKeySpec secretKeySpec = new SecretKeySpec("Wu^tdJ92hFBqb7kz".getBytes(), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec("0392039203920300".getBytes());
        // 创建密码器
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // 初始化解密器
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);
        return cipher.doFinal(byteMi);
    }

    public static byte[] decryptYunceng(String content) throws Exception {
        // 创建AES秘钥
        byte[] byteMi = Base64.decode(content, Base64.DEFAULT);
        SecretKeySpec secretKeySpec = new SecretKeySpec("2018201820182018".getBytes(), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec("1234567887654321".getBytes());
        // 创建密码器
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // 初始化解密器
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);
        return cipher.doFinal(byteMi);
    }

}
