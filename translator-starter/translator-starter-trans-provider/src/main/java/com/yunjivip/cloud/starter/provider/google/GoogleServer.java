package com.yunjivip.cloud.starter.provider.google;


import com.google.cloud.speech.v1.*;
import com.google.cloud.texttospeech.v1.*;
import com.google.protobuf.ByteString;
import com.yunjivip.cloud.core.annotation.TransMonitorLog;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.google.enums.GoogleEnum;
import com.yunjivip.cloud.starter.provider.google.model.GoogleTTRequest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * 谷歌工具类
 */
@Slf4j
@Component
public class GoogleServer {


    /**
     * @Author ethon
     * @Description 谷歌TT
     * @Date 2023/11/16  4:16 PM
     **/
    public String textToText(GoogleTTRequest request) {
        String url = String.format("%s%s", request.getHost(), GoogleEnum.translate.getType());
        return OkUtil.instance(url).method(HttpMethod.POST).params("q", request.getText()).params("target", request.getTargetLanguageCode()).params("key", request.getKey()).execute();
    }

    /**
     * @Author ethon
     * @Description 新文本翻译，用于做翻译监控，文本翻译都替换成这种形式
     * @Date 2023/11/16  4:16 PM
     **/
    public String textToText2(String host, String secretKey, String sourceLanguageCode, String targetLanguageCode, String text, ApiAuthEntity auth) {
        String url = String.format("%s%s", host, GoogleEnum.translate.getType());
        return OkUtil.instance(url).method(HttpMethod.POST).params("q", text).params("target", targetLanguageCode).params("key", secretKey).execute();
    }

    /**
     * @Author ethon
     * @Description 谷歌TTS
     * @Date 2023/11/16  4:13 PM
     **/
    public byte[] textToVoice(String text, String languageCode, SsmlVoiceGender gender) {
        try (TextToSpeechClient textToSpeechClient = TextToSpeechClient.create()) {
            SynthesisInput input = SynthesisInput.newBuilder().setText(text).build();
            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder().setLanguageCode(languageCode).setSsmlGender(gender).build();
            AudioConfig audioConfig = AudioConfig.newBuilder().setAudioEncoding(AudioEncoding.LINEAR16).build();
            SynthesizeSpeechResponse response = textToSpeechClient.synthesizeSpeech(input, voice, audioConfig);
            ByteString audioContents = response.getAudioContent();
            return audioContents.toByteArray();
        } catch(IOException e) {
            log.info("谷歌TTS异常", e);
            return null;
        }
    }

    /**
     * @Author ethon
     * @Description 谷歌ASR
     * @Date 2023/11/16  4:15 PM
     **/
    public String voiceToText(String langCode, byte[] voice, AudioFormatEnum audioFormat) {
        try (SpeechClient speechClient = SpeechClient.create()) {
            ByteString audioBytes = ByteString.copyFrom(voice);
            RecognitionConfig config = RecognitionConfig.newBuilder().setEncoding(AudioFormatEnum.OPUS_OGG.equals(audioFormat) ? RecognitionConfig.AudioEncoding.OGG_OPUS : RecognitionConfig.AudioEncoding.LINEAR16)
                    .setSampleRateHertz(16000).setLanguageCode(langCode).setEnableAutomaticPunctuation(Boolean.TRUE).build();
            RecognitionAudio audio = RecognitionAudio.newBuilder().setContent(audioBytes).build();

            RecognizeResponse response = speechClient.recognize(config, audio);
            List<SpeechRecognitionResult> results = response.getResultsList();
            StringBuilder sb = new StringBuilder();
            for (SpeechRecognitionResult result : results) {
                SpeechRecognitionAlternative alternative = result.getAlternativesList().get(0);
                sb.append(alternative.getTranscript());
            }
            return sb.toString();
        } catch(IOException e) {
            log.info("谷歌ASR异常", e);
            return null;
        }
    }

    /**
     * 语音翻译成文本
     *
     * @param langCode
     * @param voice
     * @return
     */
    public String voiceToTextEncode(String langCode, byte[] voice) {
        try (SpeechClient speechClient = SpeechClient.create()) {
            ByteString audioBytes = ByteString.copyFrom(voice);
            // Builds the sync recognize request
            RecognitionConfig config = RecognitionConfig.newBuilder()
                    .setEncoding(RecognitionConfig.AudioEncoding.OGG_OPUS)
                    .setSampleRateHertz(16000)
                    .setLanguageCode(langCode)
                    .build();

            RecognitionAudio audio = RecognitionAudio.newBuilder()
                    .setContent(audioBytes)
                    .build();

            RecognizeResponse response = speechClient.recognize(config, audio);
            List<SpeechRecognitionResult> results = response.getResultsList();

            StringBuilder sb = new StringBuilder();
            for (SpeechRecognitionResult result : results) {
                SpeechRecognitionAlternative alternative = result.getAlternativesList().get(0);
                sb.append(alternative.getTranscript());
            }
            return sb.toString();
        } catch(IOException e) {
            log.info("google翻译 -> 异常：", e);
            return null;
        }
    }

    @SneakyThrows
    public static void main(String[] args) throws FileNotFoundException {
//        byte[] bytes = FileUtil.file2byte("/Users/cheng/Downloads/record2.opus");
//        voiceToTextEncode("zh", bytes);
        testTTV();
//        GoogleServer googleServer = new GoogleServer();
//        byte[] jps = googleServer.textToVoice("現在、次の2つの問題が見つかりました。1TTS音声の再生速度が速すぎる、テキストの2つの部分の翻訳が失敗する、3つのテキストの翻訳は中国語と英語の間の他の言語にしか変換できない。 、0から5の範囲では、デフォルトの発話速度であり、最も遅い発話速度でもありますが、すべてが通常の発話速度を大幅に上回っています。検査後、それは通常、通常の発話速度の2倍以上です。たとえば、映画を視聴しました通常の再生速度は、TTSの発音速度よりも2倍速く、わずかに遅くなります。", "jp", SsmlVoiceGender.FEMALE);
//        FileUtil.bytes2File(PcmWavUtil.parse(jps,24000), "/Users/mac/Downloads/test/google-tts-jp.wav");

//        Path path = Paths.get("D:/test/testOgg.ogg");
//        byte[] bytes = Files.readAllBytes(path);
//        String zh = voiceToText("zh", bytes, AudioFormatEnum.OPUS_OGG);
//        System.out.println(zh);
    }

    public static void testTTV() throws Exception {
        GoogleServer googleServer = new GoogleServer();
        String sourceText = "សំឡេងជួងសាលាបឋមសិក្សាបានបន្លឺឡើង។ Xiao Ming មិនមានម្តាយទេ។";
        String path = "/Users/mac/Downloads/test/google-tts-km.wav";
        byte[] bytes = googleServer.textToVoice(sourceText,"km-kh", SsmlVoiceGender.FEMALE);
        FileUtil.bytes2File(PcmWavUtil.parse(bytes,24000), path);
    }

    public void testTTS(){
        String languageCode = "km";
        String sourceText = "小学的钟声响起了。小明没有妈妈。";
        GoogleTTRequest googleTTRequest = GoogleTTRequest.builder().text(sourceText)
                .targetLanguageCode(languageCode).host("https://translation.googleapis.com")
                .key("AIzaSyAMavBBYxGifiaop-K4-_hd9y_WskY9FrY").build();
        String result = new GoogleServer().textToText(googleTTRequest);
        log.info("测试结果:{}",result);
    }
}
