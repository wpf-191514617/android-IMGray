package im.rightkinghts.ui.hui.friendscircle.okhttphelper;


//import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-11-28 11:34
 * @description: AES加密解密
 */
public class AESHelper {

    // 算法名称
    final String KEY_ALGORITHM = "AES";
    // 加解密算法/模式/填充方式
    final String algorithmStr = "AES/CBC/PKCS7Padding";
    //
    private Key key;
    private Cipher cipher;
    byte[] iv;
    //不足16的长度的进行补充 跟后台统一
    public   byte[] PKCS7Padding(byte[] inputByte) throws Exception {
        //判断参数是否为空,为空抛出错误
        try {
            // 获字节长度
            int length = inputByte.length;
            // 补齐位数
            int leftLength = 16 - (length % 16 == 0 ? 16 : length % 16);
            // 定义新字节
            byte[] arrayReturn = new byte[length + leftLength];
            // 定义填充字节
            byte[] plusbyte = {0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e,
                    0x0f};

            // 是否满足为16字节倍数
            if (leftLength > 0) {
                // 不满足16倍数自动填充
                for (int i = 0; i < length + leftLength; i++) {
                    if (i < length) {
                        // 赋值
                        arrayReturn[i] = inputByte[i];
                    } else {
                        // 补齐位数
                        arrayReturn[i] = plusbyte[leftLength];
                    }
                }
            } else {
                // 为16字节倍数不需要补齐，直接返回
                iv = arrayReturn;
                return inputByte;
            }
            iv = arrayReturn;
            return arrayReturn;
        } catch (Exception e) {
            throw new Exception("数据异常，PKCS5Padding填充模式错误，异常抛出！" + e.getMessage());
        }

    }



    public void init(byte[] keyBytes) {
        try {
             keyBytes =    PKCS7Padding(keyBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }


        // 初始化
//        Security.addProvider(new BouncyCastleProvider());
        // 转化成JAVA的密钥格式
        key = new SecretKeySpec(keyBytes, KEY_ALGORITHM);
        try {
            // 初始化cipher
            cipher = Cipher.getInstance(algorithmStr, "BC");
        } catch (NoSuchAlgorithmException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchProviderException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 加密方法
     *
     * @param content  要加密的字符串
     * @param keyBytes 加密密钥
     * @return
     */
    public byte[] encrypt(byte[] content, byte[] keyBytes) {
        byte[] encryptedText = null;
        init(keyBytes);
        System.out.println("IV：" + new String(iv));
        try {
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            encryptedText = cipher.doFinal(content);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return encryptedText;
    }

    /**
     * 解密方法
     *
     * @param encryptedData 要解密的字符串
     * @param keyBytes      解密密钥
     * @return
     */
    public byte[] decrypt(byte[] encryptedData, byte[] keyBytes) {
        byte[] encryptedText = null;
        init(keyBytes);
        System.out.println("IV：" + new String(iv));
        try {
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            encryptedText = cipher.doFinal(encryptedData);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return encryptedText;
    }

}
