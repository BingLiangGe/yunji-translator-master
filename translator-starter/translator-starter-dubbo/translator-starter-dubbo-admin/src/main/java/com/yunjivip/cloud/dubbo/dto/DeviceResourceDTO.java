package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DeviceResourceDTO implements Serializable {
    private String deviceTag;
    private List<QuickPhraseDTO> quickPhrases;
    private List<DeviceSceneVideoDTO> videos;
    private List<DeviceSceneBannerDTO> banners;
}
