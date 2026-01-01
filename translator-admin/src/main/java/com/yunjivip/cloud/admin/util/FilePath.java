package com.yunjivip.cloud.admin.util;

import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.net.URL;

/**
 * @author John
 * @since 2021/9/27 16:13
 */
@Log4j2
@Data
@Component
public class FilePath implements Serializable {

    private String path;

    @Value("${unzip.filePath}")
    private String filePath;

    public FilePath() {
        try {
            URL url = ResourceUtils.getURL("/");
            this.path = url.getPath();
            this.filePath = url.toString() + "static/";
        } catch (FileNotFoundException e) {
            this.path = "";
            this.filePath = "file:/static/";
            log.info(e.getMessage(), e);
        }
    }

    /**
     *
     * @param fileName 文件名
     * @return File
     */
    public File getFile(String fileName) {
        File file = new File(path + filePath + fileName);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
        }
        return file;
    }

}
