package com.yunjivip.cloud.admin.util;

import cn.hutool.core.collection.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author John
 * @since 2021/10/9 15:03
 */
@Slf4j
public class DateUtil {

    public static void main(String[] args) throws ParseException {
//        String path = "D:\\resource\\file\\shareData\\1632887450482.opus";
//        deleteFile(path);
        String path = "D:\\resource\\file\\shareData\\";
        List<String> fileName = getFileName(path);
        if (CollectionUtil.isNotEmpty(fileName)  || fileName.size() >0 ){
            for (String s : fileName) {
                //1.获取文件时间戳
                Long createTime = createTimeFile(path + s);
                // 2、获取当前得时间戳
                long nowTime = System.currentTimeMillis();
                if(createTime < nowTime){
                    delete(path+s);
                }
            }
        }
    }

    /**
     * 返回文件创建时间
     * @param filePath
     * @return
     */
    public static Long createTimeFile(String filePath) {
        String createTime = getCreateTime(filePath);
        String s = createTime + ":00";
        log.info("获得文件时间：{}", s);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss");
        LocalDateTime ldt = LocalDateTime.parse(s, df).plusDays(3);
        return ldt.toInstant(ZoneOffset.of("+8")).toEpochMilli();
    }

    /**
     * 删除文件
     *
     * @param filePath
     * @return
     */
    public static boolean delete(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * 获取文件的创建时间
     *
     * @param filePath 文件路径
     * @return
     */
    public static String getCreateTime(String filePath) {
        try {
            String strTime = null;
            Process p = Runtime.getRuntime().exec("cmd /C dir " + filePath + "/tc");
            InputStream is = p.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.endsWith(".aup3") || line.endsWith(".opus") || line.endsWith(".pcm")) {
                    strTime = line.substring(0, 17);
                    break;
                }
            }
            return strTime;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取文件夹下所有文件
     * @param filePath
     */
    public static List<String> getFileName(String filePath) {
        if (StringUtils.isNotBlank(filePath)) {
            File file = new File(filePath);
            //判断文件或目录是否存在
            if (!file.exists()) {
                log.info("【" + filePath + " not exists】");
                return null;
            }
            //获取该文件夹下所有的文件
            File[] fileArray = file.listFiles();
            File fileName = null;
            List<String> arrayList = new ArrayList<>();
            for (int i = 0; i < Objects.requireNonNull(fileArray).length; i++) {
                fileName = fileArray[i];
                //判断此文件是否存在
                if (fileName.isDirectory()) {
                    log.info("【目录：" + fileName.getName() + "】");
                    return null;
                } else {
                    log.info(fileName.getName());
                    arrayList.add(fileName.getName());
                }
            }
            return arrayList;
        }
        return null;
    }
}
