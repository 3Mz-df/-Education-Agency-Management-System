package com.eams.course.controller;

import com.eams.common.api.Result;
import com.eams.course.dto.PackageCourseUpdateDTO;
import com.eams.course.service.EduPackageCourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/package")
public class PackageCourseController {
    private final EduPackageCourseService eduPackageCourseService;

    public PackageCourseController(EduPackageCourseService eduPackageCourseService){
        this.eduPackageCourseService = eduPackageCourseService;
    }

    @PutMapping("/{packageId}/courses")
    public Result<Void> updateCourses(@PathVariable("packageId") Long packageId, @Valid @RequestBody PackageCourseUpdateDTO dto) {
        //把这个套餐课程整批替换为请求中给出的列表
        eduPackageCourseService.updatePackageCourse(packageId, dto);
        return Result.success();
    }
}
