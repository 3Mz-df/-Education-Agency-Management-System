package com.eams.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 套餐课程关联实体
 */
@Data
@TableName("edu_package_course")
public class EduPackageCourse {
    //关联记录自身id
    @TableId(type = IdType.AUTO)
    private Long id;

    //关联的套餐id
    private Long packageId;

    //关联的课程id
    private Long courseId;

    //创建时间
    private LocalDateTime createTime;
}
