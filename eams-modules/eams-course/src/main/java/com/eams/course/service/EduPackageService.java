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
    /**
     * 新增套餐
     * @param packageAddDTO
     * @return
     */
    Long addPackage(PackageAddDTO packageAddDTO);

    /**
     * 根据ID查询套餐详情
     * @param id
     * @return
     */
    EduPackage getPackageDetail(Long id);

    /**
     * 根据条件分页查询套餐
     * @param packageQueryDTO
     * @return
     */
    PageResult<EduPackage> pageQuery(PackageQueryDTO packageQueryDTO);

    /**
     * 修改套餐
     * @param packageUpdateDTO
     */
    void updatePackage(PackageUpdateDTO packageUpdateDTO);

    /**
     * 上架套餐
     * @param id
     */
    void publishPackage(Long id);

    /**
     * 下架套餐
     * @param id
     */
    void offShelfPackage(Long id);

    /**
     * 删除套餐
     * @param id
     */
    void deletePackage(Long id);
}
