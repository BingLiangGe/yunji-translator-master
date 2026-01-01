package com.yunjivip.cloud.admin.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.TransAsyncMapper;
import com.yunjivip.cloud.admin.model.TransAsync;
import com.yunjivip.cloud.admin.service.TransAsyncService;
import com.yunjivip.cloud.admin.util.DateUtil;
import com.yunjivip.cloud.admin.util.FilePath;
import com.yunjivip.cloud.admin.util.XmlParseUtil;
import com.yunjivip.cloud.admin.util.ZipUtils;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author John
 * @since 2021/9/26 16:42
 */
@Log4j2
@Service
public class TransAsyncServiceImpl extends ServiceImpl<TransAsyncMapper, TransAsync> implements TransAsyncService {


    @Autowired
    private FilePath filePath;

    @Override
    public TransAsyncVO shareTransAsync(String key) throws Exception {
        TransAsyncVO transAsyncVO = new TransAsyncVO();
        String fileUrl = baseMapper.getFileUrl(key);
        List<String> unzip = new LinkedList<>();
        try {
            unzip = ZipUtils.unzip(fileUrl, filePath.getFilePath());
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        List<TransAsync> asyncList = baseMapper.shareTransAsync(key);
        List<Map<String, Object>> mapList = asyncList.stream().map(this::apply).collect(Collectors.toList());
        Long totalTime = 0L;
        String to = "";
        String userName = "";
        String date = "";
        for (Map<String, Object> map : mapList) {
            String toLang = map.get("to").toString();
            to = baseMapper.languages(toLang);
            String userId1 = String.valueOf(map.get("userId"));
            Long createTime = Long.valueOf(map.get("createTime").toString());
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(createTime);
            if (StringUtils.isNotBlank(userId1) && !("null".equals(userId1))) {
                 userName = baseMapper.getUserName(userId1);
            }
        }
        String suffix = unzip.stream().map(e -> {
            return e.substring(e.lastIndexOf(".", e.length() - 1));
        }).collect(Collectors.toList()).get(0);
        List<String> asList = new LinkedList<>();
        if (".opus".equals(suffix)) {
            for (String s : unzip) {
                asList.add(s);
                totalTime += ZipUtils.getOpusDuration(filePath.getFilePath() + "/" + s) * 1000;
            }
        } else {
            for (String s : unzip) {
                asList.add(s);
                totalTime += ZipUtils.getPcmDuration(filePath.getFilePath() + "/" + s);
            }
        }
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("headerUrl", "https://yunji-ubuntu-hk.oss-cn-hongkong.aliyuncs.com/apk/test01/4dc68b32e6e8926fa32953e78e8dc3f6.jpg");
        hashMap.put("audioList", asList);
        transAsyncVO.setHeaderList(hashMap);
        transAsyncVO.setMapList(mapList);
        transAsyncVO.setTotalTime(totalTime);
        transAsyncVO.setLanguage(to);
        transAsyncVO.setTitle(userName);
        transAsyncVO.setCreateTime(date);
        return transAsyncVO;
    }

    @Override
    public String language(String lang) {
        return baseMapper.language(lang);
    }


    private Map<String, Object> apply(TransAsync e) {
        Map<String, Object> hashMap = new HashMap<>();
        JSONObject jsonObject = XmlParseUtil.urlToJSON(e.getTransFileUrl());
        hashMap.put("fromText", jsonObject.get("fromText"));
        hashMap.put("toText", jsonObject.get("toText"));
        hashMap.put("interval", jsonObject.get("interval"));
        hashMap.put("createTime", jsonObject.get("createTime"));
        hashMap.put("uuid", jsonObject.get("uuid"));
        hashMap.put("to", jsonObject.get("to"));
        hashMap.put("from", jsonObject.get("from"));
        hashMap.put("userId", e.getCreateUser());
        return hashMap;
    }

    /**
     * 分享删除过期文件
     */
    @Scheduled(cron = "59 59 23 * * ? ")
    public void deleteExpireFile() {
        log.info("执行文件删除定时器===================》");
        List<String> fileName = DateUtil.getFileName(filePath.getFilePath());
        if (CollectionUtil.isNotEmpty(fileName) || fileName.size() > 0) {
            for (String s : fileName) {
                //1.获取文件时间戳
                Long createTime = DateUtil.createTimeFile(filePath.getFilePath() + s);
                //2、获取当前得时间戳
                long nowTime = System.currentTimeMillis();
                if (createTime < nowTime) {
                    DateUtil.delete(filePath.getFilePath() + s);
                }
            }
            log.info("执行文件删除定时器==========execute success=========》");
        }
    }

    @Scheduled(cron = "0 0/1 * * * ?")
    public void deleteAudio() {
        try {
            log.info("执行删除语音识别音频文件定时器============》");
            File file = new File("/data/audios");
//        File file = new File("E:/测试");
            if (file.isDirectory()) {
                File[] files = file.listFiles();
                Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File f1, File f2) {
                        long diff = f1.lastModified() - f2.lastModified();
                        if (diff > 0)
                            return 1;
                        else if (diff == 0)
                            return 0;
                        else
                            return -1;
                    }
                });
                if (files.length > 20) {
                    int i = files.length / 2;
                    for (int j = 0; j < i; j++) {
                        File file1 = files[j];
                        file1.delete();
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public static void main(String[] args) {
        new TransAsyncServiceImpl().deleteAudio();
    }
}
