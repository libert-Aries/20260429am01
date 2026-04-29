package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageQuery;
import com.hospital.common.Result;
import com.hospital.entity.DrugDelivery;
import com.hospital.service.DrugDeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DrugDeliveryController {

    @Autowired
    private DrugDeliveryService deliveryService;

    @PostMapping("/page")
    public Result<Page<DrugDelivery>> page(@RequestBody PageQuery query) {
        Page<DrugDelivery> page = deliveryService.queryPage(query);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<DrugDelivery> getById(@PathVariable Long id) {
        DrugDelivery delivery = deliveryService.getDetailById(id);
        return delivery != null ? Result.success(delivery) : Result.error("配送记录不存在");
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody DrugDelivery delivery) {
        try {
            boolean saved = deliveryService.createDelivery(delivery);
            return saved ? Result.success(true) : Result.error("创建失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/start")
    public Result<Boolean> start(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String deliveryPerson = (String) params.get("deliveryPerson");
            boolean success = deliveryService.startDelivery(id, deliveryPerson);
            return success ? Result.success(true) : Result.error("开始配送失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/receive")
    public Result<Boolean> receive(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String receiver = (String) params.get("receiver");
            boolean success = deliveryService.receiveDelivery(id, receiver);
            return success ? Result.success(true) : Result.error("接收失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        try {
            boolean canceled = deliveryService.cancelDelivery(id);
            return canceled ? Result.success(true) : Result.error("取消失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
