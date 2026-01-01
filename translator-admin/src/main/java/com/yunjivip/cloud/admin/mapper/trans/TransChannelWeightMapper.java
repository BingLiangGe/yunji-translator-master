package com.yunjivip.cloud.admin.mapper.trans;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransChannelWeight;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 翻译/语音服务提供者权重列表mapper
 *
 * @author: X-TAN
 * @date: 2021-05-11 17:58
 */
@Repository
public interface TransChannelWeightMapper extends BaseMapper<TransChannelWeight> {

  /**
   * @Author face
   * @Description 获取渠道下启用的
   * @Date 2021/11/10
   **/
  List<TransChannelWeight> selectEnableList();
}
