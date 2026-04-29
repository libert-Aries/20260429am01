package com.hospital.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInfo;
import com.hospital.entity.DrugInbound;
import com.hospital.entity.DrugInventory;
import com.hospital.entity.Supplier;
import com.hospital.entity.Warehouse;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.mapper.DrugInboundMapper;
import com.hospital.mapper.DrugInventoryMapper;
import com.hospital.mapper.SupplierMapper;
import com.hospital.mapper.WarehouseMapper;
import com.hospital.service.DrugInboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class DrugInboundServiceImpl extends ServiceImpl<DrugInboundMapper, DrugInbound> implements DrugInboundService {

    @Autowired
    private DrugInfoMapper drugInfoMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private DrugInventoryMapper inventoryMapper;

    @Override
    public Page<DrugInbound> queryPage(PageQuery query) {
        Page<DrugInbound> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<DrugInbound> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(DrugInbound::getInboundNo, query.getKeyword())
                    .or().like(DrugInbound::getBatchNumber, query.getKeyword());
        }
        wrapper.orderByDesc(DrugInbound::getCreateTime);

        Page<DrugInbound> result = this.page(page, wrapper);
        result.getRecords().forEach(this::fillRelatedInfo);

        return result;
    }

    @Override
    public DrugInbound getDetailById(Long id) {
        DrugInbound inbound = this.getById(id);
        if (inbound != null) {
            fillRelatedInfo(inbound);
        }
        return inbound;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveInbound(DrugInbound inbound) {
        validateInbound(inbound);

        String inboundNo = generateInboundNo();
        inbound.setInboundNo(inboundNo);
        inbound.setInboundTime(LocalDateTime.now());
        inbound.setStatus(1);

        if (inbound.getUnitPrice() != null && inbound.getQuantity() != null) {
            inbound.setTotalAmount(inbound.getUnitPrice().multiply(BigDecimal.valueOf(inbound.getQuantity())));
        }

        boolean saved = this.save(inbound);
        if (saved) {
            updateInventory(inbound, true);
        }

        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelInbound(Long id) {
        DrugInbound inbound = this.getById(id);
        if (inbound == null) {
            throw new IllegalArgumentException("入库记录不存在");
        }
        if (inbound.getStatus() == 0) {
            throw new IllegalArgumentException("该入库记录已作废");
        }

        inbound.setStatus(0);
        boolean updated = this.updateById(inbound);
        if (updated) {
            updateInventory(inbound, false);
        }

        return updated;
    }

    private void validateInbound(DrugInbound inbound) {
        if (inbound.getDrugId() == null) {
            throw new IllegalArgumentException("请选择药品");
        }
        if (inbound.getQuantity() == null || inbound.getQuantity() <= 0) {
            throw new IllegalArgumentException("入库数量必须大于0");
        }

        DrugInfo drugInfo = drugInfoMapper.selectById(inbound.getDrugId());
        if (drugInfo == null) {
            throw new IllegalArgumentException("药品不存在");
        }
    }

    private String generateInboundNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        int random = (int) (Math.random() * 9000 + 1000);
        return "RK" + dateStr + random;
    }

    private void updateInventory(DrugInbound inbound, boolean isAdd) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, inbound.getDrugId())
                .eq(DrugInventory::getBatchNumber, inbound.getBatchNumber())
                .eq(DrugInventory::getWarehouseId, inbound.getWarehouseId());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);

        int quantity = isAdd ? inbound.getQuantity() : -inbound.getQuantity();

        if (inventory == null && isAdd) {
            inventory = new DrugInventory();
            inventory.setDrugId(inbound.getDrugId());
            inventory.setBatchNumber(inbound.getBatchNumber());
            inventory.setWarehouseId(inbound.getWarehouseId());
            inventory.setLocation(inbound.getLocation());
            inventory.setQuantity(inbound.getQuantity());
            inventory.setExpiryDate(inbound.getExpiryDate());
            inventory.setStatus(1);
            inventoryMapper.insert(inventory);
        } else if (inventory != null) {
            int newQuantity = inventory.getQuantity() + quantity;
            if (newQuantity < 0) {
                throw new IllegalArgumentException("库存数量不足，无法操作");
            }

            LambdaUpdateWrapper<DrugInventory> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DrugInventory::getId, inventory.getId())
                    .set(DrugInventory::getQuantity, newQuantity);
            inventoryMapper.update(null, updateWrapper);
        }
    }

    private void fillRelatedInfo(DrugInbound inbound) {
        if (inbound.getDrugId() != null) {
            DrugInfo drug = drugInfoMapper.selectById(inbound.getDrugId());
            if (drug != null) {
                inbound.setDrugName(drug.getDrugName());
                inbound.setDrugCode(drug.getDrugCode());
            }
        }

        if (inbound.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(inbound.getSupplierId());
            if (supplier != null) {
                inbound.setSupplierName(supplier.getSupplierName());
            }
        }

        if (inbound.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(inbound.getWarehouseId());
            if (warehouse != null) {
                inbound.setWarehouseName(warehouse.getWarehouseName());
            }
        }
    }
}
