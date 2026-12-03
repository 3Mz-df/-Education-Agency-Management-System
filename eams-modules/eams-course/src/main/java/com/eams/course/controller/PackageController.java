package com.eams.course.controller;

import com.eams.common.api.PageResult;
import com.eams.common.api.Result;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.dto.PackageQueryDTO;
import com.eams.course.dto.PackageUpdateDTO;
import com.eams.course.entity.EduPackage;
import com.eams.course.service.EduPackageService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

/**
 * 课程套餐接口
 */
@RestController
@RequestMapping("/package")
public class PackageController {
    private final EduPackageService eduPackageService;
    //注入业务对象
    public PackageController(EduPackageService eduPackageService){
        this.eduPackageService = eduPackageService;
    }
    /**
     * 新增套餐
     * @param packageAddDTO
     * @return
     */
    @PostMapping
    public Result<Long> add(@Valid @RequestBody PackageAddDTO packageAddDTO){
        Long packageId = eduPackageService.addPackage(packageAddDTO);
        return Result.success(packageId);
    }


    /**
     * 根据id查询套餐详情
     * @param id
     * @return
     */
    @GetMapping("/{id}")
        public Result<EduPackage> detail(@PathVariable("id") Long id){
        EduPackage eduPackage = eduPackageService.getPackageDetail(id);
        return Result.success(eduPackage);
    }

    /**
     * 套餐分页查询
     * @param packageQueryDTO
     * @return
     */
    @GetMapping("/page")
    public Result<PageResult<EduPackage>> page(@Valid @ModelAttribute@ParameterObject PackageQueryDTO packageQueryDTO){
        PageResult<EduPackage> pageResult = eduPackageService.pageQuery(packageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 修改套餐
     * @param packageUpdateDTO
     * @return
     */
    @PutMapping
    public Result<Void> update(@Valid @RequestBody PackageUpdateDTO packageUpdateDTO){
        eduPackageService.updatePackage(packageUpdateDTO);
        return Result.success();
    }

    /**
     * 上架套餐
     * @param id
     * @return
     */
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable("id") Long id){
        eduPackageService.publishPackage(id);
        return Result.success();
    }

    /**
     * 下架套餐
     * @param id
     * @return
     */
    @PutMapping("/{id}/offShelf")
    public Result<Void> offShelf(@PathVariable("id") Long id){
        eduPackageService.offShelfPackage(id);
        return Result.success();
    }

    /**
     * 删除套餐
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id){
        eduPackageService.deletePackage(id);
        return Result.success();
    }
}
