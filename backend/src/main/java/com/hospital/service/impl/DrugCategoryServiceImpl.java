package com.hospital.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.DrugCategory;
import com.hospital.entity.DrugInfo;
import com.hospital.mapper.DrugCategoryMapper;
import com.hospital.mapper.DrugInfoMapper;
import com.hospital.service.DrugCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DrugCategoryServiceImpl extends ServiceImpl<DrugCategoryMapper, DrugCategory> implements DrugCategoryService {

    @Autowired
    private DrugInfoMapper drugInfoMapper;

    @Override
    public List<DrugCategory> listWithTree() {
        List<DrugCategory> allCategories = this.list(
                new LambdaQueryWrapper<DrugCategory>()
                        .orderByAsc(DrugCategory::getSortOrder)
                        .orderByDesc(DrugCategory::getCreateTime)
        );

        if (CollUtil.isEmpty(allCategories)) {
            return new ArrayList<>();
        }

        Map<Long, List<DrugCategory>> groupByParent = allCategories.stream()
                .collect(Collectors.groupingBy(DrugCategory::getParentId));

        allCategories.forEach(category -> {
            category.setChildren(groupByParent.getOrDefault(category.getId(), new ArrayList<>()));
        });

        return allCategories.stream()
                .filter(category -> category.getParentId() == 0)
                .collect(Collectors.toList());
    }

    @Override
    public boolean removeCategoryById(Long id) {
        Long childCount = this.count(
                new LambdaQueryWrapper<DrugCategory>()
                        .eq(DrugCategory::getParentId, id)
        );
        if (childCount > 0) {
            throw new IllegalArgumentException("该分类下有子分类，无法删除");
        }

        Long drugCount = drugInfoMapper.selectCount(
                new LambdaQueryWrapper<DrugInfo>()
                        .eq(DrugInfo::getCategoryId, id)
        );
        if (drugCount > 0) {
            throw new IllegalArgumentException("该分类下有药品，无法删除");
        }

        return this.removeById(id);
    }
}
