package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.DrugInbound;
import com.hospital.service.DrugInboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inbound")
public class DrugInboundController {

    @Autowired
    private DrugInboundService inboundService;

    @PostMapping("/page")
    public Result<Page<DrugInbound>> page(@RequestBody PageQuery query) {
        Page<DrugInbound> page = inboundService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<DrugInbound> getById(@PathVariable Long id) {
        DrugInbound inbound = inboundService.getDetailById(id);
        return inbound != null ? Result.success(inbound) : Result.error("入库记录不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody DrugInbound inbound) {
        try {
            boolean saved = inboundService.saveInbound(inbound);
            return saved ? Result.success(true) : Result.error("保存失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        try {
            boolean canceled = inboundService.cancelInbound(id);
            return canceled ? Result.success(true) : Result.error("取消失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
