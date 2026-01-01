package com.yunjivip.cloud.admin.dubbo.devicescene;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunjivip.cloud.admin.mapper.devicescene.ApplicationSceneMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.DeviceSceneMapMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.QuickPhraseLineMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.QuickPhraseMapper;
import com.yunjivip.cloud.admin.model.devicescene.ApplicationScene;
import com.yunjivip.cloud.admin.model.devicescene.DeviceSceneMap;
import com.yunjivip.cloud.admin.model.devicescene.QuickPhrase;
import com.yunjivip.cloud.admin.model.devicescene.QuickPhraseLine;
import com.yunjivip.cloud.admin.service.quickphras.QuickPhraseService;
import com.yunjivip.cloud.dubbo.dto.ApplicationSceneDTO;
import com.yunjivip.cloud.dubbo.dto.QuickPhraseGroupDto;
import com.yunjivip.cloud.dubbo.service.quickphras.QuickPhraseDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@DubboService
@Slf4j
public class QuickPhraseDubboServiceImpl implements QuickPhraseDubboService {

    @Resource
    private QuickPhraseService quickPhraseService;


    @Resource
    private DeviceSceneMapMapper deviceSceneMapMapper;
    @Resource
    private QuickPhraseMapper quickPhraseMapper;
    @Resource
    private QuickPhraseLineMapper quickPhraseLineMapper;
    @Resource
    private ApplicationSceneMapper applicationSceneMapper;


    @Override
    public QuickPhraseGroupDto listByScene(Integer sceneId) {
        QuickPhraseGroupDto vo = quickPhraseService.getSingleQuickPhrase(sceneId);  // 修改为获取单一数据的方法
        if (vo == null) {
            return null;
        }
        // 直接映射单一的 DTO
        QuickPhraseGroupDto dto = new QuickPhraseGroupDto();
        dto.setSceneId(vo.getSceneId());
        dto.setSceneName(vo.getSceneName());
        dto.setTitle(vo.getTitle());
        dto.setContent(vo.getContent());

        return dto;
    }


    @Override
    public List<ApplicationSceneDTO> getListScenes() {
        List<ApplicationScene> scenes = quickPhraseService.listEnabledScenes();
        return scenes.stream().map(scene -> {
            ApplicationSceneDTO dto = new ApplicationSceneDTO();
            BeanUtils.copyProperties(scene, dto);
            return dto;
        }).collect(Collectors.toList());
    }
    @Override
    public QuickPhraseGroupDto getQuickPhraseGroupByDeviceTag(String deviceTag, Integer regionId) {
        log.info("【便捷语查询】开始，deviceTag={}, regionId={}", deviceTag, regionId);

        // 1. 优先查设备场景映射表，增加regionId过滤
        Long quickSceneId = null;
        DeviceSceneMap sceneMap = deviceSceneMapMapper.selectOne(
                new LambdaQueryWrapper<DeviceSceneMap>()
                        .eq(DeviceSceneMap::getDeviceTag, deviceTag)
                        .eq(DeviceSceneMap::getRegionId, regionId)
        );
        if (sceneMap != null && sceneMap.getQuickSceneId() != null) {
            quickSceneId = sceneMap.getQuickSceneId();
            log.info("【便捷语查询】找到设备映射，quickSceneId={}", quickSceneId);
        } else {
            // 2. 没有映射，查默认场景（这里也增加regionId过滤，避免取错默认场景）
            ApplicationScene defaultScene = applicationSceneMapper.selectOne(
                    new LambdaQueryWrapper<ApplicationScene>()
                            .eq(ApplicationScene::getIsDefault, 1)
                            .eq(ApplicationScene::getRegionId, regionId)
            );
            if (defaultScene != null) {
                quickSceneId = defaultScene.getId();
                log.info("【便捷语查询】未找到设备映射，使用默认场景，quickSceneId={}", quickSceneId);
            }
        }
        if (quickSceneId == null) {
            log.warn("【便捷语查询】未配置默认场景，deviceTag={}, regionId={}", deviceTag, regionId);
            return null;
        }

        // 3. 查场景名称
        ApplicationScene scene = applicationSceneMapper.selectById(quickSceneId);
        String sceneName = (scene != null) ? scene.getSceneName() : "";

        // 4. 查便捷语主体，增加regionId过滤（假设QuickPhrase表有regionId字段）
        QuickPhrase quickPhrase = quickPhraseMapper.selectOne(
                new LambdaQueryWrapper<QuickPhrase>()
                        .eq(QuickPhrase::getSceneId, quickSceneId)
                        .eq(QuickPhrase::getStatus, 1)
                        .eq(QuickPhrase::getRegionId, regionId)
        );

        // 5. 如果没有便捷语主体，也查默认场景下的便捷语，增加regionId过滤
        if (quickPhrase == null) {
            log.info("【便捷语查询】未找到便捷语主体，查默认场景便捷语");
            ApplicationScene defaultScene = applicationSceneMapper.selectOne(
                    new LambdaQueryWrapper<ApplicationScene>()
                            .eq(ApplicationScene::getIsDefault, 1)
                            .eq(ApplicationScene::getRegionId, regionId)
            );
            if (defaultScene != null) {
                quickPhrase = quickPhraseMapper.selectOne(
                        new LambdaQueryWrapper<QuickPhrase>()
                                .eq(QuickPhrase::getSceneId, defaultScene.getId())
                                .eq(QuickPhrase::getStatus, 1)
                                .eq(QuickPhrase::getRegionId, regionId)
                );
                sceneName = defaultScene.getSceneName(); // 名称切换为默认场景名
            }
        }

        // 6. 如果还没有便捷语主体，返回默认空内容
        if (quickPhrase == null) {
            log.warn("【便捷语查询】没有便捷语主体，返回空内容, deviceTag={}, regionId={}", deviceTag, regionId);
            return QuickPhraseGroupDto.builder()
                    .sceneId(quickSceneId.intValue())
                    .sceneName(sceneName)
                    .title("默认便捷语")
                    .content(Collections.emptyList())
                    .build();
        }

        // 7. 查便捷语内容行，增加regionId过滤（假设QuickPhraseLine表有regionId字段）
        List<QuickPhraseLine> lines = quickPhraseLineMapper.selectList(
                new LambdaQueryWrapper<QuickPhraseLine>()
                        .eq(QuickPhraseLine::getPhraseId, quickPhrase.getId())
                        .eq(QuickPhraseLine::getStatus, 1)
                        .eq(QuickPhraseLine::getRegionId, regionId)
                        .orderByAsc(QuickPhraseLine::getSeq)
        );
        List<String> content = lines.stream()
                .map(QuickPhraseLine::getContent)
                .collect(Collectors.toList());

        log.info("【便捷语查询】查询结束，deviceTag={}, regionId={}, sceneId={}, title={}, contentCount={}",
                deviceTag, regionId, quickSceneId, quickPhrase.getTitle(), content.size());

        // 8. 返回组装数据
        return QuickPhraseGroupDto.builder()
                .sceneId(quickSceneId.intValue())
                .sceneName(sceneName)
                .title(quickPhrase.getTitle())
                .content(content)
                .build();
    }


}
