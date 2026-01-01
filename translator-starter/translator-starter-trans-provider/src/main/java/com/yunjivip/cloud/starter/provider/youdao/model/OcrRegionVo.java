package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Data;

import java.util.List;

@Data
public class OcrRegionVo {

	String lang;
	List<OcrLineVo> lines;
}
