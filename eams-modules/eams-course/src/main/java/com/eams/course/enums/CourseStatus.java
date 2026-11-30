package com.eams.course.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 课程状态（上下架）枚举类
 */
@Getter
@AllArgsConstructor
public enum CourseStatus {
    //尚未上架的课程
    DRAFT(0,"草稿"),
    //已上架的课程
    PUBLISHED(1,"上架"),
    //已下架的课程
    OFF_SHELF(2,"下架");
    //数据库中保存的状态编号
    private final int code;
    //状态名称
    private final String description;
}
