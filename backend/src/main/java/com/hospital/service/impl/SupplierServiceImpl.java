package com.hospital.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.Supplier;
import com.hospital.mapper.SupplierMapper;
import com.hospital.service.SupplierService;
import org.springframework.stereotype.Service;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Override
    public Page<Supplier> queryPage(PageQuery query) {
        Page<Supplier> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(Supplier::getSupplierName, query.getKeyword())
                    .or().like(Supplier::getSupplierCode, query.getKeyword())
                    .or().like(Supplier::getContactPerson, query.getKeyword());
        }
        wrapper.orderByDesc(Supplier::getCreateTime);

        return this.page(page, wrapper);
    }
}
