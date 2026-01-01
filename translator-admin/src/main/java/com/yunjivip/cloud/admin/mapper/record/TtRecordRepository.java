package com.yunjivip.cloud.admin.mapper.record;

import com.yunjivip.cloud.admin.model.record.TtRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * tt翻译记录DB操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 18:30
 */
@Repository
public interface TtRecordRepository extends MongoRepository<TtRecord, String> {

}
