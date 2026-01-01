package com.yunjivip.cloud.core.utils;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Aes加解密工具类
 * 模式 AES/CBC/Pkcs5Padding
 *
 * @author: X-TAN
 * @date: 2021-05-07 21:11
 */
public class AesUtil {
    /**
     * AES加解密
     */
    private static final String ALGORITHM = "AES";
    /**
     * 默认的初始化向量值
     */
    private static final String IV_DEFAULT = "g8v20drvOmIx2PuR";
    /**
     * 默认加密的KEY
     */
    private static final String KEY_DEFAULT = "8G5M4Ff9hel8fUA9";
    /**
     * 工作模式：CBC
     */
    private static final String TRANSFORM_CBC_NO = "AES/CBC/Pkcs5Padding";

    public static void init() {
        AesUtil.decryptCbcMode("df158f687fe68ead4d2f9576eece3e8d0151c8b963ceaf7c4154879adacb65de71047f79862afca886d2abb16435d7a1c3afc620e919aba00332d58dee7073eb", "ePkJDAsHutstWbyE", "BFOJzKiloAGPHely");
    }

    /**
     * 基于CBC工作模式的AES加密
     *
     * @param value 待加密字符串
     * @param key   秘钥，如果不填则使用默认值
     * @param iv    初始化向量值，如果不填则使用默认值
     */
    public static String encryptCbcMode(final String value, String key, String iv) {
        if (StringUtils.isNoneBlank(value)) {
            //如果key或iv为空，则使用默认值
            if (key == null || key.length() != 16) key = KEY_DEFAULT;
            if (iv == null || iv.length() != 16) iv = IV_DEFAULT;
            //密码
            final SecretKeySpec keySpec = new SecretKeySpec(getUTF8Bytes(key), ALGORITHM);
            //初始化向量器
            final IvParameterSpec ivParameterSpec = new IvParameterSpec(getUTF8Bytes(iv));
            try {
                Cipher encipher = Cipher.getInstance(TRANSFORM_CBC_NO);
                int blockSize = encipher.getBlockSize();
                byte[] dataBytes = value.getBytes();
                int length = dataBytes.length;
                //计算需填充长度
                if (length % blockSize != 0) {
                    length = length + (blockSize - (length % blockSize));
                }
                byte[] plaintext = new byte[length];
                //填充
                System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);
                //加密模式
                encipher.init(Cipher.ENCRYPT_MODE, keySpec, ivParameterSpec);
                //使用AES加密
                byte[] encrypted = encipher.doFinal(plaintext);
                //然后转成Hex返回
                return Hex.encodeHexString(encrypted);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return null;
    }

    /**
     * 基于CBC工作模式的AES解密
     *
     * @param encryptedStr AES加密之后的字符串
     * @param key          秘钥，如果不填则使用默认值
     * @param iv           初始化向量值，如果不填则使用默认值
     */
    public static String decryptCbcMode(final String encryptedStr, String key, String iv) {
        if (StringUtils.isNoneBlank(encryptedStr)) {
            //如果key或iv为空，则使用默认值
            if (key == null || key.length() != 16) key = KEY_DEFAULT;
            if (iv == null || iv.length() != 16) iv = IV_DEFAULT;
            //密码
            final SecretKeySpec keySpec = new SecretKeySpec(getUTF8Bytes(key), ALGORITHM);
//            初始化向量器
            final IvParameterSpec ivParameterSpec = new IvParameterSpec(getUTF8Bytes(iv));
            try {
                Cipher encipher = Cipher.getInstance(TRANSFORM_CBC_NO);
                //加密模式
                encipher.init(Cipher.DECRYPT_MODE, keySpec, ivParameterSpec);
                //先用BASE64解密
                byte[] encryptedBytes = Hex.decodeHex(encryptedStr);
                //然后再AES解密
                byte[] originalBytes = encipher.doFinal(encryptedBytes);
                //返回字符串
                return new String(originalBytes, StandardCharsets.UTF_8);
            } catch (Exception e) {
//                log.error("AES解密异常:", e);
            }
        }
        return null;
    }

    /**
     * 将字符串转化为UTF8格式的byte数组
     *
     * @param input the input string
     * @return UTF8 bytes
     */
    private static byte[] getUTF8Bytes(String input) {
        return input.getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        JSONObject tokenModel = new JSONObject();
        tokenModel.put("height", 320);
        tokenModel.put("width", 240);
        tokenModel.put("android", 23);
        tokenModel.put("android_id", "302747a0af95a1b8");
        tokenModel.put("appPackage", "com.yunji.f02");
        tokenModel.put("appName", "F02");
        tokenModel.put("appVer", "186");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "fOCIK");
        jsonObject.put("imei", "862561039852478");
        jsonObject.put("key", "FC08204D123SWSD12");
        jsonObject.put("appId", "2x2019ce");
        jsonObject.put("tokenModel", tokenModel);
        jsonObject.put("apiVersion", "v5");
        jsonObject.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        System.out.println(jsonObject.toJSONString());
        System.out.println(AesUtil.encryptCbcMode(jsonObject.toJSONString(), "J8dHweh73ve3MgxK", "SSNMxF2uSIR1rz2o"));

//        String s = AesUtils
//                .decryptCbcMode(
//                        "0dca914084b9ded170d7046df432d8cf45207ec2a2aaba412d44c221f8e4688240b3c12e5d83be0994717d47fbe472621749281d730e920c8588cfb8187253d0d910236c927dd55d7f537db2735b230e",
//                        "J8dHweh73ve3MgxK",
//                        "SSNMxF2uSIR1rz2o"
//                );
//        System.out.println(s);
    }
}