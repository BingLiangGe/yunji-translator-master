package com.yunjivip.cloud.api.controller.user;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.dto.ThirdPartAuthorizationDTO;
import com.yunjivip.cloud.dubbo.dto.ThirdPartRegisterDTO;
import com.yunjivip.cloud.dubbo.service.auth.InnerThirdPartAuthDubboService;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author snh
 * @description: TODO 提供给内部第三方应用鉴权使用
 * @date 2021/10/9
 */
@RequestMapping("/thirdPart")
@RestController
public class ThirdPartController {

    @DubboReference
    private InnerThirdPartAuthDubboService thirdPartAuthDubboService;

    /**
     * 内部第三方授权接口
     *
     * @return
     */
    @PostMapping("/authorization")
    public TokenVo thirdPartAuthorization(@RequestBody ThirdPartAuthorizationDTO authorizationDTO) {
        if (authorizationDTO == null) {
            throw new BusinessException(ResponseStatus.ILLEGAL_REQUEST);
        }
        return thirdPartAuthDubboService.thirdPartAuthorization(authorizationDTO);
    }


    /**
     * 内部第三方注册
     *
     * @param registerDTO
     * @return
     */
    @PostMapping("/register")
    public TokenVo thirdPartRegister(@RequestBody ThirdPartRegisterDTO registerDTO) {
        if (registerDTO == null) {
            throw new BusinessException(ResponseStatus.ILLEGAL_REQUEST);
        }
        return thirdPartAuthDubboService.thirdPartRegister(registerDTO);
    }
}
