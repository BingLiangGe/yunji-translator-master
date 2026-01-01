package com.yunjivip.cloud.admin.mapper.record;

import com.yunjivip.cloud.admin.model.record.TtsRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * tts音频合成记录DB操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 18:30
 */
@Repository
public interface TtsRecordRepository extends MongoRepository<TtsRecord, String> {

}
