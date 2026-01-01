package com.yunjivip.cloud.starter.provider.youdao.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author qinghua
 * @2016年5月31日 下午8:33:41
 * @desc:MD5工具
 */
public class MD5Util {
    private static final Logger logger = LoggerFactory
        .getLogger(MD5Util.class);

    private static String byteArrayToHexString(byte[] b) {
        StringBuffer resultSb = new StringBuffer();
        for (int i = 0; i < b.length; i++)
            resultSb.append(byteToHexString(b[i]));

        return resultSb.toString();
    }

    private static String byteToHexString(byte b) {
        int n = b;
        if (n < 0)
            n += 256;
        int d1 = n / 16;
        int d2 = n % 16;
        return hexDigits[d1] + hexDigits[d2];
    }

    public static String MD5Encode(String origin, String charsetname) {
        String resultString = null;
        try {
            resultString = origin;
            MessageDigest md = MessageDigest.getInstance("MD5");
            if (charsetname == null || "".equals(charsetname))
                resultString = byteArrayToHexString(md.digest(resultString
                    .getBytes()));
            else
                resultString = byteArrayToHexString(md.digest(resultString
                    .getBytes(charsetname)));
        } catch (Exception exception) {
        }
        return resultString;
    }

    private static final String[] hexDigits = {"0", "1", "2", "3", "4", "5",
        "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};


    public static String toHexString(byte[] md5Bytes) {
        StringBuilder hexValue = new StringBuilder();
        for (int i = 0; i < md5Bytes.length; i++) {
            int val = md5Bytes[i] & 0xff;
            if (val < 16) {
                hexValue.append("0");
            }
            hexValue.append(Integer.toHexString(val));
        }
        return hexValue.toString();
    }

    public static String md5(String str) throws NoSuchAlgorithmException {
        return toHexString(digest(str));
    }

    private static final int BUFFER_SIZE = 8192;

    public static byte[] digest(String message) throws NoSuchAlgorithmException {
        return digest(message.getBytes());
    }

    public static byte[] digest(String message, String charsetName) throws NoSuchAlgorithmException, UnsupportedEncodingException {
        return digest(message.getBytes(charsetName));
    }

    public static byte[] digest(byte[] input) throws NoSuchAlgorithmException {
        return digest(input, 0, input.length);
    }

    public static byte[] digest(byte[] input, int offset, int len) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        messageDigest.update(input, offset, len);
        return messageDigest.digest();
    }

    public static byte[] digest(InputStream inputStream) throws NoSuchAlgorithmException, IOException {
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        byte[] bytes = new byte[BUFFER_SIZE];
        int byteCount;
        while ((byteCount = inputStream.read(bytes)) > 0) {
            messageDigest.update(bytes, 0, byteCount);
        }
        return messageDigest.digest();
    }


    /**
     * md5加密
     *
     * @param source
     * @return
     */
    public static StringBuffer getMD5(byte[] source) {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            logger.error(e.getMessage(), e);
            return null;
        }
        StringBuffer sb = new StringBuffer();
        try {
            md.update(source);
            byte[] tmp = md.digest();
            for (int i = 0; i < 16; i++) {
                byte byte0 = tmp[i];
                sb.append(hexDigits[byte0 >>> 4 & 0xf]);
                sb.append(hexDigits[byte0 & 0xf]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return sb;
    }

    /**
     * md5加密
     *
     * @param source
     * @return
     */
    public static StringBuffer getMD5(String source) {
        return getMD5(source.getBytes());
    }

    public static String encrypt(String source) {
        return encodeMd5(source.getBytes());
    }

    private static String encodeMd5(byte[] source) {
        try {
            return encodeHex(MessageDigest.getInstance("MD5").digest(source));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private static String encodeHex(byte[] bytes) {
        StringBuffer buffer = new StringBuffer(bytes.length * 2);
        for (int i = 0; i < bytes.length; i++) {
            if (((int) bytes[i] & 0xff) < 0x10)
                buffer.append("0");
            buffer.append(Long.toString((int) bytes[i] & 0xff, 16));
        }
        return buffer.toString();
    }

}
