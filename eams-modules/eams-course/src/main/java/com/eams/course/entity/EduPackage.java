package com.eams.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程套餐实体类
 */
@Data
@TableName("edu_package")
public class EduPackage {
    //套餐ID
    @TableId(type = IdType.AUTO)
    private Long id;
    //套餐名称
    private String packageName;
    //套餐简介
    private String description;
    //套餐价格
    private BigDecimal price;
    //套餐状态
    private Integer status;
    //创建时间
    private LocalDateTime createTime;
    //更新时间
    private LocalDateTime updateTime;
}
