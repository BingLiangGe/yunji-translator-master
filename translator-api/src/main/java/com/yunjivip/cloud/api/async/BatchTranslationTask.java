package com.yunjivip.cloud.api.async;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.components.TtRecordComponent;
import com.yunjivip.cloud.api.dto.AsyncTranslationBatchDTO;
import com.yunjivip.cloud.api.dto.BatchDTO;
import com.yunjivip.cloud.api.property.NiuProperty;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtBatchResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/21
 */
@Slf4j
@Component
public class BatchTranslationTask {

    @Resource(name = "batchTranslationExecutor")
//    @Qualifier("batchTranslationExecutor")
    private AsyncTaskExecutor executor;

    @Autowired
    private NiuTranslationService niuTranslationService;

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @Autowired
    private TtRecordComponent ttRecordComponent;

    @Autowired
    private NiuProperty niuProperty;


    /**
     * 异步批量翻译
     * @param batchDTO
     * @param from
     * @param to
     * @param auth
     */
    @Async
    public void invoke(AsyncTranslationBatchDTO batchDTO, TransLangSupportVO from,TransLangSupportVO to, ApiAuthEntity auth){
        invokeSync(batchDTO, from, to, auth);
    }

    @SneakyThrows
    public List<BatchTranslationVO> invokeSync(AsyncTranslationBatchDTO batchDTO, TransLangSupportVO from,TransLangSupportVO to, ApiAuthEntity auth){
        log.info("批量翻译开始：");
        List<BatchTranslationVO> results = new ArrayList<>();
        List<Future<BatchTranslationVO>> futures = executorTask(batchDTO, from, to, auth);
        for (Future<BatchTranslationVO> future : futures) {
            //没完成并且没取消任务，空转
            while(!future.isDone() && !future.isCancelled()){}
            BatchTranslationVO vo= future.get();
            log.info("开始更新批量翻译记录状态");
            ttRecordDubboService.updateTaskState(vo.getSid(),(vo.getEndTime()-vo.getStartTime()),vo.isSuccess(),
                    vo.isSuccess()?1:-1,
                    vo.isSuccess()?vo.getResult():vo.getMsg());
            if(vo.isSuccess()){
                ttRecordComponent.saveDictionary(from.getLangId(),to.getLangId(),TranslatorNameEnum.NIU.name(),vo.getSource(),vo.getResult(),true);
            }
            results.add(vo);
        }
        return results;
    }

    /**
     * 执行翻译任务
     * @param batchDTO
     * @param from
     * @param to
     * @param auth
     * @return
     */
    private List<Future<BatchTranslationVO>> executorTask(AsyncTranslationBatchDTO batchDTO, TransLangSupportVO from,TransLangSupportVO to, ApiAuthEntity auth){
        List<Future<BatchTranslationVO>> futures=new ArrayList<>();
        List<BatchDTO> batchTexts = batchDTO.getBatchTexts();
        batchTexts.forEach(batchText ->{
            String sid = SnowFlake.nextStrId();
            String join = JSON.toJSONString(batchText.getTexts());
            //插入mongodb 初始化翻译状态
            log.info("初始化翻译记录");
            TtRecordDubboPO recordPO = TtRecordDubboPO.builder(0L, TranslationModeEnum.TT.name(), batchDTO.getFrom(), batchDTO.getTo(), TranslatorNameEnum.NIU.name(), sid, batchText.getSeq(), join, null, auth.getIp(), auth.getAppId(), auth.getTag());
            recordPO.setTaskState(0);
            recordPO.setBatch(true);
            ttRecordDubboService.insert(recordPO);
            Future<BatchTranslationVO> batchTranslationFuture = concurrentTranslation(batchText,from ,to,sid);
            futures.add(batchTranslationFuture);
        });
        return futures;
    }

    /**
     * 并发翻译
     * @param batchDTO
     * @return
     */
    private Future<BatchTranslationVO> concurrentTranslation(BatchDTO batchDTO,TransLangSupportVO from,TransLangSupportVO to,String sid){
        return executor.submit(new Callable<BatchTranslationVO>() {
            @Override
            public BatchTranslationVO call() throws Exception {
                long startTime=System.currentTimeMillis();
                BatchTranslationVO vo=null;
                try {
                    String join=JSON.toJSONString(batchDTO.getTexts());
                    //命中缓存
                    TtDictionaryDubboPO dictionary = ttDictionaryDubboService.findById(from.getLangId(),to.getLangId(),join);
                    if (null != dictionary) {
                        log.info("批量翻译命中字典，sid：{}, seq：{}",sid,batchDTO.getSeq());
                        return BatchTranslationVO.builder(sid,batchDTO.getSeq(),0,0,true,join,dictionary.getResult());
                    }
                    ProviderTtBatchResponse batchResponse = niuTranslationService.translationBatch(NiuTtRequest.builder(
                                    from.getLanguageCode(), to.getLanguageCode(), niuProperty.getHost(), niuProperty.getApiKey()
                            ), batchDTO.getTexts()
                    );
                    vo = BatchTranslationVO.builder(sid,batchDTO.getSeq(),startTime,System.currentTimeMillis(), batchResponse.isSuccess(),join,(batchResponse.isSuccess()? JSON.toJSONString(batchResponse.getTexts()): batchDTO.getSeq()));
                }catch (Exception e){
                    //记录异常信息
                    log.info("翻译异常,开始记录异常信息. sid：{}, seq：{}",sid,batchDTO.getSeq());
                    vo = BatchTranslationVO.builder(sid,batchDTO.getSeq(),startTime,System.currentTimeMillis(),false,JSON.toJSONString(batchDTO.getTexts()),e.getMessage());
                }
                return vo;
            }
        });
    }
}
