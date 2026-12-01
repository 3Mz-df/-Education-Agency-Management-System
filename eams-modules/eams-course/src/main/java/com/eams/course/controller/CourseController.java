package com.eams.course.controller;

import com.eams.common.api.PageResult;
import com.eams.common.api.Result;
import com.eams.course.dto.CourseAddDTO;
import com.eams.course.dto.CourseQueryDTO;
import com.eams.course.dto.CourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.service.EduCourseService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程接口
 */
@RestController
@RequestMapping("/course")
public class CourseController {

    private final EduCourseService eduCourseService;

    //构造方法注入课程业务对象
    public CourseController(EduCourseService eduCourseService){
        this.eduCourseService = eduCourseService;
    }

    //查看课程列表
    @GetMapping("/list")
    public Result<List<EduCourse>> list(){
        List<EduCourse> courses = eduCourseService.list();
        return Result.success(courses);
    }

    //新增课程
    @PostMapping
    public Result<Long> add(@Valid @RequestBody CourseAddDTO courseAddDTO){
        //拿到新课程ID
        Long courseId = eduCourseService.addCourse(courseAddDTO);
        return Result.success(courseId);
    }

    //查看课程详情
    @GetMapping("/{id}")
    public Result<EduCourse> detail(@PathVariable("id") Long id){
        EduCourse course = eduCourseService.getCourseDetail(id);
        return Result.success(course);
    }

    //分页查询课程
    @GetMapping("/page")
    public Result<PageResult<EduCourse>> page(@Valid @ModelAttribute @ParameterObject CourseQueryDTO queryDTO){
        PageResult<EduCourse> pageResult = eduCourseService.pageQuery(queryDTO);
        return Result.success(pageResult);
    }

    //修改课程
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CourseUpdateDTO courseUpdateDTO){
        eduCourseService.updateCourse(courseUpdateDTO);
        return Result.success();
    }

    //课程状态上下架
    //上架
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable("id") Long id) {
        eduCourseService.publishedCourse(id);
        return Result.success();
    }
    //下架
    @PutMapping("/{id}/offShelf")
    public Result<Void> offShelf(@PathVariable("id") Long id) {
        eduCourseService.offShelfCourse(id);
        return Result.success();
    }

    //删除课程
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        eduCourseService.deleteCourse(id);
        return Result.success();
    }
}
