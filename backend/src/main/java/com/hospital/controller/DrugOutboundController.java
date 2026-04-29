package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.DrugOutbound;
import com.hospital.service.DrugOutboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/outbound")
public class DrugOutboundController {

    @Autowired
    private DrugOutboundService outboundService;

    @PostMapping("/page")
    public Result<Page<DrugOutbound>> page(@RequestBody PageQuery query) {
        Page<DrugOutbound> page = outboundService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<DrugOutbound> getById(@PathVariable Long id) {
        DrugOutbound outbound = outboundService.getDetailById(id);
        return outbound != null ? Result.success(outbound) : Result.error("出库记录不存在");
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody DrugOutbound outbound) {
        try {
            boolean saved = outboundService.saveOutbound(outbound);
            return saved ? Result.success(true) : Result.error("保存失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        try {
            boolean canceled = outboundService.cancelOutbound(id);
            return canceled ? Result.success(true) : Result.error("取消失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
