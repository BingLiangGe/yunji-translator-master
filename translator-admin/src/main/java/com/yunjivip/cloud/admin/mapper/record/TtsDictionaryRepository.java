package com.yunjivip.cloud.admin.mapper.record;

import com.yunjivip.cloud.admin.model.record.TtsDictionary;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Tts字典DB操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 18:34
 */
@Repository
public interface TtsDictionaryRepository extends MongoRepository<TtsDictionary, String> {

}
