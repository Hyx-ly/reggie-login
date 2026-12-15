package com.hyxly.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxly.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /** 按主键查员工，SQL 在 resources/mapper/EmployeeMapper.xml */
    Employee getById(Long id);
}
