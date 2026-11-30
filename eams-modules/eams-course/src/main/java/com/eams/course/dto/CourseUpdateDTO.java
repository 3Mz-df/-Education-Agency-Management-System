package com.eams.course.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改课程的请求参数
 */
@Data
public class CourseUpdateDTO {
    //要修改的课程ID
    @NotNull(message = "课程ID不能为空")
    @Min(value = 1, message = "课程ID不能小于1")
    private Long id;

    //修改后的课程名称
    @NotBlank(message = "课程名称不能为空")
    @Size(max = 100, message = "课程名称不能超过100个字符")
    private String courseName;

    //修改后的课程简介 允许清空
    @Size(max = 1000, message = "课程简介不能超过1000个字符")
    private String description;
}
