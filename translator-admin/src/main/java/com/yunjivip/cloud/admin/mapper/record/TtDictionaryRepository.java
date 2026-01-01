package com.yunjivip.cloud.admin.mapper.record;

import com.yunjivip.cloud.admin.model.record.TtDictionary;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Tt字典DB操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 18:34
 */
@Repository
public interface TtDictionaryRepository extends MongoRepository<TtDictionary, String> {
}
