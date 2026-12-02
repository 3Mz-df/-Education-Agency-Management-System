package com.eams.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eams.common.api.PageResult;
import com.eams.common.enums.ResultCode;
import com.eams.common.exception.BizException;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.dto.PackageQueryDTO;
import com.eams.course.dto.PackageUpdateDTO;
import com.eams.course.entity.EduPackage;
import com.eams.course.mapper.EduPackageMapper;
import com.eams.course.service.EduPackageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 课程套餐业务实现
 */
@Service
public class EduPackageServiceImpl extends ServiceImpl<EduPackageMapper, EduPackage> implements EduPackageService {

    /**
     * 新增套餐
     */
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

    /**
     * 根据ID查询套餐详情
     * @param id
     * @return
     */
    @Override
    public EduPackage getPackageDetail(Long id) {
        //根据主键查询套餐
        EduPackage eduPackage = this.getById(id);
        if (eduPackage == null){
            throw new BizException(ResultCode.NOT_FOUND, "套餐不存在");
        }
        return eduPackage;
    }

    /**
     * 套餐分页查询
     * @param packageQueryDTO
     * @return
     */
    @Override
    public PageResult<EduPackage> pageQuery(PackageQueryDTO packageQueryDTO) {
        //分页对象
        Page<EduPackage> page = new Page<>(
                packageQueryDTO.getPageNum(),
                packageQueryDTO.getPageSize()
        );
        //查询条件
        LambdaQueryWrapper<EduPackage> wrapper = new LambdaQueryWrapper<>();
        //传入有效关键词根据套餐名称模糊查询
        String keyword = packageQueryDTO.getKeyword();
        if (keyword != null && !keyword.isBlank()){
            wrapper.like(EduPackage::getPackageName,keyword.trim());
        }
        //传入状态按状态精确筛选
        if (packageQueryDTO.getStatus() != null) {
            wrapper.eq(EduPackage::getStatus,packageQueryDTO.getStatus());
        }
        //按ID排倒序
        wrapper.orderByDesc(EduPackage::getId);

        this.page(page,wrapper);
        return PageResult.of(
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getRecords()
        );
    }

    /**
     * 修改套餐
     */
    @Override
    public void updatePackage(PackageUpdateDTO packageUpdateDTO) {
        //确认套餐存在
        this.getPackageDetail(packageUpdateDTO.getId());
        //简介未传或传null清空
        String description = packageUpdateDTO.getDescription();
        if (description == null){
            description = "";
        }

        //指定要修改的套餐，要更新的字段
        LambdaUpdateWrapper<EduPackage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EduPackage::getId, packageUpdateDTO.getId())
                .set(EduPackage::getPackageName, packageUpdateDTO.getPackageName().trim())
                .set(EduPackage::getDescription, description)
                .set(EduPackage::getPrice,packageUpdateDTO.getPrice())
                .set(EduPackage::getUpdateTime, LocalDateTime.now());
        boolean updated = this.update(wrapper);
        if (!updated){
            throw new BizException("套餐修改失败,请稍后再试");
        }
    }
}
