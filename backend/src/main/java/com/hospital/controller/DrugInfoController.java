package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.DrugInfo;
import com.hospital.service.DrugInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drug")
public class DrugInfoController {

    @Autowired
    private DrugInfoService drugInfoService;

    @PostMapping("/page")
    public Result<Page<DrugInfo>> page(@RequestBody PageQuery query) {
        Page<DrugInfo> page = drugInfoService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/list")
    public Result<List<DrugInfo>> list() {
        List<DrugInfo> list = drugInfoService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<DrugInfo> getById(@PathVariable Long id) {
        DrugInfo drug = drugInfoService.getDetailById(id);
        return drug != null ? Result.success(drug) : Result.error("药品不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody DrugInfo drug) {
        boolean saved = drugInfoService.save(drug);
        return saved ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody DrugInfo drug) {
        if (drug.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean updated = drugInfoService.updateById(drug);
        return updated ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = drugInfoService.removeById(id);
        return deleted ? Result.success(true) : Result.error("删除失败");
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<DrugInfo>> getByCategoryId(@PathVariable Long categoryId) {
        List<DrugInfo> list = drugInfoService.lambdaQuery()
                .eq(DrugInfo::getCategoryId, categoryId)
                .list();
        return Result.success(list);
    }
}
