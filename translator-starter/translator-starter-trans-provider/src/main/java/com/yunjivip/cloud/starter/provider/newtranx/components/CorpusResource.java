package com.yunjivip.cloud.starter.provider.newtranx.components;


import com.yunjivip.cloud.starter.provider.newtranx.constant.Constant;
import com.yunjivip.cloud.starter.provider.newtranx.exception.ErrorType;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;

/**
 * 存储文件寻址
 */
@Slf4j
public class CorpusResource {

  private static final String storage = "/Users/lihai/Downloads/yunji-test/";

  public static void forceMkdir(File folder) {
    try {
      FileUtils.forceMkdir(folder);
    } catch (IOException e) {
      throw ErrorType.TypeCode.format(e, Constant.ResultCode.ERROR, "创建目录{0}失败", folder.getPath());
    }
  }

  public static File write(InputStream input, String code, Integer id, Integer segment, String language) throws IOException {
    File wav = CorpusResource.getTtsAutioTempFile(code, id, segment, language);
    IOUtils.copy(input, FileUtils.openOutputStream(wav));
    return wav;
  }

  public static File getTtsAutioFile(String meetingCode, Integer fragmentId, Integer segment, String language) {
//        this.storage + "/synthesis/" + meetingCode + "/" + fragmentId + ".mp3"

    File file = new File(MessageFormat.format("{0}/synthesis/{1}/{2}_{3}_{4}.mp3", storage, meetingCode, fragmentId, segment, language));

    CorpusResource.forceMkdir(file.getParentFile());

    return file;
  }

  public static File getTtsAutioTempFile(String meetingCode, Integer fragmentId, Integer segment, String language) {
//        return new File(this.storage + "/synthesis/" + meetingCode + "/" + fragmentId + ".wav");
    File file = new File(MessageFormat.format("{0}/synthesis/{1}/{2}_{3}_{4}.wav", storage, meetingCode, fragmentId, segment, language));

    CorpusResource.forceMkdir(file.getParentFile());

    return file;
  }

  public static String getTtsRestPath(String meetingCode, Integer fragmentId, Integer segment, String language) {
//        return new File(this.storage + "/synthesis/" + meetingCode + "/" + fileName);
//        return new File(MessageFormat.format("{0}/synthesis/{1}/{2}", this.storage, meetingCode, fileName));
    return MessageFormat.format("/meeting/{0}/synthesis/{1}/{2}/{3}/mp3", meetingCode, fragmentId, segment, language);
  }

  /**
   * 获取语音流临时文件
   *
   * @param code
   * @param channelId
   * @return
   */
  public File getAudioBytesFile(String code, String channelId) {
    File file = new File(storage + "/audio/" + code + "/audio_bytes_" + channelId + ".tmp");

    CorpusResource.forceMkdir(file.getParentFile());

    return file;
  }

  public boolean existsAudioBytesFile(String code, String channelId) {
    File file = new File(storage + "/audio/" + code + "/audio_bytes_" + channelId + ".tmp");
    return file.exists();
  }

  public File getCorpusWavFile(String meetingCode, int fragmentId) {
    File file = new File(storage + "/audio/" + meetingCode + "/corpus_" + fragmentId + ".wav");

    CorpusResource.forceMkdir(file.getParentFile());

    return file;
  }

  /**
   * 获取语音 RestURL
   *
   * @param meetingCode
   * @param fragmentId
   * @return
   */
  public String getHttpCorpusUrl(String meetingCode, int fragmentId) {
    File file = this.getCorpusWavFile(meetingCode, fragmentId);

    if (file.exists()) {
      return "/fragment/corpus/" + meetingCode + "/fragment/" + fragmentId + "/wav";
    }

    return null;
  }

  /// 译音

  /**
   * 语料时长
   *
   * @param begin
   * @param end
   * @return
   */
  public long getCorpusDuration(long begin, long end) {
    // 1毫秒 = 32字节
    if (begin > 0) {
      return (end - begin) / 32;
    }
    return 0L;
  }

  /**
   * 语料时长
   *
   * @param bytes 字节数
   * @return
   */
  public long getCorpusDurationByes(long bytes) {
    // 1毫秒 = 32字节
    if (bytes > 0) {
      return bytes / 32;
    }
    return 0L;
  }

  /**
   * 获取语料 Text 对应文本文件
   *
   * @param meetingCode
   * @param fragmentId
   * @return
   */
  public File getCorpusTextFile(String meetingCode, int fragmentId) {
    File file = new File(storage + "/audio/" + meetingCode + "/corpus_" + fragmentId + ".txt");

    CorpusResource.forceMkdir(file.getParentFile());

    return file;
  }

  /// 配置文件

  public File getConfigFile(String meetingCode, String fileName) {
    String shareFileName = meetingCode + "." + FilenameUtils.getExtension(fileName);

    return new File(storage + "/configure/" + shareFileName);
  }

  public File getShareConfigFile(String meetingCode, String shareFileName) {
    return new File(storage + "/configure/" + shareFileName);
  }

}
