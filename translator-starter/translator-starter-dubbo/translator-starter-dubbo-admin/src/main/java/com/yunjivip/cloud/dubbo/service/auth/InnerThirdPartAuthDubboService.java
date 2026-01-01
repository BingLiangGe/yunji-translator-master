package com.yunjivip.cloud.dubbo.service.auth;

import com.yunjivip.cloud.dubbo.dto.ThirdPartAuthorizationDTO;
import com.yunjivip.cloud.dubbo.dto.ThirdPartRegisterDTO;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author snh
 * @description: TODO 内部第三方授权Dubbo服务
 * @date 2021/10/9
 */
public interface InnerThirdPartAuthDubboService {

    /**
     * 内部第三方授权
     * @param authorizationDTO
     * @return
     */
    TokenVo thirdPartAuthorization(ThirdPartAuthorizationDTO authorizationDTO);

    /**
     * 内部第三方注册
     * @param registerDTO
     * @return
     */
    TokenVo thirdPartRegister(@RequestBody ThirdPartRegisterDTO registerDTO);

}
