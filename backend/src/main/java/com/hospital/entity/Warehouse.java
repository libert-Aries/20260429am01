package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("warehouse")
public class Warehouse {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String warehouseName;

    private String warehouseCode;

    private Integer warehouseType;

    private String manager;

    private String contactPhone;

    private String address;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
