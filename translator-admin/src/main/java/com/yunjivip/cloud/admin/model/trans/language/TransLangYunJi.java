package com.yunjivip.cloud.admin.model.trans.language;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/5
 */
@Data
@TableName(value = "trans_lang_yunji")
public class TransLangYunJi extends Model<TransLangYunJi> {

    @TableId(value = "lang_id",type = IdType.INPUT)
    private Integer langId;

    @TableField(value = "lang_name_zh")
    private String langNameZh;

    @TableField(value = "lang_name_en")
    private String langNameEn;

    @TableField(value = "ocr")
    private String ocr;

    @TableField(value = "enabled")
    private boolean enabled;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
