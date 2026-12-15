package com.hyxly.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 员工表实体，对应 employee 表。
 */
@Data
@TableName("employee")
public class Employee {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String username;

    @JsonIgnore
    private String password;

    private String phone;

    private Integer status;

    private Integer failCount;

    private LocalDateTime lockUntil;
}
