package com.hospital.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugCategory;
import com.hospital.entity.DrugInfo;
import com.hospital.mapper.DrugCategoryMapper;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.service.DrugInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DrugInfoServiceImpl extends ServiceImpl<DrugInfoMapper, DrugInfo> implements DrugInfoService {

    @Autowired
    private DrugCategoryMapper drugCategoryMapper;

    @Override
    public Page<DrugInfo> queryPage(PageQuery query) {
        Page<DrugInfo> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<DrugInfo> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(DrugInfo::getDrugName, query.getKeyword())
                    .or().like(DrugInfo::getDrugCode, query.getKeyword())
                    .or().like(DrugInfo::getGenericName, query.getKeyword());
        }
        wrapper.orderByDesc(DrugInfo::getCreateTime);

        Page<DrugInfo> result = this.page(page, wrapper);

        result.getRecords().forEach(this::fillCategoryName);

        return result;
    }

    @Override
    public DrugInfo getDetailById(Long id) {
        DrugInfo drugInfo = this.getById(id);
        if (drugInfo != null) {
            fillCategoryName(drugInfo);
        }
        return drugInfo;
    }

    private void fillCategoryName(DrugInfo drugInfo) {
        if (drugInfo.getCategoryId() != null) {
            DrugCategory category = drugCategoryMapper.selectById(drugInfo.getCategoryId());
            if (category != null) {
                drugInfo.setCategoryName(category.getCategoryName());
            }
        }
    }
}
