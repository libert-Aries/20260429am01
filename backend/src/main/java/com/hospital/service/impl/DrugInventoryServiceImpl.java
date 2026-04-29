package com.hospital.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInfo;
import com.hospital.entity.DrugInventory;
import com.hospital.entity.Warehouse;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.mapper.DrugInventoryMapper;
import com.hospital.mapper.WarehouseMapper;
import com.hospital.service.DrugInventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DrugInventoryServiceImpl extends ServiceImpl<DrugInventoryMapper, DrugInventory> implements DrugInventoryService {

    @Autowired
    private DrugInfoMapper drugInfoMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    public Page<DrugInventory> queryPage(PageQuery query) {
        Page<DrugInventory> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            List<Long> drugIds = drugInfoMapper.selectList(
                    new LambdaQueryWrapper<DrugInfo>()
                            .like(DrugInfo::getDrugName, query.getKeyword())
                            .or().like(DrugInfo::getDrugCode, query.getKeyword())
            ).stream().map(DrugInfo::getId).collect(Collectors.toList());

            if (!drugIds.isEmpty()) {
                wrapper.in(DrugInventory::getDrugId, drugIds);
            } else {
                wrapper.eq(DrugInventory::getDrugId, -1);
            }
        }
        wrapper.orderByDesc(DrugInventory::getUpdateTime);

        Page<DrugInventory> result = this.page(page, wrapper);
        result.getRecords().forEach(this::fillRelatedInfo);

        return result;
    }

    @Override
    public List<DrugInventory> getByDrugId(Long drugId) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, drugId)
                .gt(DrugInventory::getQuantity, 0)
                .orderByAsc(DrugInventory::getExpiryDate);

        List<DrugInventory> list = this.list(wrapper);
        list.forEach(this::fillRelatedInfo);
        return list;
    }

    @Override
    public List<DrugInventory> getLowStock() {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(DrugInventory::getMinStock, 0)
                .and(w -> w.le(DrugInventory::getQuantity, DrugInventory::getMinStock))
                .orderByAsc(DrugInventory::getQuantity);

        List<DrugInventory> list = this.list(wrapper);
        list.forEach(this::fillRelatedInfo);
        return list;
    }

    @Override
    public List<DrugInventory> getExpiringSoon() {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysLater = today.plusDays(30);

        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(DrugInventory::getQuantity, 0)
                .isNotNull(DrugInventory::getExpiryDate)
                .between(DrugInventory::getExpiryDate, today, thirtyDaysLater)
                .orderByAsc(DrugInventory::getExpiryDate);

        List<DrugInventory> list = this.list(wrapper);
        list.forEach(this::fillRelatedInfo);
        return list;
    }

    private void fillRelatedInfo(DrugInventory inventory) {
        if (inventory.getDrugId() != null) {
            DrugInfo drug = drugInfoMapper.selectById(inventory.getDrugId());
            if (drug != null) {
                inventory.setDrugName(drug.getDrugName());
                inventory.setDrugCode(drug.getDrugCode());
                inventory.setGenericName(drug.getGenericName());
                inventory.setSpecification(drug.getSpecification());
                inventory.setUnit(drug.getUnit());
                inventory.setManufacturer(drug.getManufacturer());
            }
        }

        if (inventory.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(inventory.getWarehouseId());
            if (warehouse != null) {
                inventory.setWarehouseName(warehouse.getWarehouseName());
            }
        }

        if (inventory.getExpiryDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), inventory.getExpiryDate());
            inventory.setDaysToExpiry((int) days);
        }
    }
}
