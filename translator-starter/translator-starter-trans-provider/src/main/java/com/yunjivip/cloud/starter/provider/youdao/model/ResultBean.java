package com.yunjivip.cloud.starter.provider.youdao.model;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 有道ocr返回数据内部内容实体
 */
@Data
public class ResultBean {
    /**
     * orientation : UP
     * regions : [{"boundingBox":"1,0,391,0,391,69,1,69","dir":"h","lang":"zh","lines":[{"boundingBox":"1,0,24,0,24,22,1,22","text_height":26,"words":[{"boundingBox":"1,0,24,0,24,22,1,22","word":"/**"}],"text":"/**","lang":"zh"},{"boundingBox":"8,21,391,21,391,45,8,45","text_height":23,"words":[{"boundingBox":"8,22,19,22,19,45,8,45","word":"*"},{"boundingBox":"25,22,36,22,36,45,25,45","word":"项"},{"boundingBox":"42,22,48,22,48,45,42,45","word":"目"},{"boundingBox":"53,22,59,22,59,45,53,45","word":"加"},{"boundingBox":"65,22,76,22,76,45,65,45","word":"载"},{"boundingBox":"82,22,88,22,88,45,82,45","word":"时"},{"boundingBox":"93,22,99,22,99,45,93,45","word":","},{"boundingBox":"105,22,116,22,116,45,105,45","word":"刷"},{"boundingBox":"122,22,128,22,128,45,122,45","word":"新"},{"boundingBox":"134,22,145,22,145,45,134,45","word":"有"},{"boundingBox":"151,22,157,22,157,45,151,45","word":"效"},{"boundingBox":"162,22,174,22,174,45,162,45","word":"期"},{"boundingBox":"179,22,185,22,185,45,179,45","word":"倒"},{"boundingBox":"191,22,197,22,197,45,191,45","word":"计"},{"boundingBox":"202,22,208,22,208,45,202,45","word":"时"},{"boundingBox":"214,22,225,22,225,45,214,45","word":","},{"boundingBox":"231,22,237,22,237,45,231,45","word":"避"},{"boundingBox":"242,22,254,22,254,45,242,45","word":"免"},{"boundingBox":"260,22,265,22,265,45,260,45","word":"功"},{"boundingBox":"271,22,283,22,283,45,271,45","word":"能"},{"boundingBox":"288,22,294,22,294,45,288,45","word":"失"},{"boundingBox":"300,22,306,22,306,45,300,45","word":"效"},{"boundingBox":"311,22,317,22,317,45,311,45","word":","},{"boundingBox":"323,22,334,22,334,45,323,45","word":"的"},{"boundingBox":"340,21,346,21,346,44,340,44","word":"补"},{"boundingBox":"351,21,363,21,363,44,351,44","word":"救"},{"boundingBox":"369,21,374,21,374,44,369,44","word":"措"},{"boundingBox":"380,21,391,21,391,44,380,44","word":"施"}],"text":"*项目加载时,刷新有效期倒计时,避免功能失效,的补救措施","lang":"zh"},{"boundingBox":"8,52,15,52,15,69,8,69","text_height":17,"words":[{"boundingBox":"8,52,15,52,15,69,8,69","word":"*"}],"text":"*","lang":"zh"}]}]
     * exif : UP
     * scene : other
     * Result : {"orientation":"UP","regions":[{"boundingBox":"1,0,391,0,391,69,1,69","dir":"h","lang":"zh","lines":[{"boundingBox":"1,0,24,0,24,22,1,22","text_height":26,"words":[{"boundingBox":"1,0,24,0,24,22,1,22","word":"/**"}],"text":"/**","lang":"zh"},{"boundingBox":"8,21,391,21,391,45,8,45","text_height":23,"words":[{"boundingBox":"8,22,19,22,19,45,8,45","word":"*"},{"boundingBox":"25,22,36,22,36,45,25,45","word":"项"},{"boundingBox":"42,22,48,22,48,45,42,45","word":"目"},{"boundingBox":"53,22,59,22,59,45,53,45","word":"加"},{"boundingBox":"65,22,76,22,76,45,65,45","word":"载"},{"boundingBox":"82,22,88,22,88,45,82,45","word":"时"},{"boundingBox":"93,22,99,22,99,45,93,45","word":","},{"boundingBox":"105,22,116,22,116,45,105,45","word":"刷"},{"boundingBox":"122,22,128,22,128,45,122,45","word":"新"},{"boundingBox":"134,22,145,22,145,45,134,45","word":"有"},{"boundingBox":"151,22,157,22,157,45,151,45","word":"效"},{"boundingBox":"162,22,174,22,174,45,162,45","word":"期"},{"boundingBox":"179,22,185,22,185,45,179,45","word":"倒"},{"boundingBox":"191,22,197,22,197,45,191,45","word":"计"},{"boundingBox":"202,22,208,22,208,45,202,45","word":"时"},{"boundingBox":"214,22,225,22,225,45,214,45","word":","},{"boundingBox":"231,22,237,22,237,45,231,45","word":"避"},{"boundingBox":"242,22,254,22,254,45,242,45","word":"免"},{"boundingBox":"260,22,265,22,265,45,260,45","word":"功"},{"boundingBox":"271,22,283,22,283,45,271,45","word":"能"},{"boundingBox":"288,22,294,22,294,45,288,45","word":"失"},{"boundingBox":"300,22,306,22,306,45,300,45","word":"效"},{"boundingBox":"311,22,317,22,317,45,311,45","word":","},{"boundingBox":"323,22,334,22,334,45,323,45","word":"的"},{"boundingBox":"340,21,346,21,346,44,340,44","word":"补"},{"boundingBox":"351,21,363,21,363,44,351,44","word":"救"},{"boundingBox":"369,21,374,21,374,44,369,44","word":"措"},{"boundingBox":"380,21,391,21,391,44,380,44","word":"施"}],"text":"*项目加载时,刷新有效期倒计时,避免功能失效,的补救措施","lang":"zh"},{"boundingBox":"8,52,15,52,15,69,8,69","text_height":17,"words":[{"boundingBox":"8,52,15,52,15,69,8,69","word":"*"}],"text":"*","lang":"zh"}]}],"exif":"UP","scene":"other"}
     */

    private String orientation;
    private String exif;
    private String scene;
    private List<RegionsBean> regions;

    @JsonIgnore
    public Long getLength() {
        return Optional.ofNullable(regions).orElseGet(ArrayList::new)
                .stream().mapToLong(regionsBean -> Optional.ofNullable(regionsBean.getLines()).orElseGet(ArrayList::new)
                        .stream()
                        .filter(linesBean -> StrUtil.isNotBlank(linesBean.getText()) && !"/**".equals(linesBean.getText()))
                        .mapToLong(linesBean -> linesBean.getText().length())
                        .reduce(0L, Long::sum)).reduce(0L, Long::sum);
    }
}
