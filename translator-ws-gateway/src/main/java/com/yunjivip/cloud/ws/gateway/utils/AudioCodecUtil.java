package com.yunjivip.cloud.ws.gateway.utils;

import com.hzh.natives.opus.OpusDecoder;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrBaseVO;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.util.ReferenceCountUtil;

import java.util.function.Consumer;

/**
 * 音频编解码工具类
 * <p>
 * Created by mike on 2025/07/03
 */
public class AudioCodecUtil {

    /**
     * 解码 ByteBuf，消费 ByteBuf
     */
    public static void decodeByteBuf(AsrBaseVO baseVO, ByteBuf byteBuf, Consumer<ByteBuf> consumer) {
        if (baseVO == null || byteBuf == null || consumer == null) {
            return;
        }
        // 需要手动释放的 ByteBuf
        ByteBuf releasableBuf = null;
        try {
            if (baseVO.getFormat() == AudioFormatEnum.OPUS) {
                // opus 解码
                releasableBuf = OpusDecoder.get(baseVO.getExtraParams().getAudioParams()).decode(byteBuf);
                consumer.accept(releasableBuf);
            } else {
                consumer.accept(byteBuf);
            }
        } finally {
            if (releasableBuf != null) {
                // 手动释放 ByteBuf
                ReferenceCountUtil.safeRelease(releasableBuf);
            }
        }
    }

    /**
     * 解码 ByteBuf，消费 byte[]
     */
    public static void decodeBytes(AsrBaseVO baseVO, ByteBuf byteBuf, Consumer<byte[]> consumer) {
        decodeByteBuf(baseVO, byteBuf, buf -> {
            byte[] bytes = ByteBufUtil.getBytes(buf);
            consumer.accept(bytes);
        });
    }
}
