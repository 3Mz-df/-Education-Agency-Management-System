package com.eams.course.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.entity.EduPackage;

/**
 * 课程套餐业务接口
 */
public interface EduPackageService extends IService<EduPackage> {
    //新增套餐
    Long addPackage(PackageAddDTO packageAddDTO);
}
