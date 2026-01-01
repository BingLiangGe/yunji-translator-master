package com.yunjivip.cloud.auth.dto;

import com.yunjivip.cloud.core.constants.AdminConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AdminLoginDTO 管理员登录dto
 * <p>
 * Created by mike on 2024/11/10
 *
 * @see UsernameLoginDTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminLoginDTO extends UsernameLoginDTO {

    public AdminLoginDTO() {
        setAppId(AdminConstants.MOSSTALK_APPID); // mosstalk appId
    }
}
