package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInventory;

import java.util.List;

public interface DrugInventoryService extends IService<DrugInventory> {

    Page<DrugInventory> queryPage(PageQuery query);

    List<DrugInventory> getByDrugId(Long drugId);

    List<DrugInventory> getLowStock();

    List<DrugInventory> getExpiringSoon();
}
