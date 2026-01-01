package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.microsoft.cognitiveservices.speech.*;
import com.yunjivip.cloud.core.loadbalance.KeyInfo;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.PooledObjectState;
import org.apache.commons.pool2.impl.AbandonedConfig;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.commons.pool2.impl.PooledSoftReference;

import java.lang.ref.SoftReference;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * MicrosoftTts 微软tts ws长连接版，优化延迟和对象管理
 * <p>
 * Created by mike on 2025/03/27
 */
@Slf4j
@RequiredArgsConstructor
public class MicrosoftTts {

    private static final MicrosoftTts INSTANCE = new MicrosoftTts(false);
    private static final MicrosoftTts SPEAKER_PROFILER_INSTANCE = new MicrosoftTts(true);

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(INSTANCE.pool::close));
        Runtime.getRuntime().addShutdownHook(new Thread(SPEAKER_PROFILER_INSTANCE.pool::close));
    }

    public static MicrosoftTts getInstance(boolean useSpeakerProfile) {
        return useSpeakerProfile ? SPEAKER_PROFILER_INSTANCE : INSTANCE;
    }

    private static final String SSML_PATTERN = "<speak version='1.0' xml:lang='en-US' xmlns='http://www.w3.org/2001/10/synthesis' xmlns:mstts='http://www.w3.org/2001/mstts'>"
            .concat("<voice name='%s'>")
            .concat("%s")
            .concat("</voice>")
            .concat("</speak>");
    private static final String LANG_TEXT_PATTERN = "<lang xml:lang='%s'>%s</lang>";
    private static final String speakerProfileIdPattern = "<mstts:ttsembedding speakerProfileId='%s'>"
            .concat("%s")
            .concat("</mstts:ttsembedding>");
    private final GenericObjectPool<SpeechSynthesizerObj> pool;

    private MicrosoftTts(boolean useSpeakerProfile) {
        GenericObjectPoolConfig<SpeechSynthesizerObj> poolConfig = createSynthesizerPool();
        // 创建废弃对象检测配置
        AbandonedConfig abandonedConfig = new AbandonedConfig();
        abandonedConfig.setRemoveAbandonedOnBorrow(true);    // 借对象时检测废弃
        abandonedConfig.setRemoveAbandonedOnMaintenance(true); // 维护任务时检测
        abandonedConfig.setRemoveAbandonedTimeout(10);       // 借出未归还超时时间设为10秒
        abandonedConfig.setLogAbandoned(true);               // 记录堆栈跟踪
        abandonedConfig.setRequireFullStackTrace(true);     // 记录完整堆栈
        this.pool = new GenericObjectPool<>(new SynthesizerPoolFactory(useSpeakerProfile), poolConfig, abandonedConfig);
    }

    private GenericObjectPoolConfig<SpeechSynthesizerObj> createSynthesizerPool() {
        GenericObjectPoolConfig<SpeechSynthesizerObj> poolConfig = new GenericObjectPoolConfig<>();
        poolConfig.setMaxTotal(100);                // 最大连接数
        poolConfig.setMaxIdle(10);                 // 最大空闲数量
        poolConfig.setMinIdle(1);                  // 最小空闲数量
        poolConfig.setBlockWhenExhausted(true);    // 资源耗尽时阻塞等待
        poolConfig.setMaxWaitMillis(3000);         // 创建对象超时时间（防止无限阻塞）
        poolConfig.setTestOnBorrow(true);          // 借出时验证对象是否有效
        poolConfig.setTestWhileIdle(true);         // 空闲时验证对象是否有效
        poolConfig.setTestOnReturn(true);          // 归还时验证对象是否有效
        poolConfig.setTimeBetweenEvictionRunsMillis(TimeUnit.SECONDS.toMillis(15)); // 逐出线程运行时间间隔
        poolConfig.setEvictionPolicy((config, underTest, idleCount) -> {
            PooledObjectState state = underTest.getState();
            boolean isActive = underTest.getObject().getActive().get();
            // 不是存活状态，对象无效（未通过检查），借出的对象长时间未被归还（超过了配置的最大等待时间）
            if (!isActive || state == PooledObjectState.INVALID || state == PooledObjectState.ABANDONED) {
                log.info("==>【微软TTS】驱逐连接 {} -> state: {}, createTime: {}, activeTimeMillis: {}, borrowedCount: {}, idleTimeMillis: {}, lastUsedTime: {}",
                        underTest.getObject(), underTest.getState(), underTest.getCreateTime(), underTest.getActiveTimeMillis(),
                        underTest.getBorrowedCount(), underTest.getIdleTimeMillis(), underTest.getLastUsedTime());
                return true;
            }
            return false;
        });
        return poolConfig;
    }

    public byte[] synthesis(String sid, String content, String speakerProfileId, String voice, String lang) {
        if (StrUtil.isBlank(content) || StrUtil.isBlank(voice) || StrUtil.isBlank(lang)) {
            return null;
        }
        SpeechSynthesisResult result = null;
        SpeechSynthesizerObj synthesizerObj = null;
        long microsoftTtsTimeoutMs = getMicrosoftTtsTimeoutMs();
        long start = System.currentTimeMillis();
        try {
            String ttsLangText = String.format(LANG_TEXT_PATTERN, lang, StringEscapeUtils.escapeXml11(content));
            String xmlContent;
            if (StrUtil.isNotBlank(speakerProfileId)) {
//                voice = "DragonLatestNeural"; // 与 PhoenixLatestNeural 相比具有优越的声音克隆相似性
                voice = "PhoenixLatestNeural"; // 具有比 DragonLatestNeural 更准确的发音和更低的延迟
                xmlContent = String.format(speakerProfileIdPattern, speakerProfileId, ttsLangText);
            } else {
                xmlContent = ttsLangText;
            }
            String ssml = String.format(SSML_PATTERN, voice, xmlContent);
            synthesizerObj = pool.borrowObject();
            SpeechSynthesizer synthesizer = synthesizerObj.getSynthesizer();

            result = synthesizer.SpeakSsmlAsync(ssml).get(microsoftTtsTimeoutMs, TimeUnit.MILLISECONDS);
            if (result.getReason() == ResultReason.SynthesizingAudioCompleted) {
                log.info("==>【微软TTS】耗时：{} ms, [{},{}], 字数: {}, audioLength: {}, sid: {}",
                        System.currentTimeMillis() - start, lang, voice, content.length(), result.getAudioLength(), sid);
                return result.getAudioData();
            } else {
                log.error("==>【微软TTS】语音合成失败, [{},{}], sid: {}, {}", lang, voice, sid, result.getReason());
            }
        } catch (TimeoutException e) {
            log.error("==>【微软TTS】语音合成超时, [{},{}], sid: {}, 配置超时时间：{} ms, content: {}",
                    lang, voice, sid, microsoftTtsTimeoutMs, content);
        } catch (Exception e) {
            log.error("==>【微软TTS】语音合成异常, [{},{}], sid: {}, content: {}", lang, voice, sid, content, e);
        } finally {
            Optional.ofNullable(synthesizerObj).ifPresent(pool::returnObject);
            IoUtil.close(result);
        }
        return null;
    }

    private static long getMicrosoftTtsTimeoutMs() {
        try {
            MicrosoftConfig microsoftConfig = SpringUtil.getBean(MicrosoftConfig.class);
            return microsoftConfig.getTts().getTimeoutMs();
        } catch (Exception e) {
            return 5000L;
        }
    }

    private static SpeechSynthesisOutputFormat getMicrosoftTtsOutputFormat() {
        try {
            MicrosoftConfig microsoftConfig = SpringUtil.getBean(MicrosoftConfig.class);
            return microsoftConfig.getTts().getOutputFormat();
        } catch (Exception e) {
            return SpeechSynthesisOutputFormat.Audio24Khz48KBitRateMonoMp3;
        }
    }

    @RequiredArgsConstructor
    public static class SynthesizerPoolFactory extends BasePooledObjectFactory<SpeechSynthesizerObj> {

        private static final long MAX_CREATE_WAIT_MILLS = 3000; // 创建实例最大等待时间
        private final boolean useSpeakerProfile;

        @Override
        @SneakyThrows
        public SpeechSynthesizerObj create() {
            KeyInfo subscriptionKey = useSpeakerProfile ? new KeyInfo(MicrosoftProperty.ttSpeakerProfilerSecretKey) : MicrosoftProperty.getTtsApiKey();
            SpeechConfig config = SpeechConfig.fromSubscription(subscriptionKey.getKey(), MicrosoftProperty.region);
            config.setSpeechSynthesisOutputFormat(getMicrosoftTtsOutputFormat());

            SpeechSynthesizer synthesizer = new SpeechSynthesizer(config, null);
            Connection connection = Connection.fromSpeechSynthesizer(synthesizer);
            CountDownLatch started = new CountDownLatch(1);
            AtomicBoolean active = new AtomicBoolean(false);

            SpeechSynthesizerObj speechSynthesizerObj = new SpeechSynthesizerObj(config,
                    subscriptionKey, synthesizer, connection, active);
            connection.connected.addEventListener((s, e) -> {
                started.countDown();
                active.compareAndSet(false, true);
                log.info("==>【微软TTS】Create new synthesizer {}", speechSynthesizerObj);
            });
            connection.disconnected.addEventListener((s, e) -> {
                active.set(false);
                log.info("==>【微软TTS】Disconnected synthesizer {}", speechSynthesizerObj);
            });
            connection.openConnection(true);
            if (active.get() || started.await(MAX_CREATE_WAIT_MILLS, TimeUnit.MILLISECONDS)) {
                return speechSynthesizerObj;
            }
            throw new RuntimeException("==>【微软TTS】Create speech synthesizer failed");
        }

        @Override
        public PooledObject<SpeechSynthesizerObj> wrap(SpeechSynthesizerObj synthesizer) {
            return new PooledSoftReference<>(new SoftReference<>(synthesizer));
        }

        @Override
        public boolean validateObject(PooledObject<SpeechSynthesizerObj> p) {
            return p.getObject().getActive().get();
        }

        @Override
        public void destroyObject(PooledObject<SpeechSynthesizerObj> p) {
            SpeechSynthesizerObj synthesizer = p.getObject();
            log.info("==>【微软TTS】Destroy speech synthesizer {}", synthesizer);
            synthesizer.close();
        }
    }

    @RequiredArgsConstructor
    public static class SpeechSynthesizerObj {
        private static final AtomicLong speechSynthesizer_id_counter = new AtomicLong();
        private final Long id = speechSynthesizer_id_counter.incrementAndGet();
        private final SpeechConfig config;
        private final KeyInfo subscriptionKey;
        @Getter
        private final SpeechSynthesizer synthesizer;
        private final Connection connection;
        @Getter
        private final AtomicBoolean active;

        public void close() {
            try {
                config.close();
                connection.close();
                synthesizer.close();
                active.set(false);
            } finally {
                subscriptionKey.release();
            }
        }

        @Override
        public String toString() {
            return "SpeechSynthesizerObj{" + "id=" + id + ", active=" + active + '}';
        }
    }
}
