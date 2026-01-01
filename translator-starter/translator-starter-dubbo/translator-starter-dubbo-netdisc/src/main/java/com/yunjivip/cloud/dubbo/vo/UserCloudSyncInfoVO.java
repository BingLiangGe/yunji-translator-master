package com.yunjivip.cloud.dubbo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 用户网盘同步详情
 * @Author: PX
 * @Date: 2021/9/26 20:10
 */
@Data
@Builder
public class UserCloudSyncInfoVO implements Serializable {
    /**
     * 三方用户唯一标识
     */
    private String userId;

    /**
     * model为1：语音速记已同步保存的数量
     */
//    private Long voiceShorthandCount;

    /**
     * model为2：语音速记已同步保存的数量
     */
//    private Long transAsyncTaskCount;

    /**
     * model为3：拍照翻译已同步保存的数量
     */
//    private Long photoTransCount;

    /**
     * model为4：对话翻译已同步保存的数量
     */
    private Long dialogueTranslateCount;

    /**
     * model为5：文本翻译已同步保存的数量
     */
    private Long textTranslationCount;

    /**
     * model为6：同声传译已同步保存的数量
     */
//    private Long simultaneousInterpretCount;

    /**
     * 操作类型：1功能，2导出同步，导出同步已同步保存的数量
     */
    private Long exportSyncCount;
}
