package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.entity.DrugCategory;
import com.hospital.service.DrugCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class DrugCategoryController {

    @Autowired
    private DrugCategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<DrugCategory>> getTree() {
        List<DrugCategory> tree = categoryService.listWithTree();
        return Result.success(tree);
    }

    @GetMapping("/list")
    public Result<List<DrugCategory>> list() {
        List<DrugCategory> list = categoryService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<DrugCategory> getById(@PathVariable Long id) {
        DrugCategory category = categoryService.getById(id);
        return category != null ? Result.success(category) : Result.error("分类不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody DrugCategory category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        boolean saved = categoryService.save(category);
        return saved ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody DrugCategory category) {
        if (category.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean updated = categoryService.updateById(category);
        return updated ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean deleted = categoryService.removeCategoryById(id);
            return deleted ? Result.success(true) : Result.error("删除失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
