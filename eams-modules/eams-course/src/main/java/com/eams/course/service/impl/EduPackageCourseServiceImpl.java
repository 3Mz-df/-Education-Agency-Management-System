package com.eams.course.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eams.common.enums.ResultCode;
import com.eams.common.exception.BizException;
import com.eams.course.dto.PackageCourseUpdateDTO;
import com.eams.course.entity.EduPackage;
import com.eams.course.entity.EduPackageCourse;
import com.eams.course.enums.PackageStatus;
import com.eams.course.mapper.EduCourseMapper;
import com.eams.course.mapper.EduPackageCourseMapper;
import com.eams.course.mapper.EduPackageMapper;
import com.eams.course.service.EduPackageCourseService;
import org.springframework.stereotype.Service;

/**
 * 套餐关联课程业务接口实现类
 */
@Service
public class EduPackageCourseServiceImpl extends ServiceImpl<EduPackageCourseMapper, EduPackageCourse> implements EduPackageCourseService {
    //用于查询套餐
    private final EduPackageMapper eduPackageMapper;
    //用于查询课程
    private final EduCourseMapper eduCourseMapper;
    //注入mapper对象
    public EduPackageCourseServiceImpl(EduPackageMapper eduPackageMapper, EduCourseMapper eduCourseMapper){
        this.eduPackageMapper = eduPackageMapper;
        this.eduCourseMapper = eduCourseMapper;
    }

    /**
     * 设置套餐包含的课程，整体替换原有的关联 实现
     * @param packageId
     * @param packageCourseUpdateDTO
     */
    @Override
    public void updatePackageCourse(Long packageId, PackageCourseUpdateDTO packageCourseUpdateDTO) {
        //套餐id必须是正数
        if (packageId == null || packageId <= 0) {
            throw new BizException(ResultCode.VALIDATE_FAILED, "套餐id必须是正数");
        }
        //必须提供课程id列表，允许穿孔列表清空关联
        if (packageCourseUpdateDTO == null || packageCourseUpdateDTO.getCourseIds() == null){
            throw new BizException(ResultCode.VALIDATE_FAILED, "课程id列表必须传入");
        }
        //根据套餐id查询套餐表
        EduPackage eduPackage = eduPackageMapper.selectById(packageId);
        //套餐不存在，停止后续操作
        if (eduPackage == null) {
            throw new BizException(ResultCode.NOT_FOUND,"套餐不存在");
        }
        //读取套餐当前状态
        Integer currentStatus = eduPackage.getStatus();
        if (currentStatus == null) {
            throw new BizException(ResultCode.VALIDATE_FAILED, "套餐状态异常");
        }
        //已上架的套餐要先下架
        if (currentStatus == PackageStatus.PUBLISHED.getCode()){
            throw new BizException(ResultCode.VALIDATE_FAILED, "已上架的套餐要求先下架");
        }
        //只允许草稿或者已下架的套餐调整课程
        if (currentStatus != PackageStatus.DRAFT.getCode() && currentStatus != PackageStatus.OFF_SHELF.getCode()) {
            throw new BizException(ResultCode.VALIDATE_FAILED, "只允许草稿或者已下架的套餐调整课程");
        }
    }
}
