package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.Warehouse;
import com.hospital.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @PostMapping("/page")
    public Result<Page<Warehouse>> page(@RequestBody PageQuery query) {
        Page<Warehouse> page = warehouseService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/list")
    public Result<List<Warehouse>> list() {
        List<Warehouse> list = warehouseService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.getById(id);
        return warehouse != null ? Result.success(warehouse) : Result.error("仓库不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Warehouse warehouse) {
        boolean saved = warehouseService.save(warehouse);
        return saved ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Warehouse warehouse) {
        if (warehouse.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean updated = warehouseService.updateById(warehouse);
        return updated ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = warehouseService.removeById(id);
        return deleted ? Result.success(true) : Result.error("删除失败");
    }
}
