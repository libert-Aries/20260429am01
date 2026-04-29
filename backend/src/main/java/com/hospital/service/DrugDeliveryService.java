package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.common.PageQuery;
import com.hospital.entity.DrugDelivery;

public interface DrugDeliveryService extends IService<DrugDelivery> {

    Page<DrugDelivery> queryPage(PageQuery query);

    DrugDelivery getDetailById(Long id);

    boolean createDelivery(DrugDelivery delivery);

    boolean startDelivery(Long id, String deliveryPerson);

    boolean receiveDelivery(Long id, String receiver);

    boolean cancelDelivery(Long id);
}
