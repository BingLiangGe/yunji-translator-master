package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.dto.PhoneticShorthandAddDTO;
import com.yunjivip.cloud.api.dto.PhoneticShorthandPageDTO;
import com.yunjivip.cloud.api.vo.PhoneticShorthandPageVO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.PhoneticShorthandPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.PhoneticShorthandPO;
import com.yunjivip.cloud.dubbo.service.admin.PhoneticShorthandDubboService;
import com.yunjivip.cloud.starter.oss.OSSClient;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-30 15:31
 */
@RestController
@RequestMapping("phonetic-short-hand")
public class PhoneticShorthandController {

    @DubboReference
    private PhoneticShorthandDubboService phoneticShorthandDubboService;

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
    public Mono<Response<Void>> add(@RequestBody @Validated Mono<PhoneticShorthandAddDTO> mono, @ApiAuth ApiAuthEntity auth) {
        return mono.map(it -> {
            if (!ossClient.exist(it.getVoiceOssKey())) return Response.fail(ResponseStatus.NOT_FOUND, "音频文件未上传成功");
            if (!ossClient.exist(it.getTxtOssKey())) return Response.fail(ResponseStatus.NOT_FOUND, "文本文件未上传成功");
            PhoneticShorthandPO po = new PhoneticShorthandPO();
            BeanUtils.copyProperties(it, po);
            po.setAppBizId(auth.getAppBizId());
            po.setTag(auth.getTag());
            phoneticShorthandDubboService.insert(po);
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
            if (it == null || it < 1) return Response.fail(ResponseStatus.BAD_REQUEST, "错误的id");
            if (StringUtils.isBlank(name)) return Response.fail(ResponseStatus.BAD_REQUEST, "name不能为空");
            return phoneticShorthandDubboService.rename(it, name) ? Response.ok() : Response.fail(ResponseStatus.NOT_FOUND);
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
            return phoneticShorthandDubboService.deleteById(it) ? Response.ok() : Response.fail(ResponseStatus.NOT_FOUND);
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
    public Mono<Response<PageVo<PhoneticShorthandPageVO>>> page(@RequestBody @Validated Mono<PhoneticShorthandPageDTO> mono, @ApiAuth ApiAuthEntity auth) {
        return mono.map(it -> {
            PhoneticShorthandPageDubboDTO dto = new PhoneticShorthandPageDubboDTO();
            BeanUtils.copyProperties(it, dto);
            dto.setAppBizId(auth.getAppBizId());
            dto.setTag(auth.getTag());
            return Response.ok(phoneticShorthandDubboService.page(dto).convert(po -> {
                PhoneticShorthandPageVO vo = new PhoneticShorthandPageVO();
                BeanUtils.copyProperties(po, vo);
                return vo;
            }));
        });
    }
}
