package com.hospital.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.Warehouse;
import com.hospital.mapper.WarehouseMapper;
import com.hospital.service.WarehouseService;
import org.springframework.stereotype.Service;

@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

    @Override
    public Page<Warehouse> queryPage(PageQuery query) {
        Page<Warehouse> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(Warehouse::getWarehouseName, query.getKeyword())
                    .or().like(Warehouse::getWarehouseCode, query.getKeyword())
                    .or().like(Warehouse::getManager, query.getKeyword());
        }
        wrapper.orderByDesc(Warehouse::getCreateTime);

        return this.page(page, wrapper);
    }
}
