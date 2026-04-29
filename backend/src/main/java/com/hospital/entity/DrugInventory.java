package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("drug_inventory")
public class DrugInventory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long drugId;

    private String batchNumber;

    private Long warehouseId;

    private String location;

    private Integer quantity;

    private Integer minStock;

    private Integer maxStock;

    private LocalDate expiryDate;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String drugName;

    @TableField(exist = false)
    private String drugCode;

    @TableField(exist = false)
    private String genericName;

    @TableField(exist = false)
    private String specification;

    @TableField(exist = false)
    private String unit;

    @TableField(exist = false)
    private String manufacturer;

    @TableField(exist = false)
    private String warehouseName;

    @TableField(exist = false)
    private Integer daysToExpiry;
}
