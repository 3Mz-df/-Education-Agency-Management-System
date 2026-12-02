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
    //新增套餐
    @PostMapping
    public Result<Long> add(@Valid @RequestBody PackageAddDTO packageAddDTO){
        Long packageId = eduPackageService.addPackage(packageAddDTO);
        return Result.success(packageId);
    }
    //根据id查询套餐详情
    @GetMapping("/{id}")
        public Result<EduPackage> detail(@PathVariable("id") Long id){
        EduPackage eduPackage = eduPackageService.getPackageDetail(id);
        return Result.success(eduPackage);
    }
    //套餐分页查询
    @GetMapping("/page")
    public Result<PageResult<EduPackage>> page(@Valid @ModelAttribute@ParameterObject PackageQueryDTO packageQueryDTO){
        PageResult<EduPackage> pageResult = eduPackageService.pageQuery(packageQueryDTO);
        return Result.success(pageResult);
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody PackageUpdateDTO packageUpdateDTO){
        eduPackageService.updatePackage(packageUpdateDTO);
        return Result.success();
    }
}
