package com.yunjivip.cloud.ws.gateway.test.standalone.repository;

import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.test.standalone.model.AsrRequestModel;

/**
 * @author lihai
 * @create 2021-10-21 5:01 下午
 * @desc 领域驱动设计-仓库(Repository)
 */
public class AsrRepository {

  /**
   * @Author face
   * @Description 静态工厂
   * @Date 2021/10/21
   **/
  public static AsrRequestModel getTestAsrRepository(){
    AsrRequestModel repository = new AsrRequestModel();
    repository.setFlag("start");
    repository.setFrom(26);
    repository.setAction("asr");
    repository.setSeq("123456");
    repository.setAsrFormat("opus_ogg");
    repository.setDc(true);
    return  repository;
  }

}
