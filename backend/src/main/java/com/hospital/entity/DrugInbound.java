package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("drug_inbound")
public class DrugInbound {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String inboundNo;

    private Long drugId;

    private Long supplierId;

    private String batchNumber;

    private LocalDate productionDate;

    private LocalDate expiryDate;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private Long warehouseId;

    private String location;

    private String operator;

    private LocalDateTime inboundTime;

    private String remark;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String drugName;

    @TableField(exist = false)
    private String drugCode;

    @TableField(exist = false)
    private String supplierName;

    @TableField(exist = false)
    private String warehouseName;
}
