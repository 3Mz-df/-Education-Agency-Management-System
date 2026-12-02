package com.eams.course.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 套餐分页查询参数
 */
@Data
public class PackageQueryDTO {
    //页码 不传默认第一页
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于1")
    private Long pageNum = 1L;

    //每页条数 不传默认十条
    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数不能小于1")
    @Max(value = 100, message = "每页条数不能大于100")
    private Long pageSize = 10L;

    //套餐名称关键词
    @Size(max = 100, message = "套餐名称关键词不能超过100个字符")
    private String keyword;

    //套餐状态 0草稿 1上架 2下架
    @Min(value = 0, message = "套餐状态只能为0、1、2")
    @Max(value = 2, message = "套餐状态只能为0、1、2")
    private Integer status;
}
