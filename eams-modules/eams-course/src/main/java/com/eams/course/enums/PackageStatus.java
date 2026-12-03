package com.eams.course.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 套餐状态枚举
 */
@Getter
@AllArgsConstructor
public enum PackageStatus {
    //尚未上架
    DRAFT(0, "草稿"),
    //已上架
    PUBLISHED(1, "已上架"),
    //已下架
    OFF_SHELF(2, "已下架");
    //数据库存储的状态编号
    private final int code;
    //状态名称
    private final String description;
}
