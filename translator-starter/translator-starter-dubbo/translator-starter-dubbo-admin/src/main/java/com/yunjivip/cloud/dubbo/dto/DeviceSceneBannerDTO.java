package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DeviceSceneBannerDTO implements Serializable {

    private Long sceneId;
    private String sceneName;
    private List<String> imageUrls;

}
