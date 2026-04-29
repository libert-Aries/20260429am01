package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.DrugInventory;
import com.hospital.service.DrugInventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class DrugInventoryController {

    @Autowired
    private DrugInventoryService inventoryService;

    @PostMapping("/page")
    public Result<Page<DrugInventory>> page(@RequestBody PageQuery query) {
        Page<DrugInventory> page = inventoryService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/drug/{drugId}")
    public Result<List<DrugInventory>> getByDrugId(@PathVariable Long drugId) {
        List<DrugInventory> list = inventoryService.getByDrugId(drugId);
        return Result.success(list);
    }

    @GetMapping("/low-stock")
    public Result<List<DrugInventory>> getLowStock() {
        List<DrugInventory> list = inventoryService.getLowStock();
        return Result.success(list);
    }

    @GetMapping("/expiring-soon")
    public Result<List<DrugInventory>> getExpiringSoon() {
        List<DrugInventory> list = inventoryService.getExpiringSoon();
        return Result.success(list);
    }

    @PutMapping("/threshold")
    public Result<Boolean> updateThreshold(@RequestBody DrugInventory inventory) {
        if (inventory.getId() == null) {
            return Result.error("ID不能为空");
        }
        DrugInventory update = new DrugInventory();
        update.setId(inventory.getId());
        update.setMinStock(inventory.getMinStock());
        update.setMaxStock(inventory.getMaxStock());
        boolean updated = inventoryService.updateById(update);
        return updated ? Result.success(true) : Result.error("更新失败");
    }
}
