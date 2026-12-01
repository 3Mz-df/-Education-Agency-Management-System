package com.eams.course.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eams.common.api.PageResult;
import com.eams.course.dto.CourseAddDTO;
import com.eams.course.dto.CourseQueryDTO;
import com.eams.course.dto.CourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.entity.EduPackage;

/**
 * 课程业务接口
 */
public interface EduCourseService extends IService<EduCourse> {

    //新增课程
    Long addCourse(CourseAddDTO courseAddDTO);

    //根据id查询课程详情
    EduCourse getCourseDetail(Long id);

    //分页查询课程
    PageResult<EduCourse> pageQuery(CourseQueryDTO courseQueryDTO);

    //修改课程
    void updateCourse(CourseUpdateDTO courseUpdateDTO);

    //课程状态 上架
    void publishedCourse(Long id);
    //课程状态 下架
    void offShelfCourse(Long id);

    //删除课程
    void deleteCourse(Long id);
}

