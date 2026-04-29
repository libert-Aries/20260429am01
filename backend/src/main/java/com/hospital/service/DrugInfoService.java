package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInfo;

public interface DrugInfoService extends IService<DrugInfo> {

    Page<DrugInfo> queryPage(PageQuery query);

    DrugInfo getDetailById(Long id);
}
