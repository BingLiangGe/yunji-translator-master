package com.yunjivip.cloud.admin.mapper.record;

import com.yunjivip.cloud.admin.model.record.AsrRecord;
import com.yunjivip.cloud.dubbo.dto.AsrRecordDTO;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * asr识别记录DB操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 18:30
 */
@Repository
public interface AsrRecordRepository extends MongoRepository<AsrRecord, String> {

    List<AsrRecord> findAsrRecordsBySeqIn(AsrRecordDTO asrRecordDTO);
}
