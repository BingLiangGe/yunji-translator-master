package com.yunjivip.cloud.starter.provider.newtranx.asr;


import java.nio.charset.StandardCharsets;

/**
 * @author John
 * @description TODO
 * @since 2022-06-07  15:53
 */

public class ClientMsgHandler {
    /**
     *
     * @param bytes
     * @return
     */
    public String message(byte[] bytes){
        System.out.println(new String(bytes, StandardCharsets.UTF_8));
        return new String(bytes,StandardCharsets.UTF_8);
    }

    /**
     *
     * @param msg
     * @return
     */
    public String message(String msg){
        return msg;
    }
}
