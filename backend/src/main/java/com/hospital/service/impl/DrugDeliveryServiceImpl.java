package com.hospital.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugDelivery;
import com.hospital.entity.DrugInfo;
import com.hospital.entity.DrugInventory;
import com.hospital.entity.Warehouse;
import com.hospital.mapper.DrugDeliveryMapper;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.mapper.DrugInventoryMapper;
import com.hospital.mapper.WarehouseMapper;
import com.hospital.service.DrugDeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

@Service
public class DrugDeliveryServiceImpl extends ServiceImpl<DrugDeliveryMapper, DrugDelivery> implements DrugDeliveryService {

    @Autowired
    private DrugInfoMapper drugInfoMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private DrugInventoryMapper inventoryMapper;

    @Override
    public Page<DrugDelivery> queryPage(PageQuery query) {
        Page<DrugDelivery> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<DrugDelivery> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(DrugDelivery::getDeliveryNo, query.getKeyword())
                    .or().like(DrugDelivery::getOrderNo, query.getKeyword())
                    .or().like(DrugDelivery::getBatchNumber, query.getKeyword());
        }
        wrapper.orderByDesc(DrugDelivery::getCreateTime);

        Page<DrugDelivery> result = this.page(page, wrapper);
        result.getRecords().forEach(this::fillRelatedInfo);

