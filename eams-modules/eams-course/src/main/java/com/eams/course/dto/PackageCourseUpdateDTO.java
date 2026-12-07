package com.eams.course.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

/**
 * 设置套餐包含的课程
 */
@Data
public class PackageCourseUpdateDTO {
    //设置后套餐包含的全部课程id，空列表表示清空关联
    @NotNull(message = "课程ID不能为空")
    private List<@NotNull(message = "课程ID不能为空") @Positive(message = "课程ID必须大于0") Long> courseIds;
}
