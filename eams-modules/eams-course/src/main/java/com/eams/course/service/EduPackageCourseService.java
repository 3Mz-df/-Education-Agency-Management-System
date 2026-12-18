package com.eams.course.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eams.course.dto.PackageCourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.entity.EduPackageCourse;

import java.util.List;

/**
 * 套餐关联课程业务接口
 */
public interface EduPackageCourseService extends IService<EduPackageCourse> {
    /** 根据套餐 ID 查询关联的课程列表。 */
    List<EduCourse> listPackageCourses(Long packageId);

    /**
     * 设置套餐包含的课程，整体替换原有的关联
     * @param packageId
     * @param packageCourseUpdateDTO
     */
    void updatePackageCourse(
            Long packageId,
            PackageCourseUpdateDTO packageCourseUpdateDTO
    );
}
