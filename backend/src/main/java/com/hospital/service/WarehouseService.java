package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.Warehouse;

public interface WarehouseService extends IService<Warehouse> {

    Page<Warehouse> queryPage(PageQuery query);
}
