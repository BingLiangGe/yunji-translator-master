package com.yunjivip.cloud.dubbo.service.record;


import com.yunjivip.cloud.dubbo.dto.DialogueShareDTO;
import com.yunjivip.cloud.dubbo.po.record.AsrRecordDubboPO;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;

import java.util.List;
import java.util.Map;

/**
 * asr识别记录DB远程操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:41
 */
public interface AsrRecordDubboService {

    Boolean insert(AsrRecordDubboPO record);

    TransAsyncVO shareAsrRecord(List<String> strList);

    List<Map<String, Object>> shareDialogue(List<DialogueShareDTO> strList);
}
