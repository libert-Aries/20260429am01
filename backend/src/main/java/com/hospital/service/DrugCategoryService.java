package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.DrugCategory;

import java.util.List;

public interface DrugCategoryService extends IService<DrugCategory> {

    List<DrugCategory> listWithTree();

    boolean removeCategoryById(Long id);
}
