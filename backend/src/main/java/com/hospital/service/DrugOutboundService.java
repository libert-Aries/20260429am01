package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugOutbound;

public interface DrugOutboundService extends IService<DrugOutbound> {

    Page<DrugOutbound> queryPage(PageQuery query);

    DrugOutbound getDetailById(Long id);

    boolean saveOutbound(DrugOutbound outbound);

    boolean cancelOutbound(Long id);
}
