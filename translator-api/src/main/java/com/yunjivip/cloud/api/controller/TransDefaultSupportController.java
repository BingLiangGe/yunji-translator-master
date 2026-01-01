package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.dto.TransSupportQueryDTO;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.service.trans.TransDefaultSupportDubboService;
import com.yunjivip.cloud.dubbo.vo.TransDefaultSupportVO;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@RequestMapping("/trans")
@RestController
public class TransDefaultSupportController {

    @DubboReference
    private TransDefaultSupportDubboService transDefaultSupportDubboService;


    @PostMapping("/support")
    public Response<List<TransDefaultSupportVO>> getTransDefaultSupport(@RequestBody TransSupportQueryDTO dto){
        List<TransDefaultSupportVO> transDefaultSupportVOS = transDefaultSupportDubboService.selectTransSupport(dto.getChannel(), dto.getModel(), dto.getFromLangId());
        return Response.ok(transDefaultSupportVOS);
    }


    @PostMapping("/froms")
    public Response<List<String>> getTransDefaultSupportFrom(@RequestBody TransSupportQueryDTO dto){
        List<String> result = transDefaultSupportDubboService.selectTransFroms(dto.getChannel(), dto.getModel());
        return Response.ok(result);
    }



}
