package com.yunjivip.cloud.core.utils.okhttp.utils;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.internal.Util;
import okio.BufferedSink;
import okio.Okio;
import okio.Source;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;

/**
 * 请求内容实体
 *
 * @author: X-TAN
 * @date: 2021-05-08 12:02
 */
public class MyRequestBody {

    public static RequestBody create(String contentType, final byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("content == null");
        } else {
            return new RequestBody() {

                @Override
                @Nullable
                public MediaType contentType() {
                    return MediaType.parse(null == contentType ? "application/octet-stream; charset=utf-8" : contentType);
                }

                @Override
                public long contentLength() {
                    return bytes.length;
                }

                @Override
                public void writeTo(@NotNull BufferedSink sink) throws IOException {
                    sink.write(bytes, 0, bytes.length);
                }
            };
        }
    }

    public static RequestBody createBlock(String contentType, final byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("content == null");
        } else {
            return new RequestBody() {
                //计算分块数
                int offset = 0;
                int count = 0;
                final int segmentSize = 4096;

                @Override
                @Nullable
                public MediaType contentType() {
                    return MediaType.parse(null == contentType ? "application/octet-stream; charset=utf-8" : contentType);
                }

                @Override
                public long contentLength() {
                    return bytes.length;
                }

                @Override
                public void writeTo(@NotNull BufferedSink sink) {
                    count = bytes.length / segmentSize + (bytes.length % segmentSize != 0 ? 1 : 0);
                    for (int i = 0; i < count; i++) {
                        int chunk = (i < count - 1) ? segmentSize : bytes.length - offset;
                        sink.getBuffer().write(bytes, offset, chunk);//每次写入SEGMENT_SIZE 字节
                        sink.getBuffer().flush();
                        offset += chunk;
                    }
                }
            };
        }
    }

    /**
     * 默认上传流
     *
     * @param bytes
     * @return
     */
    public static RequestBody create(final byte[] bytes) {
        return create(null, bytes);
    }

    public static RequestBody create(final File file) {
        if (file == null) {
            throw new NullPointerException("content == null");
        } else {
            return new RequestBody() {

                @Override
                @Nullable
                public MediaType contentType() {
                    return MediaType.parse("application/octet-stream; charset=utf-8");
                }

                @Override
                public long contentLength() {
                    return file.length();
                }

                @Override
                public void writeTo(@NotNull BufferedSink sink) throws IOException {
                    Source source = null;
                    try {
                        source = Okio.source(file);
                        sink.writeAll(source);
                    } finally {
                        if (null != source) Util.closeQuietly(source);
                    }
                }
            };
        }
    }

    public static RequestBody create(String contentType, String content) {
        if (content == null) {
            throw new NullPointerException("content == null");
        } else {
            return RequestBody.create(content, MediaType.parse(null == contentType ? "application/octet-stream; charset=utf-8" : contentType));
        }
    }

}
