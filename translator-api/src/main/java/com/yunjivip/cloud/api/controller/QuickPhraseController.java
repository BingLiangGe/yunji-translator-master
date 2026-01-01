package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.vo.PhraseGroupVo;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.ApplicationSceneDTO;
import com.yunjivip.cloud.dubbo.dto.QuickPhraseGroupDto;
import com.yunjivip.cloud.dubbo.service.quickphras.QuickPhraseDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;


/**
 * Controller: 快捷语接口
 * <p>
 * 提供根据应用场景ID查询快捷语分组并返回给前端的REST接口
 */
@RestController
@RequestMapping(path = "/quickphrases")
public class QuickPhraseController {

    @DubboReference
    private QuickPhraseDubboService quickPhraseDubboService;



    @GetMapping("/getQuickPhrase")
    public Response<QuickPhraseGroupDto> getQuickPhrase(@ApiAuth ApiAuthEntity auth) {
        String tag = auth.getTag();
        Integer regionId = auth.getRegionId();
        QuickPhraseGroupDto dto = quickPhraseDubboService.getQuickPhraseGroupByDeviceTag(tag,regionId);
        return Response.ok(dto);
    }


    /**
     * 获取已启用的应用场景列表
     */
    @GetMapping("/getListScenes")
    public Response<List<ApplicationSceneDTO>> getListScenes() {
        List<ApplicationSceneDTO> list = quickPhraseDubboService.getListScenes();
        return Response.ok(list);
    }
}
