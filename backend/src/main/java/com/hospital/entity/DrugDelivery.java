package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("drug_delivery")
public class DrugDelivery {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String deliveryNo;

    private String orderNo;

    private Long drugId;

    private String batchNumber;

    private Integer quantity;

    private Long sourceWarehouseId;

    private Long targetWarehouseId;

    private String targetDepartment;

    private String receiver;

    private String deliveryPerson;

    private LocalDateTime deliveryTime;

    private LocalDateTime receiveTime;

    private Integer status;

    private String operator;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String drugName;

    @TableField(exist = false)
    private String drugCode;

    @TableField(exist = false)
    private String sourceWarehouseName;

    @TableField(exist = false)
    private String targetWarehouseName;

    @TableField(exist = false)
    private String statusName;
}
