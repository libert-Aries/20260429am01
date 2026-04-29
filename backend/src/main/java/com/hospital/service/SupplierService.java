package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.Supplier;

public interface SupplierService extends IService<Supplier> {

    Page<Supplier> queryPage(PageQuery query);
}
