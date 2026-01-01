package com.yunjivip.cloud.admin.dubbo.record;

import com.yunjivip.cloud.admin.mapper.TransAsyncMapper;
import com.yunjivip.cloud.admin.mapper.record.AsrRecordRepository;
import com.yunjivip.cloud.admin.model.record.AsrRecord;
import com.yunjivip.cloud.admin.model.record.TtRecord;
import com.yunjivip.cloud.admin.model.record.TtsRecord;
import com.yunjivip.cloud.admin.service.TransAsyncService;
import com.yunjivip.cloud.dubbo.dto.DialogueShareDTO;
import com.yunjivip.cloud.dubbo.po.record.AsrRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.AsrRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Asr识别记录DB远程操作接口实现
 *
 * @author: X-TAN
 * @date: 2021-05-26 12:53
 */
@Slf4j
@Service
@DubboService
public class AsrRecordDubboServiceImpl implements AsrRecordDubboService {

    @Autowired
    private AsrRecordRepository asrRecordRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private TransAsyncService transAsyncService;

    @Autowired
    private TransAsyncMapper transAsyncMapper;

    @Override
    public Boolean insert(AsrRecordDubboPO record) {
        try {
            AsrRecord asrRecord = new AsrRecord();
            BeanUtils.copyProperties(record, asrRecord);
            asrRecord.setCreateTime(LocalDateTime.now());
            //asrRecordRepository.insert(asrRecord);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("asr保存记录异常：", e);
        }
        return Boolean.FALSE;
    }

    @Override
    public TransAsyncVO shareAsrRecord(List<String> strList) {
        TransAsyncVO transAsyncVO = new TransAsyncVO();
        Query query = Query.query(Criteria.where("seq").in(strList));
        List<AsrRecord> recordList = mongoTemplate.find(query, AsrRecord.class, "asr_record");
        Long totalTime = 0L;
        String to = "";
        String title = "";
        String date = "";
        for (int i = 0; i < recordList.size(); i++) {
            totalTime += recordList.get(i).getTime();
            String from = String.valueOf(recordList.get(i).getFrom());
            to = transAsyncMapper.languages(from);
            title = recordList.get(i).getTag();
            LocalDateTime createTime = recordList.get(i).getCreateTime();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            date = df.format(createTime);
        }
        List<Map<String, Object>> mapList = recordList.stream().map(item -> {
            Map<String, Object> hashMap = new HashMap<>();
            hashMap.put("result", item.getResult());
            hashMap.put("time", item.getTime());
            hashMap.put("action", item.getAction());
            hashMap.put("tag", item.getTag());
            hashMap.put("createTime", item.getCreateTime());
            hashMap.put("channelCode", item.getChannelCode());
            return hashMap;
        }).collect(Collectors.toList());
        List<String> asList = Arrays.asList("http://yunji-speech.oss-cn-shenzhen.aliyuncs.com/images/test.pcm", "http://yunji-speech.oss-cn-shenzhen.aliyuncs.com/images/test.pcm");
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("headerUrl", "https://yunji-ubuntu-hk.oss-cn-hongkong.aliyuncs.com/apk/test01/4dc68b32e6e8926fa32953e78e8dc3f6.jpg");
        hashMap.put("audioList", asList);
        transAsyncVO.setHeaderList(hashMap);
        transAsyncVO.setMapList(mapList);
        transAsyncVO.setTotalTime(totalTime);
        transAsyncVO.setLanguage(to);
        transAsyncVO.setTitle(title);
        transAsyncVO.setCreateTime(date);
        return transAsyncVO;
    }

    @Override
    public List<Map<String, Object>> shareDialogue(List<DialogueShareDTO> strList) {
        List<String> list = new LinkedList<>();
        for (DialogueShareDTO dialogueShareDTO : strList) {
            list.add(dialogueShareDTO.getSeq());
        }
        Map<String, Integer> map = strList.stream().collect(Collectors.toMap(DialogueShareDTO::getSeq, DialogueShareDTO::getPositionType));
        Query query = Query.query(Criteria.where("seq").in(list).and("action").is("ATS"));
        query.with(Sort.by(Sort.Order.asc("create_time")));
        List<TtRecord> recordList = mongoTemplate.find(query, TtRecord.class, "tt_record");
        return recordList.stream().map(item -> {
            Query seq = Query.query(Criteria.where("seq").is(item.getSeq()));
            TtsRecord ttsRecord = mongoTemplate.findOne(seq, TtsRecord.class, "tts_record");
            Map<String, Object> hashMap = new HashMap<>();
            Integer type = map.get(item.getSeq());
            if (type == 1) {
                hashMap.put("fromImg", transAsyncService.language(item.getFrom().toString()));
            } else {
                hashMap.put("toImg", transAsyncService.language(item.getTo().toString()));
            }
            hashMap.put("content", item.getContent());
            hashMap.put("result", item.getResult());
            hashMap.put("time", item.getTime());
            hashMap.put("action", item.getAction());
            hashMap.put("tag", item.getTag());
            hashMap.put("createTime", item.getCreateTime());
            hashMap.put("seq", item.getSeq());
            hashMap.put("url", ttsRecord.getUrl());
            hashMap.put("positionType", type);
            return hashMap;
        }).collect(Collectors.toList());
    }
}
