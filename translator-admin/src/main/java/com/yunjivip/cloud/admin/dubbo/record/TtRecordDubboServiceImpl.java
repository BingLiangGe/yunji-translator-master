package com.yunjivip.cloud.admin.dubbo.record;

import com.mongodb.client.result.UpdateResult;
import com.yunjivip.cloud.admin.mapper.record.TtRecordRepository;
import com.yunjivip.cloud.admin.model.record.TtRecord;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.record.TtRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Tt翻译记录DB远程操作接口实现
 *
 * @author: X-TAN
 * @date: 2021-05-26 12:53
 */
@Slf4j
@Service
@DubboService
public class TtRecordDubboServiceImpl implements TtRecordDubboService {

    @Autowired
    private TtRecordRepository ttRecordRepository;

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public Boolean insert(TtRecordDubboPO record) {
        try {
            TtRecord ttRecord = new TtRecord();
            BeanUtils.copyProperties(record, ttRecord);
            ttRecord.setCreateTime(LocalDateTime.now());
            //ttRecordRepository.insert(ttRecord);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("保存tt翻译记录异常：", e);
        }
        return Boolean.FALSE;
    }

    @Override
    public TtRecordVO getRecordBySeq(String seq, ApiAuthEntity auth) {
        TtRecord record=new TtRecord();
        record.setSeq(seq);
//        record.setTag(auth.getTag());
        Example<TtRecord> recordExample=Example.of(record);
        Optional<TtRecord> optional = ttRecordRepository.findOne(recordExample);
        if(optional.isPresent()){
            TtRecord ttRecord = optional.get();
            TtRecordVO vo=new TtRecordVO();
            vo.setId(ttRecord.getId());
            vo.setSeq(ttRecord.getSeq());
            vo.setBatch(ttRecord.getBatch());
            vo.setFrom(ttRecord.getFrom());
            vo.setTo(ttRecord.getTo());
            vo.setTime(ttRecord.getTime());
            vo.setContent(ttRecord.getContent());
            vo.setResult(ttRecord.getResult());
            vo.setStatus(ttRecord.getStatus());
            vo.setTaskState(ttRecord.getTaskState());
            return vo;
        }
        return null;
    }

    @Override
    public Boolean updateTaskState(String sid,long time,Boolean status, Integer taskState, String results) {
        Query query=new Query();
        query.addCriteria(Criteria.where("_id").is(sid));
        Update update=new Update();
        update.set("status",status);
        update.set("task_state",taskState);
        update.set("result",results);
        update.set("time",(System.currentTimeMillis()-time));
        UpdateResult updateResult = mongoTemplate.updateFirst(query, update, "tt_record");
        return updateResult.getModifiedCount()>0;
    }
}
