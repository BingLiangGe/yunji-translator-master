package com.yunjivip.cloud.starter.provider.newtranx.base;

import com.yunjivip.cloud.starter.provider.newtranx.client.MeetingASRClient;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileWaveStream {

    /* 常规 ASR 配置 */
//    private final int chunkSize = 3200, pauseTime /*毫秒*/ = 100;
   private static final int chunkSize = 2730, pauseTime /*毫秒*/ = 80;
//    private static final int chunkSize = 1024, pauseTime /*毫秒*/ = 80;

    // 间隔是否波动
    private boolean steady = true;

    // 语料
    private boolean corpus = false;

    private int index = 1;

    /* 源文件 */
    private File orig, dist;

    private long total, value;

    public static FileWaveStream of(File orig) {
        return FileWaveStream.of(orig, null);
    }

    public static FileWaveStream of(File orig, File dist) {
        FileWaveStream stream = new FileWaveStream();
        stream.orig = orig;
        stream.dist = dist;
        return stream;
    }

  /**
     * 输出字节数据
     */
    public void stream(Consumer<byte[]> consumer, long timeDelay) throws InterruptedException {
        Console.PRINTLN("延时", String.valueOf(timeDelay));
        for (int i = 0; i < timeDelay / 100; i++) {
            byte[] bytes = new byte[chunkSize];
            consumer.accept(bytes);
            Thread.sleep(100);
        }

        Console.PRIMARY.println("开始接入音频");
        this.stream(consumer);
    }

    /**
     * @Author face
     * @Description 流模式读取
     * @Date 2021/11/11
     **/
    public static void stream(Consumer<byte[]> consumer, InputStream input) {
        try {
            long value = 0;
            byte[] buffer = new byte[chunkSize];
            int counter = 0;
            while ((counter = input.read(buffer, 0, buffer.length)) != -1) {
                if (counter > 0) {
                    value += counter;
                    consumer.accept(buffer);
                    Thread.sleep(100);
                }
            }
        } catch (IOException e) {
            log.error("新译流模式读取异常",e);
            throw new RuntimeException("读取数据源失败", e);
        } catch (InterruptedException e) {
            log.error("新译流模式读取现成异常",e);
            throw new RuntimeException("线程休眠失败", e);
        }
    }

    /**
     * @Author face
     * @Description 修改文件读取
     * @Date 2021/11/11
     **/
  public static void stream(MeetingASRClient client,File file) {
    long value = 0;
    try (FileInputStream input = new FileInputStream(file)) {
      byte[] buffer = new byte[chunkSize];
      int counter = 0;
      while ((counter = input.read(buffer, 0, buffer.length)) != -1) {
        if (counter > 0) {
          value += counter;
          client.writeAndFlush(buffer);
          Thread.sleep(100);
        }
      }
    } catch (IOException e) {
      log.error("新译流模式读取异常",e);
      throw new RuntimeException("读取数据源失败", e);
    } catch (InterruptedException e) {
      log.error("新译流模式读取现成异常",e);
      throw new RuntimeException("线程休眠失败", e);
    }
  }

  public void stream(Consumer<byte[]> consumer) {
    this.total = orig.getTotalSpace();
    this.value = 0;

    try (FileInputStream input = new FileInputStream(orig)) {
      byte[] buffer = new byte[chunkSize];
      int counter = 0;
      int total = 0;
      while ((counter = input.read(buffer, 0, buffer.length)) != -1) {
        if (counter > 0) {
          value += counter;
          //this.stream.write(buffer);
          total = total+buffer.length;
          System.out.println("当前读取已经发送总字节："+total+",当前循环发送单次字节:"+buffer.length);
          consumer.accept(buffer);
          Thread.sleep(100);
        }
      }
    } catch (IOException e) {
      throw new RuntimeException("读取数据源失败", e);
    } catch (InterruptedException e) {
      throw new RuntimeException("线程休眠失败", e);
    }
    System.out.println("识别完成");
  }

    /// 打印进度

//    protected String heartbeat = "开始";

    /// 语料
//    private ByteArrayOutputStream stream = new ByteArrayOutputStream();

//    public void corpus(String text, /*该段音频前端点在整个音频中的位置偏移*/ int start, /*该段音频后端点在整个音频中的位置偏移*/ int end) {
//
//        Console.progress(this.index, text);
//
//        try {
//            String path = "sis-client/target/corpus/";
//
////            byte[] data;
////
////            while ((data = this.audio.poll()) != null) {
////                this.stream.write(data);
////            }
//
////            Console.PRINTLN("语料", MessageFormat.format("Bytes: {0}, start: {1}, end: {2}", this.stream.toByteArray().length, start, end));
//
//            byte[] bytes = Arrays.copyOfRange(this.stream.toByteArray(), start, end);
//
//            File file = new File(path + "corpus" + index + ".tmp");
//
//            FileUtils.writeByteArrayToFile(file, bytes);
//            WaveUtils.writeWaveHeader(file);
//            FileUtils.writeStringToFile(new File(path + "corpus" + (index++) + ".text"), text);
//        } catch (Exception e) {
//        }
//    }

}
