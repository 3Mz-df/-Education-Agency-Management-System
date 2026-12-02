package com.eams.course.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eams.common.api.PageResult;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.dto.PackageQueryDTO;
import com.eams.course.dto.PackageUpdateDTO;
import com.eams.course.entity.EduPackage;

/**
 * 课程套餐业务接口
 */
public interface EduPackageService extends IService<EduPackage> {
    //新增套餐
    Long addPackage(PackageAddDTO packageAddDTO);

    //根据ID查询套餐详情
    EduPackage getPackageDetail(Long id);

    //套餐分页查询
    PageResult<EduPackage> pageQuery(PackageQueryDTO packageQueryDTO);

    //套餐修改
    void updatePackage(PackageUpdateDTO packageUpdateDTO);
}
