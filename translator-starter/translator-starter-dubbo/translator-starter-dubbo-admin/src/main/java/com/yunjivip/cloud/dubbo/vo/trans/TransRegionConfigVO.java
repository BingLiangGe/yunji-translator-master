package com.yunjivip.cloud.dubbo.vo.trans;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class TransRegionConfigVO implements Serializable {

    private Integer regionId;

    private Integer deviceTypeId;

    private TranslationModeEnum transType;

    private TranslatorNameEnum channelCode;

    private Integer fromId;

    private Integer toId;

    private boolean enable;

}
