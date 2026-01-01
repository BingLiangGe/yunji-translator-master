package com.yunjivip.cloud.dubbo.service.quickphras;

import com.yunjivip.cloud.dubbo.dto.ApplicationSceneDTO;
import com.yunjivip.cloud.dubbo.dto.QuickPhraseGroupDto;

import java.util.List;
/**
 * Dubbo 服务：根据场景ID获取快捷语分组
 */
public interface QuickPhraseDubboService {

    /**
     * 根据场景 ID 查询所有已启用的快捷语及其行内容
     *
     * @param sceneId 应用场景主键
     * @return 分组后的快捷语列表
     */
    QuickPhraseGroupDto listByScene(Integer sceneId);

    /**
     * 获取场景列表
     * @return
     */
    List<ApplicationSceneDTO> getListScenes();


    /**
     *
     * @param deviceTag
     * @return
     */
    QuickPhraseGroupDto getQuickPhraseGroupByDeviceTag(String deviceTag,Integer regionId);


}
