package com.hyxly.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxly.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /** 按主键查员工，SQL 在 resources/mapper/EmployeeMapper.xml */
    Employee getById(Long id);

    /** 条件查询员工列表，SQL 在 resources/mapper/EmployeeMapper.xml */
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);
}
