package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInbound;

public interface DrugInboundService extends IService<DrugInbound> {

    Page<DrugInbound> queryPage(PageQuery query);

    DrugInbound getDetailById(Long id);

    boolean saveInbound(DrugInbound inbound);

    boolean cancelInbound(Long id);
}
