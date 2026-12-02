package com.eams.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eams.common.api.PageResult;
import com.eams.common.enums.ResultCode;
import com.eams.common.exception.BizException;
import com.eams.course.dto.CourseAddDTO;
import com.eams.course.dto.CourseQueryDTO;
import com.eams.course.dto.CourseUpdateDTO;
import com.eams.course.entity.EduCourse;
import com.eams.course.entity.EduPackage;
import com.eams.course.enums.CourseStatus;
import com.eams.course.mapper.EduCourseMapper;
import com.eams.course.service.EduCourseService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 课程业务实现
 */
@Service
public class EduCourseServiceImpl
        extends ServiceImpl<EduCourseMapper, EduCourse>
        implements EduCourseService{
    /**
     * 添加课程
     * @param courseAddDTO
     * @return
     */
    @Override
    public Long addCourse(CourseAddDTO courseAddDTO) {
        //创建课程对象 保存到数据库
        EduCourse course = new EduCourse();
        //请求参数对象的数据复制到实体对象 逻辑搞清楚
        course.setCourseName(courseAddDTO.getCourseName());
        course.setDescription(courseAddDTO.getDescription());
        //新课程默认保存为草稿
        course.setStatus(0);
        //新增方法
        save(course);
        //数据库自动生成的id
        return course.getId();
    }

    /**
     * 查询获取课程详情
     * @param id
     * @return
     */
    @Override
    public EduCourse getCourseDetail(Long id){
        EduCourse course = getById(id);
        if (course == null){
            throw new BizException(ResultCode.NOT_FOUND,"课程不存在");
        }
        else {
            return course;
        }
    }

    /**
     * 分页查询课程
     * @param queryDTO
     * @return
     */
    @Override
    public PageResult<EduCourse> pageQuery(CourseQueryDTO queryDTO){
        //创建分页对象 设置页码和每页条数
        Page<EduCourse> page1 = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        //创建查询条件清单
        LambdaQueryWrapper<EduCourse> wrapper = new LambdaQueryWrapper<>();
        //传入关键词时根据课程名称模糊查询
        String keyword = queryDTO.getKeyword();
        if(keyword != null && !keyword.isBlank()){
            wrapper.like(EduCourse::getCourseName, keyword.trim());
        }
        //传入状态时按状态精确筛选
        if (queryDTO.getStatus() != null){
            wrapper.eq(EduCourse::getStatus, queryDTO.getStatus());
        }
        //按课程id倒叙排列（新课程在前面）
        wrapper.orderByDesc(EduCourse::getId);

        //执行分页查询
        this.page(page1, wrapper);

        return PageResult.of(
                page1.getCurrent(),
                page1.getSize(),
                page1.getTotal(),
                page1.getRecords()
        );
    }

    /**
     * 修改课程
     * @param courseUpdateDTO
     */
    @Override
    public void updateCourse(CourseUpdateDTO courseUpdateDTO){
        //确认课程存在，查不到抛出“课程不存在”
        this.getCourseDetail(courseUpdateDTO.getId());

        //简介未传或传入null统一按清空处理
        String description = courseUpdateDTO.getDescription();
        if (description == null){
            description = "";
        }

        //指定要修改的记录 要更新的字段
        LambdaUpdateWrapper<EduCourse> wrapper = new LambdaUpdateWrapper<>();

        wrapper.eq(EduCourse::getId, courseUpdateDTO.getId())
                .set(EduCourse::getCourseName, courseUpdateDTO.getCourseName().trim())
                .set(EduCourse::getDescription, description)
                .set(EduCourse::getUpdateTime, LocalDateTime.now());

        //执行修改
        boolean updated = this.update(wrapper);
        if(!updated){
            throw new BizException("课程修改失败，请刷新后重试");
        }
    }

    /**
     * 课程状态（上架）
     * @param id
     */
    @Override
    public void publishedCourse(Long id){
        //查询课程 不存在时在详情方法中抛出异常
        EduCourse course = this.getCourseDetail(id);
        Integer currentStatus = course.getStatus();

        //检查是否有值
        if (currentStatus == null){
            throw new BizException("课程状态异常，无法上架");
        }

        //不允许重复上架
        if (currentStatus == CourseStatus.PUBLISHED.getCode()){
            throw new BizException("课程已上架，请勿重复操作");
        }

        //限定只有草稿或下架课程才能上架
        if (currentStatus != CourseStatus.DRAFT.getCode() && currentStatus != CourseStatus.OFF_SHELF.getCode()){
            throw new BizException("当前课程d状态不允许上架");
        }

        //指定要更新的课程，并设置上架状态和修改时间
        LambdaUpdateWrapper<EduCourse> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EduCourse::getId,id)
                .eq(EduCourse::getStatus,currentStatus)
                .set(EduCourse::getStatus,CourseStatus.PUBLISHED.getCode())
                .set(EduCourse::getUpdateTime,LocalDateTime.now());

        //执行数据库更新
        boolean updated = this.update(wrapper);
        if (!updated){
            throw new BizException("课程上架失败，请刷新后重试");
        }
    }

    /**
     * 课程状态（下架）
     * @param id
     */
    @Override
    public void offShelfCourse(Long id){
        //查询课程 不存在时在详情方法中抛出异常\
        EduCourse course = this.getCourseDetail(id);
        Integer currentStatus = course.getStatus();
        if (currentStatus == null){
            throw new BizException("课程状态异常，无法下架");
        }
        if (currentStatus == CourseStatus.OFF_SHELF.getCode()){
            throw new BizException("课程已下架，请勿重复操作");
        }
        if (currentStatus != CourseStatus.PUBLISHED.getCode()){
            throw new BizException("当前课程状态不允许下架");
        }
        LambdaUpdateWrapper<EduCourse> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EduCourse::getId,id)
                .eq(EduCourse::getStatus,currentStatus)
                .set(EduCourse::getStatus,CourseStatus.OFF_SHELF.getCode())
                .set(EduCourse::getUpdateTime,LocalDateTime.now());

        boolean updated = this.update(wrapper);
        if (!updated){
            throw new BizException("课程下架失败，请刷新后重试");
        }
    }

    /**
     * 删除课程
     * @param id
     */
    @Override
    public void deleteCourse(Long id){
        //查询课程 不存在时在详情方法中抛出异常
        EduCourse course = this.getCourseDetail(id);
        Integer currentStatus = course.getStatus();

        //检查课程状态
        if (currentStatus == null){
            throw new BizException("课程状态异常，无法删除");
        }
        //删除上架课程时抛异常提醒下架
        if (currentStatus == CourseStatus.PUBLISHED.getCode()){
            throw new BizException("请先下架课程再进行删除操作");
        }
        //只允许删除下架课程和草稿
        if(currentStatus != CourseStatus.OFF_SHELF.getCode() && currentStatus != CourseStatus.DRAFT.getCode()){
            throw new BizException("当前课程状态不允许删除");
        }
        //设置删除条件：ID匹配，状态任然和查询时一致
        LambdaQueryWrapper<EduCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduCourse::getId, id)
                .eq(EduCourse::getStatus, currentStatus);
        //执行删除
        boolean deleted = this.remove(wrapper);
        if (!deleted){
            throw new BizException("课程删除失败，请刷新后重试");
        }
    }
}
