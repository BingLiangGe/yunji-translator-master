package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.dto.TextTranslationAddDTO;
import com.yunjivip.cloud.api.dto.TextTranslationPageDTO;
import com.yunjivip.cloud.api.vo.TextTranslationPageVO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.TextTranslationPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.TextTranslationPO;
import com.yunjivip.cloud.dubbo.service.admin.TextTranslationDubboService;
import com.yunjivip.cloud.starter.oss.OSSClient;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * 文本翻译
 *
 * @author: X-TAN
 * @date: 2021-06-30 15:31
 */
@RestController
@RequestMapping("text-translation")
public class TextTranslationController {

    @DubboReference
    private TextTranslationDubboService textTranslationDubboService;

    @Autowired
    private OSSClient ossClient;

    /**
     * 添加语音速记记录
     *
     * @param mono 需要记录的实体
     * @param auth 认证实体
     * @return
     */
    @PostMapping("add")
    public Mono<Response<Void>> add(@RequestBody @Validated Mono<TextTranslationAddDTO> mono, @ApiAuth ApiAuthEntity auth) {
        return mono.map(it -> {
            if (!ossClient.exist(it.getTxtOssKey())) return Response.fail(ResponseStatus.NOT_FOUND, "文本文件未上传成功");
            TextTranslationPO po = new TextTranslationPO();
            BeanUtils.copyProperties(it, po);
            po.setAppBizId(auth.getAppBizId());
            po.setTag(auth.getTag());
            textTranslationDubboService.insert(po);
            return Response.ok();
        });
    }

    /**
     * 重命名
     *
     * @param id   记录id
     * @param name 新的记录名称
     * @return
     */
    @GetMapping("rename/{id}/{name}")
    public Mono<Response<Void>> rename(@PathVariable("id") Long id, @PathVariable("name") String name) {
        return Mono.just(id).map(it -> {
            if (StringUtils.isBlank(name)) return Response.fail(ResponseStatus.BAD_REQUEST, "name不能为空");
            if (it == null || it < 1) return Response.fail(ResponseStatus.BAD_REQUEST, "错误的id");
            return textTranslationDubboService.rename(it, name) ? Response.ok() : Response.fail(ResponseStatus.NOT_FOUND);
        });
    }

    /**
     * 删除
     *
     * @param id 记录id
     * @return
     */
    @GetMapping("delete/{id}")
    public Mono<Response<Void>> delete(@PathVariable("id") Long id) {
        return Mono.just(id).map(it -> {
            if (it == null || it < 1) return Response.fail(ResponseStatus.BAD_REQUEST, "错误的id");
            return textTranslationDubboService.deleteById(it) ? Response.ok() : Response.fail(ResponseStatus.NOT_FOUND);
        });
    }

    /**
     * 分页查询
     *
     * @param mono 请求对象
     * @param auth 认证实体
     * @return
     */
    @PostMapping("page")
    public Mono<Response<PageVo<TextTranslationPageVO>>> page(@RequestBody @Validated Mono<TextTranslationPageDTO> mono, @ApiAuth ApiAuthEntity auth) {
        return mono.map(it -> {
            TextTranslationPageDubboDTO dto = new TextTranslationPageDubboDTO();
            BeanUtils.copyProperties(it, dto);
            dto.setAppBizId(auth.getAppBizId());
            dto.setTag(auth.getTag());
            return Response.ok(textTranslationDubboService.page(dto).convert(po -> {
                TextTranslationPageVO vo = new TextTranslationPageVO();
                BeanUtils.copyProperties(po, vo);
                return vo;
            }));
        });
    }
}