        return result;
    }

    @Override
    public DrugDelivery getDetailById(Long id) {
        DrugDelivery delivery = this.getById(id);
        if (delivery != null) {
            fillRelatedInfo(delivery);
        }
        return delivery;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createDelivery(DrugDelivery delivery) {
        validateDelivery(delivery);

        String deliveryNo = generateDeliveryNo();
        delivery.setDeliveryNo(deliveryNo);
        delivery.setStatus(0);

        return this.save(delivery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startDelivery(Long id, String deliveryPerson) {
        DrugDelivery delivery = this.getById(id);
        if (delivery == null) {
            throw new IllegalArgumentException("配送记录不存在");
        }
        if (delivery.getStatus() != 0) {
            throw new IllegalArgumentException("只有待配送的记录才能开始配送");
        }

        validateInventory(delivery);

        LambdaUpdateWrapper<DrugDelivery> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DrugDelivery::getId, id)
                .set(DrugDelivery::getStatus, 1)
                .set(DrugDelivery::getDeliveryPerson, deliveryPerson)
                .set(DrugDelivery::getDeliveryTime, LocalDateTime.now());

        boolean updated = this.update(wrapper);
        if (updated) {
            deductSourceInventory(delivery);
        }

        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveDelivery(Long id, String receiver) {
        DrugDelivery delivery = this.getById(id);
        if (delivery == null) {
            throw new IllegalArgumentException("配送记录不存在");
        }
        if (delivery.getStatus() != 1) {
            throw new IllegalArgumentException("只有配送中的记录才能接收");
        }

        LambdaUpdateWrapper<DrugDelivery> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DrugDelivery::getId, id)
                .set(DrugDelivery::getStatus, 2)
                .set(DrugDelivery::getReceiver, receiver)
                .set(DrugDelivery::getReceiveTime, LocalDateTime.now());

        boolean updated = this.update(wrapper);
        if (updated) {
            addTargetInventory(delivery);
        }

        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelDelivery(Long id) {
        DrugDelivery delivery = this.getById(id);
        if (delivery == null) {
            throw new IllegalArgumentException("配送记录不存在");
        }
        if (delivery.getStatus() == 2) {
            throw new IllegalArgumentException("已接收的配送记录无法取消");
        }

        LambdaUpdateWrapper<DrugDelivery> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DrugDelivery::getId, id)
                .set(DrugDelivery::getStatus, 3);

        boolean updated = this.update(wrapper);
        if (updated && delivery.getStatus() == 1) {
            returnSourceInventory(delivery);
        }

        return updated;
    }

    private void validateDelivery(DrugDelivery delivery) {
        if (delivery.getDrugId() == null) {
            throw new IllegalArgumentException("请选择药品");
        }
        if (StrUtil.isBlank(delivery.getBatchNumber())) {
            throw new IllegalArgumentException("请选择批次");
        }
        if (delivery.getQuantity() == null || delivery.getQuantity() <= 0) {
            throw new IllegalArgumentException("配送数量必须大于0");
        }

        DrugInfo drugInfo = drugInfoMapper.selectById(delivery.getDrugId());
        if (drugInfo == null) {
            throw new IllegalArgumentException("药品不存在");
        }
    }

    private void validateInventory(DrugDelivery delivery) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, delivery.getDrugId())
                .eq(DrugInventory::getBatchNumber, delivery.getBatchNumber())
                .eq(DrugInventory::getWarehouseId, delivery.getSourceWarehouseId());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);
        if (inventory == null) {
            throw new IllegalArgumentException("源仓库中该批次药品不存在");
        }
        if (inventory.getQuantity() < delivery.getQuantity()) {
            throw new IllegalArgumentException("源仓库库存不足，当前库存：" + inventory.getQuantity());
        }
    }

    private void deductSourceInventory(DrugDelivery delivery) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, delivery.getDrugId())
                .eq(DrugInventory::getBatchNumber, delivery.getBatchNumber())
                .eq(DrugInventory::getWarehouseId, delivery.getSourceWarehouseId());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);
        if (inventory != null) {
            int newQuantity = inventory.getQuantity() - delivery.getQuantity();
            LambdaUpdateWrapper<DrugInventory> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DrugInventory::getId, inventory.getId())
                    .set(DrugInventory::getQuantity, newQuantity);
            inventoryMapper.update(null, updateWrapper);
        }
    }

    private void addTargetInventory(DrugDelivery delivery) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, delivery.getDrugId())
                .eq(DrugInventory::getBatchNumber, delivery.getBatchNumber())
                .eq(DrugInventory::getWarehouseId, delivery.getTargetWarehouseId());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);

        if (inventory == null) {
            inventory = new DrugInventory();
            inventory.setDrugId(delivery.getDrugId());
            inventory.setBatchNumber(delivery.getBatchNumber());
            inventory.setWarehouseId(delivery.getTargetWarehouseId());
            inventory.setQuantity(delivery.getQuantity());
            inventory.setStatus(1);
            inventoryMapper.insert(inventory);
        } else {
            int newQuantity = inventory.getQuantity() + delivery.getQuantity();
            LambdaUpdateWrapper<DrugInventory> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DrugInventory::getId, inventory.getId())
                    .set(DrugInventory::getQuantity, newQuantity);
            inventoryMapper.update(null, updateWrapper);
        }
    }

    private void returnSourceInventory(DrugDelivery delivery) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, delivery.getDrugId())
                .eq(DrugInventory::getBatchNumber, delivery.getBatchNumber())
                .eq(DrugInventory::getWarehouseId, delivery.getSourceWarehouseId());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);
        if (inventory != null) {
            int newQuantity = inventory.getQuantity() + delivery.getQuantity();
            LambdaUpdateWrapper<DrugInventory> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DrugInventory::getId, inventory.getId())
                    .set(DrugInventory::getQuantity, newQuantity);
            inventoryMapper.update(null, updateWrapper);
        }
    }

    private String generateDeliveryNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        int random = (int) (Math.random() * 9000 + 1000);
        return "PS" + dateStr + random;
    }

    private void fillRelatedInfo(DrugDelivery delivery) {
        if (delivery.getDrugId() != null) {
            DrugInfo drug = drugInfoMapper.selectById(delivery.getDrugId());
            if (drug != null) {
                delivery.setDrugName(drug.getDrugName());
                delivery.setDrugCode(drug.getDrugCode());
            }
        }

        if (delivery.getSourceWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(delivery.getSourceWarehouseId());
            if (warehouse != null) {
                delivery.setSourceWarehouseName(warehouse.getWarehouseName());
            }
        }

        if (delivery.getTargetWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(delivery.getTargetWarehouseId());
            if (warehouse != null) {
                delivery.setTargetWarehouseName(warehouse.getWarehouseName());
            }
        }

        if (delivery.getStatus() != null) {
            String statusName;
            switch (delivery.getStatus()) {
                case 0:
                    statusName = "待配送";
                    break;
                case 1:
                    statusName = "配送中";
                    break;
                case 2:
                    statusName = "已接收";
                    break;
                case 3:
                    statusName = "已取消";
                    break;
                default:
                    statusName = "未知";
                    break;
            }
            delivery.setStatusName(statusName);
        }
    }
}
