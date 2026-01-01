package com.yunjivip.cloud.admin.service.trans;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.trans.channel.TransDefaultSupport;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
public interface TransDefaultSupportService extends IService<TransDefaultSupport> {

    List<TransDefaultSupport> selectTransSupport(String channel, String model, Integer fromLangId);

    List<String> selectTransFroms(String channel, String model);

    boolean exitsTransSupport(Integer channel, String model, Integer fromLangId, Integer toLangId);

}
