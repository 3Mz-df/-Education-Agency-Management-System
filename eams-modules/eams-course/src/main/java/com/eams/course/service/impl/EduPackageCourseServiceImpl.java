package com.eams.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eams.common.enums.ResultCode;
import com.eams.common.exception.BizException;
import com.eams.course.dto.PackageCourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.entity.EduPackage;
import com.eams.course.entity.EduPackageCourse;
import com.eams.course.enums.PackageStatus;
import com.eams.course.mapper.EduCourseMapper;
import com.eams.course.mapper.EduPackageCourseMapper;
import com.eams.course.mapper.EduPackageMapper;
import com.eams.course.service.EduPackageCourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
    public EduPackageCourseServiceImpl(EduPackageMapper eduPackageMapper, EduCourseMapper eduCourseMapper) {
        this.eduPackageMapper = eduPackageMapper;
        this.eduCourseMapper = eduCourseMapper;
    }

    /**
     * 根据套餐id查询课程列表
     * @param packageId
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<EduCourse> listPackageCourses(Long packageId) {
        if (packageId == null || packageId <= 0) {
            throw new BizException(ResultCode.VALIDATE_FAILED, "套餐id必须是正数");
        }
        if (eduPackageMapper.selectById(packageId) == null) {
            throw new BizException(ResultCode.NOT_FOUND, "套餐不存在");
        }

        // 中间表只记录关联，先查出这个套餐的课程 ID。
        List<EduPackageCourse> relations = this.list(new LambdaQueryWrapper<EduPackageCourse>()
                .select(EduPackageCourse::getCourseId)
                .eq(EduPackageCourse::getPackageId, packageId));
        if (relations.isEmpty()) {
            return List.of();
        }
        List<Long> courseIds = new ArrayList<>(relations.size());
        for (EduPackageCourse relation : relations) {
            courseIds.add(relation.getCourseId());
        }

        // 按课程 ID 批量查询详情，让返回顺序保持一致。
        return eduCourseMapper.selectList(new LambdaQueryWrapper<EduCourse>()
                .in(EduCourse::getId, courseIds)
                .orderByAsc(EduCourse::getId));
    }

    /**
     * 设置套餐包含的课程，整体替换原有的关联 实现
     * @param packageId
     * @param packageCourseUpdateDTO
     */
    @Override
    @Transactional
    public void updatePackageCourse(Long packageId, PackageCourseUpdateDTO packageCourseUpdateDTO) {
        //套餐id必须是正数
        if (packageId == null || packageId <= 0) {
            throw new BizException(ResultCode.VALIDATE_FAILED, "套餐id必须是正数");
        }
        //必须提供课程id列表，允许穿孔列表清空关联
        if (packageCourseUpdateDTO == null || packageCourseUpdateDTO.getCourseIds() == null){
            throw new BizException(ResultCode.VALIDATE_FAILED, "课程id列表必须传入");
        }
        //根据套餐id查询套餐表 加锁
        EduPackage eduPackage = eduPackageMapper.selectOne(
                new LambdaQueryWrapper<EduPackage>()
                        .eq(EduPackage::getId, packageId)
                        .last("FOR UPDATE")
        );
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
        //收集校验通过的课程id，同一个id只保留一次
        Set<Long> uniqueCourseIds = new LinkedHashSet<>();
        for(Long courseId : packageCourseUpdateDTO.getCourseIds()) {
            if (courseId == null || courseId <= 0) {
                throw new BizException(ResultCode.VALIDATE_FAILED,"课程id必须大于0");
            }
            uniqueCourseIds.add(courseId);
        }
        //有课程id时，批量查询课程表
        if (!uniqueCourseIds.isEmpty()) {
            List<EduCourse> course = eduCourseMapper.selectBatchIds(uniqueCourseIds);
            //查到课程比请求的id少，则课程不存在
            if (course.size() != uniqueCourseIds.size()) {
                throw new BizException(ResultCode.NOT_FOUND, "部分课程不存在");
            }
        }
            //只删除当前套餐的旧关联
            this.remove(new LambdaQueryWrapper<EduPackageCourse>()
                    .eq(EduPackageCourse::getPackageId, packageId));
            //空列表表示清空，删完结束
            if (uniqueCourseIds.isEmpty()){
                return;
            }
            //每个课程Id对应一条新的关联记录
            List<EduPackageCourse> relations = new ArrayList<>();
            for(Long courseId : uniqueCourseIds) {
                EduPackageCourse relation = new EduPackageCourse();
                relation.setPackageId(packageId);
                relation.setCourseId(courseId);
                relations.add(relation);
            }
            //批量保存，失败抛异常让事务回滚
            if (!this.saveBatch(relations)) {
                throw new BizException("保存套餐课程失败，请稍后重试");
            }
    }
}
