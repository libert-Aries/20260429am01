package com.hospital.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugInfo;
import com.hospital.entity.DrugInventory;
import com.hospital.entity.DrugOutbound;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.mapper.DrugInventoryMapper;
import com.hospital.mapper.DrugOutboundMapper;
import com.hospital.service.DrugOutboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class DrugOutboundServiceImpl extends ServiceImpl<DrugOutboundMapper, DrugOutbound> implements DrugOutboundService {

    @Autowired
    private DrugInfoMapper drugInfoMapper;

    @Autowired
    private DrugInventoryMapper inventoryMapper;

    @Override
    public Page<DrugOutbound> queryPage(PageQuery query) {
        Page<DrugOutbound> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<DrugOutbound> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(DrugOutbound::getOutboundNo, query.getKeyword())
                    .or().like(DrugOutbound::getBatchNumber, query.getKeyword());
        }
        wrapper.orderByDesc(DrugOutbound::getCreateTime);

        Page<DrugOutbound> result = this.page(page, wrapper);
        result.getRecords().forEach(this::fillRelatedInfo);

        return result;
    }

    @Override
    public DrugOutbound getDetailById(Long id) {
        DrugOutbound outbound = this.getById(id);
        if (outbound != null) {
            fillRelatedInfo(outbound);
        }
        return outbound;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOutbound(DrugOutbound outbound) {
        validateOutbound(outbound);

        String outboundNo = generateOutboundNo();
        outbound.setOutboundNo(outboundNo);
        outbound.setOutboundTime(LocalDateTime.now());
        outbound.setStatus(1);

        if (outbound.getUnitPrice() != null && outbound.getQuantity() != null) {
            outbound.setTotalAmount(outbound.getUnitPrice().multiply(BigDecimal.valueOf(outbound.getQuantity())));
        }

        boolean saved = this.save(outbound);
        if (saved) {
            updateInventory(outbound, false);
        }

        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOutbound(Long id) {
        DrugOutbound outbound = this.getById(id);
        if (outbound == null) {
            throw new IllegalArgumentException("出库记录不存在");
        }
        if (outbound.getStatus() == 0) {
            throw new IllegalArgumentException("该出库记录已作废");
        }

        outbound.setStatus(0);
        boolean updated = this.updateById(outbound);
        if (updated) {
            updateInventory(outbound, true);
        }

        return updated;
    }

    private void validateOutbound(DrugOutbound outbound) {
        if (outbound.getDrugId() == null) {
            throw new IllegalArgumentException("请选择药品");
        }
        if (outbound.getQuantity() == null || outbound.getQuantity() <= 0) {
            throw new IllegalArgumentException("出库数量必须大于0");
        }
        if (StrUtil.isBlank(outbound.getBatchNumber())) {
            throw new IllegalArgumentException("请选择批次");
        }

        DrugInfo drugInfo = drugInfoMapper.selectById(outbound.getDrugId());
        if (drugInfo == null) {
            throw new IllegalArgumentException("药品不存在");
        }

        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, outbound.getDrugId())
                .eq(DrugInventory::getBatchNumber, outbound.getBatchNumber());
        DrugInventory inventory = inventoryMapper.selectOne(wrapper);

        if (inventory == null) {
            throw new IllegalArgumentException("该批次药品不存在库存");
        }
        if (inventory.getQuantity() < outbound.getQuantity()) {
            throw new IllegalArgumentException("库存数量不足，当前库存：" + inventory.getQuantity());
        }
    }

    private String generateOutboundNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        int random = (int) (Math.random() * 9000 + 1000);
        return "CK" + dateStr + random;
    }

    private void updateInventory(DrugOutbound outbound, boolean isAdd) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DrugInventory::getDrugId, outbound.getDrugId())
                .eq(DrugInventory::getBatchNumber, outbound.getBatchNumber());

        DrugInventory inventory = inventoryMapper.selectOne(wrapper);
        if (inventory == null) {
            if (!isAdd) {
                throw new IllegalArgumentException("库存记录不存在");
            }
            return;
        }

        int quantity = isAdd ? outbound.getQuantity() : -outbound.getQuantity();
        int newQuantity = inventory.getQuantity() + quantity;

        if (newQuantity < 0) {
            throw new IllegalArgumentException("库存数量不足，无法操作");
        }

        LambdaUpdateWrapper<DrugInventory> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DrugInventory::getId, inventory.getId())
                .set(DrugInventory::getQuantity, newQuantity);
        inventoryMapper.update(null, updateWrapper);
    }

    private void fillRelatedInfo(DrugOutbound outbound) {
        if (outbound.getDrugId() != null) {
            DrugInfo drug = drugInfoMapper.selectById(outbound.getDrugId());
            if (drug != null) {
                outbound.setDrugName(drug.getDrugName());
                outbound.setDrugCode(drug.getDrugCode());
            }
        }

        if (outbound.getOutboundType() != null) {
            String typeName;
            switch (outbound.getOutboundType()) {
                case 1:
                    typeName = "领用";
                    break;
                case 2:
                    typeName = "退货";
                    break;
                case 3:
                    typeName = "报废";
                    break;
                default:
                    typeName = "未知";
                    break;
            }
            outbound.setOutboundTypeName(typeName);
        }
    }
}
