package com.eams.course.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eams.common.exception.BizException;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.entity.EduPackage;
import com.eams.course.mapper.EduPackageMapper;
import com.eams.course.service.EduPackageService;
import org.springframework.stereotype.Service;

/**
 * 课程套餐业务实现
 */
@Service
public class EduPackageServiceImpl extends ServiceImpl<EduPackageMapper, EduPackage> implements EduPackageService {
@Override
    public Long addPackage(PackageAddDTO packageAddDTO) {
    //创建套餐实体 接收请求参数中的数据
    EduPackage eduPackage = new EduPackage();
    eduPackage.setPackageName(packageAddDTO.getPackageName().trim());
    eduPackage.setDescription(packageAddDTO.getDescription());
    eduPackage.setPrice(packageAddDTO.getPrice());
    //新增套餐默认为草稿
    eduPackage.setStatus(0);
    //保存到数据库
    boolean saved = this.save(eduPackage);
    if (!saved) {
        throw new BizException("套餐添加失败,请稍后再试");
    }
    return eduPackage.getId();
    }
}
