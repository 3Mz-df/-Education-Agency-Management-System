package com.eams.course.controller;

import com.eams.common.api.Result;
import com.eams.course.dto.PackageCourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.service.EduPackageCourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/package")
public class PackageCourseController {
    private final EduPackageCourseService eduPackageCourseService;

    public PackageCourseController(EduPackageCourseService eduPackageCourseService){
        this.eduPackageCourseService = eduPackageCourseService;
    }

    /**
     * 根据套餐id查询课程列表
     * @param packageId
     * @return
     */
    @GetMapping("/{packageId}/courses")
    public Result<List<EduCourse>> listCourses(@PathVariable("packageId") Long packageId) {
        List<EduCourse> courses = eduPackageCourseService.listPackageCourses(packageId);
        return Result.success(courses);
    }

    /**
     * 设置套餐关联课程
     * @param packageId
     * @param dto
     * @return
     */
    @PutMapping("/{packageId}/courses")
    public Result<Void> updateCourses(@PathVariable("packageId") Long packageId, @Valid @RequestBody PackageCourseUpdateDTO dto) {
        //把这个套餐课程整批替换为请求中给出的列表
        eduPackageCourseService.updatePackageCourse(packageId, dto);
        return Result.success();
    }
}
