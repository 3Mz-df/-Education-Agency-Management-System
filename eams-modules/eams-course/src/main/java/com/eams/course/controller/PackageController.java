package com.eams.course.controller;

import com.eams.common.api.Result;
import com.eams.course.dto.PackageAddDTO;
import com.eams.course.entity.EduPackage;
import com.eams.course.service.EduPackageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
