package com.yunjivip.cloud.starter.provider.microsfot.model;

import com.microsoft.cognitiveservices.speech.SpeechConfig;
import com.microsoft.cognitiveservices.speech.SpeechRecognizer;
import com.microsoft.cognitiveservices.speech.audio.*;
import lombok.Data;

/**
 * @author lihai
 * @create 2021-11-18 3:49 下午
 * @desc
 */
@Data
public class MicrosoftConnectionPool {

  private SpeechConfig speechConfig;

  private SpeechRecognizer recognizer;

  private PushAudioInputStream pushAudioInputStream;

  private AudioConfig audioConfig;

  public PushAudioInputStream getPushAudioInputStream(){
    if(this.pushAudioInputStream==null){
      this.pushAudioInputStream= AudioInputStream.createPushStream(AudioStreamFormat.getCompressedFormat(AudioStreamContainerFormat.OGG_OPUS));
    }
    return this.pushAudioInputStream;
  }

}
