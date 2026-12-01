package com.eams.course.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增课程套餐的请求参数
 */
@Data
public class PackageAddDTO {
    //套餐名称
    @NotBlank(message = "套餐名称不能为空")
    @Size(max = 100, message = "套餐名称不能超过100个字符")
    private String packageName;

    //套餐简介
    @Size(max = 1000, message = "套餐简介不能超过1000个字符")
    private String description;

    //套餐价格
    @NotNull(message = "套餐价格不能为空")
    @DecimalMin(value = "0.00", message = "套餐价格不能小于0.00")
    @Digits(integer = 8, fraction = 2, message = "套餐价格整数部分最多8位，小数部分最多2位")
    private BigDecimal price;
}
