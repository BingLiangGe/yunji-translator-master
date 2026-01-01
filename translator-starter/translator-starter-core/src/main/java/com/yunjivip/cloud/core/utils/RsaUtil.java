package com.yunjivip.cloud.core.utils;

import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/23
 */
public class RsaUtil {

    /**
     * key 算法  RSA
     */
    public static final String KEY_ALGORITHM="RSA";
    /**
     * 秘钥算法
     */
    public static final String CIPHER_ALGORITHM="RSA/ECB/PKCS1Padding";
    /**
     * 签名算法
     */
    public static final String SIGNATURE_ALGORITHM="SHA256withRSA";

    /*RSA秘钥长度必须是64的倍数，在 512~65536之间。默认是1024 */
    public static final int KEY_SIZE=512;


    public static final String PUBLIC_KEY="publicKey";

    public static final String PRIVATE_KEY="privateKey";


    public static void main(String[] args) {

//        Map<String, String> keyMap = generateKey();
//
//        String publicKey = keyMap.get(PUBLIC_KEY);
//        String privateKey = keyMap.get(PRIVATE_KEY);
//
//        System.out.println("PUBLIC_KEY："+publicKey);
//        System.out.println(publicKey.length());
//        System.out.println("PRIVATE_KEY："+privateKey);
//        System.out.println(privateKey.length());

        String publickey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKduHa/dc+aULC+6vffZyZJFAHX2l9Q/DNWqKPksH7AHOx9MRIJx+Oz3GUGhxRvSaqn67RYBmdp6NdjV7kHpfusCAwEAAQ==";
        String privatekey = "MIIBVgIBADANBgkqhkiG9w0BAQEFAASCAUAwggE8AgEAAkEAp24dr91z5pQsL7q999nJkkUAdfaX1D8M1aoo+SwfsAc7H0xEgnH47PcZQaHFG9JqqfrtFgGZ2no12NXuQel+6wIDAQABAkB7jhRUUr0T/GZ7Nni37b0Ftuv3IWm71Gd5SaAA+SHNOODIa/u3CUqQUy2fpJ5v/W2D8F6Sbij1d9xc34KyDeHZAiEA/lE8+n4iJyGnnPiLKZeXxhhYJJzJ07O1Rm5Rg0/mdpcCIQCoibVjDzHd6EQnHgE87WGZUDolzltVFqWW1Cq9q+C4zQIhAI5Hct8NXBwaZwSZxHlzdxT7n6x0DzIiUyNhKrdVJzFnAiEAkWiWbYvrizhcrJ8vlEB+Z0cXlAyxMf1jCnmtEo3bSbUCIQD6JVso4SH2gp/g7R/URwH9/d2xuT9MthcArF1EuoqQDw==";
//        String decrypt = encrypt("1234560", publickey);
//        String decrypt1 = decrypt(decrypt, privatekey);
//        System.out.println(decrypt1);
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("appId","10004");
//        jsonObject.put("tag","123456");
//        String json = JSON.toJSONString(jsonObject);
//        String decrypt = encrypt(json, publickey);
//        System.out.println(decrypt);


//        String decrypt1 = decrypt(decrypt, publickey);
//        System.out.println(decrypt1);

        Map<Object, Object> hashMap = new HashMap<>(3);
        hashMap.put("tag","123456");
        hashMap.put("timestamp",System.currentTimeMillis());
        hashMap.put("appId","10004");
        String sign = sign(JSON.toJSONString(hashMap), privatekey);
        System.out.println(sign);
        boolean b = veritySign(JSON.toJSONString(hashMap), sign, publickey);
        System.out.println("检验签名是否正确："+b);
    }


    /**
     * 生成密钥对
     * @return
     */
    @SneakyThrows
    public static Map<String,String> generateKey(){
        KeyPairGenerator generator=KeyPairGenerator.getInstance(KEY_ALGORITHM);
        generator.initialize(KEY_SIZE);
        KeyPair keyPair = generator.generateKeyPair();
        RSAPublicKey publicKey= (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey= (RSAPrivateKey) keyPair.getPrivate();
        Map<String,String> keyMap=new HashMap<>();
        keyMap.put(PUBLIC_KEY,Base64.encodeBase64String(publicKey.getEncoded()));
        keyMap.put(PRIVATE_KEY,Base64.encodeBase64String(privateKey.getEncoded()));
        return keyMap;
    }


    /**
     * 获取公钥
     * @param publicKey
     * @return
     */
    public static PublicKey getPublicKey(String publicKey){
        try {
            byte[] bytes = Base64.decodeBase64(publicKey);
            X509EncodedKeySpec x509EncodedKeySpec=new X509EncodedKeySpec(bytes);
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            return keyFactory.generatePublic(x509EncodedKeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取私钥
     * @param privateKey
     * @return
     */
    public static PrivateKey getPrivateKey(String privateKey){
        try {
            byte[] bytes = Base64.decodeBase64(privateKey);
            PKCS8EncodedKeySpec pkcs8EncodedKeySpec=new PKCS8EncodedKeySpec(bytes);
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            return keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 私钥签名
     * @param data          签名数据
     * @param privateKey
     * @return
     */
    public static String sign(String data,String privateKey){
        String signature=null;
        byte[] signed=null;
        try {
            PrivateKey key = getPrivateKey(privateKey);
            Signature sign = Signature.getInstance(SIGNATURE_ALGORITHM);
            sign.initSign(key);
            sign.update(data.getBytes());
            signed=sign.sign();
            signature=Base64.encodeBase64String(signed);
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            e.printStackTrace();
        }
        return signature;
    }


    /**
     * 验签
     * @param data
     * @param signature
     * @param publicKey
     * @return
     */
    public static boolean veritySign(String data,String signature,String publicKey){
        PublicKey pkey = getPublicKey(publicKey);
        try {
            Signature sign = Signature.getInstance(SIGNATURE_ALGORITHM);
            sign.initVerify(pkey);
            sign.update(data.getBytes());
            return sign.verify(Base64.decodeBase64(signature));
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 公钥加密
     * @param text
     * @param publicKey
     * @return
     */
    public static String encrypt(String text,String publicKey){
        try {
            Key key = getPublicKey(publicKey);
            final Cipher cipher=Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE,key);
            byte[] bytes = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 私钥解密
     * @param encryptText
     * @param privateKey
     * @return
     */
    public static String decrypt(String encryptText,String privateKey){
        Key key = getPrivateKey(privateKey);
        try {
            final Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE,key);
            byte[] bytes = cipher.doFinal(Base64.decodeBase64(encryptText));
            return new String(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
