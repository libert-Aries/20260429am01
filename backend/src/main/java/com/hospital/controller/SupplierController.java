package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.Supplier;
import com.hospital.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @PostMapping("/page")
    public Result<Page<Supplier>> page(@RequestBody PageQuery query) {
        Page<Supplier> page = supplierService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/list")
    public Result<List<Supplier>> list() {
        List<Supplier> list = supplierService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Supplier> getById(@PathVariable Long id) {
        Supplier supplier = supplierService.getById(id);
        return supplier != null ? Result.success(supplier) : Result.error("供应商不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Supplier supplier) {
        boolean saved = supplierService.save(supplier);
        return saved ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Supplier supplier) {
        if (supplier.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean updated = supplierService.updateById(supplier);
        return updated ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = supplierService.removeById(id);
        return deleted ? Result.success(true) : Result.error("删除失败");
    }
}
