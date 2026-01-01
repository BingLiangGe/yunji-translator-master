package com.yunjivip.cloud.admin.service.quickphras;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yunjivip.cloud.admin.mapper.devicescene.ApplicationSceneMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.QuickPhraseLineMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.QuickPhraseMapper;
import com.yunjivip.cloud.admin.model.devicescene.ApplicationScene;
import com.yunjivip.cloud.admin.model.devicescene.QuickPhrase;
import com.yunjivip.cloud.admin.model.devicescene.QuickPhraseLine;
import com.yunjivip.cloud.dubbo.dto.QuickPhraseGroupDto;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 快捷语业务 Service
 */
@Service
@Slf4j
public class QuickPhraseService {


    @Resource
    private QuickPhraseMapper phraseMapper;
    @Resource
    private QuickPhraseLineMapper lineMapper;
    @Resource
    private ApplicationSceneMapper sceneMapper;

    public QuickPhraseGroupDto getSingleQuickPhrase(Integer sceneId) {
        log.info("[QuickPhraseService] 开始查询快捷语分组, sceneId={}", sceneId);

        // 0. 查询场景
        ApplicationScene scene = sceneMapper.selectById(sceneId);
        String sceneName = scene != null ? scene.getSceneName() : null;
        log.info("[QuickPhraseService] 场景加载完成: sceneId={}, sceneName={}", sceneId, sceneName);

        // 1. 查询主体, 限制只获取一条数据
        QuickPhrase phrase = phraseMapper.selectOne(
                new LambdaQueryWrapper<QuickPhrase>()
                        .eq(QuickPhrase::getSceneId, sceneId)
                        .eq(QuickPhrase::getStatus, 1)
                        .orderByAsc(QuickPhrase::getSortOrder)
                        .last("LIMIT 1") // 限制只查询一条
        );
        log.info("[QuickPhraseService] 查询到快捷语主体: {}", phrase);
        if (phrase == null) {
            log.warn("[QuickPhraseService] 快捷语主体为空, sceneId={}", sceneId);
            return null;  // 如果没有数据返回 null
        }

        // 2. 查询行内容
        List<QuickPhraseLine> lines = lineMapper.selectList(
                new LambdaQueryWrapper<QuickPhraseLine>()
                        .eq(QuickPhraseLine::getPhraseId, phrase.getId())
                        .eq(QuickPhraseLine::getStatus, 1)
                        .orderByAsc(QuickPhraseLine::getSeq)
        );
        log.info("[QuickPhraseService] 查询到 {} 条行内容", lines.size());

        // 3. 聚合 DTO，生成一个分组
        QuickPhraseGroupDto group = new QuickPhraseGroupDto();
        group.setSceneId(sceneId);
        group.setSceneName(sceneName);
        group.setTitle(phrase.getTitle());
        group.setContent(new ArrayList<>());

        for (QuickPhraseLine line : lines) {
            group.getContent().add(line.getContent());
            log.debug("[QuickPhraseService] 添加行到分组: phraseId={}, seq={}, content={}",
                    line.getPhraseId(), line.getSeq(), line.getContent());
        }

        log.info("[QuickPhraseService] 查询结束, 返回单一分组");
        return group;
    }


    /**
     * 获取所有已启用的应用场景，并按 sort_order 升序返回
     */
    public List<ApplicationScene> listEnabledScenes() {
        return sceneMapper.selectList(
                new QueryWrapper<ApplicationScene>()
                        .eq("status", 1)
                        .orderByAsc("sort_order")
        );
    }
}
