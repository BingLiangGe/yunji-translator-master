package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.business.PersonalVoiceService;
import com.yunjivip.cloud.api.dto.personalVoice.QueryVoiceVO;
import com.yunjivip.cloud.api.dto.personalVoice.StatusDTO;
import com.yunjivip.cloud.api.dto.personalVoice.VoiceDTO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.validator.Groups;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * 个人声音 Controller
 * <p>
 * Created by mike on 2025/05/22
 */
@RestController
@RequestMapping("/personalVoice")
public class PersonalVoiceController {

    @Autowired
    private PersonalVoiceService personalVoiceService;

    /**
     * 创建语音
     */
    @PostMapping("/create")
    public Response<QueryVoiceVO> createVoice(@ApiAuth ApiAuthEntity auth,
                                              @RequestBody @Validated(Groups.Create.class) VoiceDTO dto) {
        dto.setDeviceTag(auth.getTag());
        return Response.ok(personalVoiceService.createVoice(dto));
    }

    /**
     * 修改语音
     */
    @PostMapping("/update")
    public Response<QueryVoiceVO> updateVoice(@ApiAuth ApiAuthEntity auth,
                                              @RequestBody  @Validated(Groups.Update.class) VoiceDTO dto) {
        dto.setDeviceTag(auth.getTag());
        return Response.ok(personalVoiceService.updateVoice(dto));
    }

    /**
     * 删除语音
     */
    @DeleteMapping("/{voiceId}")
    public Response<Void> deleteVoice(@ApiAuth ApiAuthEntity auth, @PathVariable String voiceId) {
        personalVoiceService.deleteVoice(auth.getTag(), voiceId);
        return Response.ok();
    }

    /**
     * 启用语音
     */
    @GetMapping("/enable/{voiceId}")
    public Response<Void> enableVoice(@ApiAuth ApiAuthEntity auth, @PathVariable String voiceId, @RequestParam Boolean enable) {
        personalVoiceService.enableVoice(auth.getTag(), voiceId, enable);
        return Response.ok();
    }

    /**
     * 查询语音信息
     */
    @GetMapping("/{voiceId}")
    public Response<QueryVoiceVO> getVoice(@ApiAuth ApiAuthEntity auth, @PathVariable String voiceId) {
        return Response.ok(personalVoiceService.getVoice(auth.getTag(), voiceId));
    }

    /**
     * 查询语音列表
     */
    @GetMapping("/list")
    public Response<List<QueryVoiceVO>> listVoice(@ApiAuth ApiAuthEntity auth) {
        return Response.ok(personalVoiceService.listVoice(auth.getTag()));
    }

    /**
     * 克隆语音（异步）
     */
    @GetMapping("/clone/{voiceId}")
    public Response<StatusDTO> cloneVoice(@ApiAuth ApiAuthEntity auth, @PathVariable String voiceId) {
        return Response.ok(personalVoiceService.cloneVoice(auth.getTag(), voiceId));
    }

    /**
     * 查询克隆状态
     */
    @PostMapping("/status")
    public Response<Collection<StatusDTO>> cloneStatus(@ApiAuth ApiAuthEntity auth, @RequestBody VoiceDTO query) {
        return Response.ok(personalVoiceService.cloneStatus(auth.getTag(), query.getVoiceIds()));
    }
}
