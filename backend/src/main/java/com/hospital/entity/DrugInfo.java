package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("drug_info")
public class DrugInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String drugName;

    private String drugCode;

    private String genericName;

    private Long categoryId;

    private String specification;

    private String unit;

    private String manufacturer;

    private String approvalNumber;

    private String dosageForm;

    private BigDecimal price;

    private String description;

    private String drugUsage;

    private String contraindication;

    private String storageCondition;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String categoryName;
}
